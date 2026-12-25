/*
 * Meta Patches — YouTube MicroG support.
 *
 * Allows the patched YouTube app to run with MicroG-RE instead of Google
 * Play Services when it is re-signed: renames the package (when still
 * stock), rewrites Google Play services references to the MicroG package,
 * adds the spoofed-package metadata MicroG needs, and bypasses the
 * Play-services availability checks that otherwise abort startup.
 *
 * Licensed under GPLv3 (see NOTICE).
 */

package app.hemk651.patches.youtube

import app.hemk651.patches.shared.MetaCompatibilities
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.StringFilter
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element

private const val STOCK_PACKAGE = "com.google.android.youtube"
private const val TARGET_PACKAGE = "com.revancify.youtube"
private const val MICROG_PACKAGE = "app.revanced.android.gms"
private const val ORIGINAL_SIGNATURE_SHA1 = "24bb24c05e47e0aefa68a58a766179d9b613a600"

private fun MethodReference.descriptor(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun instructionsOf(method: com.android.tools.smali.dexlib2.iface.Method) =
    method.implementation?.instructions?.toList() ?: emptyList()

private fun stringOf(instruction: Instruction): String? =
    ((instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
        ?.reference as? StringReference)?.string

private fun methodRefOf(instruction: Instruction): MethodReference? =
    ((instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
        ?.reference as? MethodReference)

private fun isPublicStatic(method: com.android.tools.smali.dexlib2.iface.Method) =
    method.accessFlags and 0x1 != 0 && method.accessFlags and 0x8 != 0

// Public static int (Object, int) Google Play utility check: strings are
// MetadataValueReader / "This should never happen." / com.google.android.gms.
private object GooglePlayUtilityCheckFingerprint : Fingerprint(
    custom = { method, _ ->
        isPublicStatic(method) && method.returnType == "I" &&
            method.parameterTypes.size == 2 && method.parameterTypes[1].toString() == "I" &&
            instructionsOf(method).mapNotNull(::stringOf).let { strings ->
                "MetadataValueReader" in strings && "This should never happen." in strings &&
                    "com.google.android.gms" in strings
            }
    }
)

// Public static void (Object, int) service check that throws when Play
// services are unavailable.
private object ServiceCheckFingerprint : Fingerprint(
    custom = { method, _ ->
        isPublicStatic(method) && method.returnType == "V" &&
            method.parameterTypes.size == 2 && method.parameterTypes[1].toString() == "I" &&
            instructionsOf(method).mapNotNull(::stringOf).any {
                it == "Google Play Services not available"
            }
    }
)

// Method referencing a hardcoded package name constant for the original app.
private object PrimeMethodFingerprint : Fingerprint(
    custom = { method, _ ->
        val strings = instructionsOf(method).mapNotNull(::stringOf)
        "com.android.vending" in strings && "com.google.android.GoogleCamera" in strings
    }
)

// GNP registration target reader (21.45+ suspend form).
private object GnpRegistrationTargetFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, _ ->
        val instructions = instructionsOf(method)
        instructions.withIndex().any { (index, instruction) ->
            methodRefOf(instruction)?.let { ref ->
                ref.definingClass == "Landroid/content/Context;" && ref.name == "getPackageName"
            } == true && instructions.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
        }
    }
)

private fun gnpHeaderMethod(marker: String): Fingerprint = object : Fingerprint(
    custom = { method, _ ->
        val instructions = instructionsOf(method)
        instructions.mapNotNull(::stringOf).any { it == marker } &&
            instructions.any { instruction ->
                methodRefOf(instruction)?.let { ref ->
                    ref.definingClass == "Landroid/content/Context;" && ref.name == "getPackageName"
                } == true
            }
    }
) {}

private val GnpRegistrationHeadersFingerprint =
    gnpHeaderMethod("One of Account Name, Zwieback or API Key must be set.")
private val GnpRequestHeadersFingerprint =
    gnpHeaderMethod("One of Account representation or API Key must be set.")

// Device-compliance check: emits false and returns when the check is off.
private object DeviceComplianceCheckFingerprint : Fingerprint(
    custom = { method, _ ->
        method.accessFlags and 0x1 != 0 && method.accessFlags and 0x10 != 0 &&
            method.returnType == "V" && method.parameterTypes.size == 1 &&
            instructionsOf(method).mapNotNull(::stringOf).any {
                it == "failsafe_enable_gms_device_compliance_check"
            }
    }
)

private val GMS_PERMISSIONS = setOf(
        "com.google.android.c2dm.permission.RECEIVE",
        "com.google.android.c2dm.permission.SEND",
        "com.google.android.gms.auth.api.phone.permission.SEND",
        "com.google.android.gms.permission.AD_ID",
        "com.google.android.gms.permission.AD_ID_NOTIFICATION",
        "com.google.android.gms.permission.CAR_FUEL",
        "com.google.android.gms.permission.CAR_INFORMATION",
        "com.google.android.gms.permission.CAR_MILEAGE",
        "com.google.android.gms.permission.CAR_SPEED",
        "com.google.android.gms.permission.CAR_VENDOR_EXTENSION",
        "com.google.android.googleapps.permission.GOOGLE_AUTH",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
        "com.google.android.gtalkservice.permission.GTALK_SERVICE",
        "com.google.android.providers.gsf.permission.READ_GSERVICES"
    )
private val GMS_ACTIONS = setOf(
        "com.google.android.c2dm.intent.RECEIVE",
        "com.google.android.c2dm.intent.REGISTER",
        "com.google.android.c2dm.intent.UNREGISTER",
        "com.google.android.contextmanager.service.ContextManagerService.START",
        "com.google.android.gcm.intent.SEND",
        "com.google.android.gms.accounts.ACCOUNT_SERVICE",
        "com.google.android.gms.accountsettings.ACCOUNT_PREFERENCES_SETTINGS",
        "com.google.android.gms.accountsettings.action.BROWSE_SETTINGS",
        "com.google.android.gms.accountsettings.action.VIEW_SETTINGS",
        "com.google.android.gms.accountsettings.MY_ACCOUNT",
        "com.google.android.gms.accountsettings.PRIVACY_SETTINGS",
        "com.google.android.gms.accountsettings.SECURITY_SETTINGS",
        "com.google.android.gms.ads.gservice.START",
        "com.google.android.gms.ads.identifier.service.EVENT_ATTESTATION",
        "com.google.android.gms.ads.service.CACHE",
        "com.google.android.gms.ads.service.CONSENT_LOOKUP",
        "com.google.android.gms.ads.service.HTTP",
        "com.google.android.gms.analytics.service.START",
        "com.google.android.gms.appstate.service.START",
        "com.google.android.gms.appusage.service.START",
        "com.google.android.gms.asterism.service.START",
        "com.google.android.gms.audiomodem.service.AudioModemService.START",
        "com.google.android.gms.audit.service.START",
        "com.google.android.gms.auth.account.authapi.START",
        "com.google.android.gms.auth.account.authenticator.auto.service.START",
        "com.google.android.gms.auth.account.authenticator.chromeos.START",
        "com.google.android.gms.auth.account.authenticator.tv.service.START",
        "com.google.android.gms.auth.account.data.service.START",
        "com.google.android.gms.auth.api.credentials.PICKER",
        "com.google.android.gms.auth.api.credentials.service.START",
        "com.google.android.gms.auth.api.identity.service.authorization.START",
        "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
        "com.google.android.gms.auth.api.identity.service.signin.START",
        "com.google.android.gms.auth.api.phone.service.InternalService.START",
        "com.google.android.gms.auth.api.signin.service.START",
        "com.google.android.gms.auth.be.appcert.AppCertService",
        "com.google.android.gms.auth.blockstore.service.START",
        "com.google.android.gms.auth.config.service.START",
        "com.google.android.gms.auth.cryptauth.cryptauthservice.START",
        "com.google.android.gms.auth.GOOGLE_SIGN_IN",
        "com.google.android.gms.auth.login.LOGIN",
        "com.google.android.gms.auth.proximity.devicesyncservice.START",
        "com.google.android.gms.auth.proximity.securechannelservice.START",
        "com.google.android.gms.auth.proximity.START",
        "com.google.android.gms.auth.service.START",
        "com.google.android.gms.backup.ACTION_BACKUP_SETTINGS",
        "com.google.android.gms.backup.G1_BACKUP",
        "com.google.android.gms.backup.G1_RESTORE",
        "com.google.android.gms.backup.GMS_MODULE_RESTORE",
        "com.google.android.gms.beacon.internal.IBleService.START",
        "com.google.android.gms.car.service.START",
        "com.google.android.gms.carrierauth.service.START",
        "com.google.android.gms.cast.firstparty.START",
        "com.google.android.gms.cast.remote_display.service.START",
        "com.google.android.gms.cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE",
        "com.google.android.gms.cast_mirroring.service.START",
        "com.google.android.gms.checkin.BIND_TO_SERVICE",
        "com.google.android.gms.chromesync.service.START",
        "com.google.android.gms.clearcut.service.START",
        "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
        "com.google.android.gms.common.download.START",
        "com.google.android.gms.common.service.START",
        "com.google.android.gms.common.telemetry.service.START",
        "com.google.android.gms.config.START",
        "com.google.android.gms.constellation.service.START",
        "com.google.android.gms.credential.manager.service.firstparty.START",
        "com.google.android.gms.deviceconnection.service.START",
        "com.google.android.gms.drive.ApiService.RESET_AFTER_BOOT",
        "com.google.android.gms.drive.ApiService.START",
        "com.google.android.gms.drive.ApiService.STOP",
        "com.google.android.gms.droidguard.service.INIT",
        "com.google.android.gms.droidguard.service.PING",
        "com.google.android.gms.droidguard.service.START",
        "com.google.android.gms.enterprise.loader.service.START",
        "com.google.android.gms.facs.cache.service.START",
        "com.google.android.gms.facs.internal.service.START",
        "com.google.android.gms.feedback.internal.IFeedbackService",
        "com.google.android.gms.fido.credentialstore.internal_service.START",
        "com.google.android.gms.fido.fido2.privileged.START",
        "com.google.android.gms.fido.fido2.regular.START",
        "com.google.android.gms.fido.fido2.zeroparty.START",
        "com.google.android.gms.fido.sourcedevice.service.START",
        "com.google.android.gms.fido.targetdevice.internal_service.START",
        "com.google.android.gms.fido.u2f.privileged.START",
        "com.google.android.gms.fido.u2f.thirdparty.START",
        "com.google.android.gms.fido.u2f.zeroparty.START",
        "com.google.android.gms.fitness.BleApi",
        "com.google.android.gms.fitness.ConfigApi",
        "com.google.android.gms.fitness.GoalsApi",
        "com.google.android.gms.fitness.GoogleFitnessService.START",
        "com.google.android.gms.fitness.HistoryApi",
        "com.google.android.gms.fitness.InternalApi",
        "com.google.android.gms.fitness.RecordingApi",
        "com.google.android.gms.fitness.SensorsApi",
        "com.google.android.gms.fitness.SessionsApi",
        "com.google.android.gms.fonts.service.START",
        "com.google.android.gms.freighter.service.START",
        "com.google.android.gms.games.internal.connect.service.START",
        "com.google.android.gms.games.PLAY_GAMES_UPGRADE",
        "com.google.android.gms.games.service.START",
        "com.google.android.gms.gass.START",
        "com.google.android.gms.gmscompliance.service.START",
        "com.google.android.gms.googlehelp.HELP",
        "com.google.android.gms.googlehelp.service.GoogleHelpService.START",
        "com.google.android.gms.growth.service.START",
        "com.google.android.gms.herrevad.services.LightweightNetworkQualityAndroidService.START",
        "com.google.android.gms.icing.INDEX_SERVICE",
        "com.google.android.gms.icing.LIGHTWEIGHT_INDEX_SERVICE",
        "com.google.android.gms.identity.service.BIND",
        "com.google.android.gms.inappreach.service.START",
        "com.google.android.gms.instantapps.START",
        "com.google.android.gms.kids.service.START",
        "com.google.android.gms.languageprofile.service.START",
        "com.google.android.gms.learning.internal.dynamitesupport.START",
        "com.google.android.gms.learning.intservice.START",
        "com.google.android.gms.learning.predictor.START",
        "com.google.android.gms.learning.trainer.START",
        "com.google.android.gms.learning.training.background.START",
        "com.google.android.gms.location.places.GeoDataApi",
        "com.google.android.gms.location.places.PlaceDetectionApi",
        "com.google.android.gms.location.places.PlacesApi",
        "com.google.android.gms.location.reporting.service.START",
        "com.google.android.gms.location.settings.LOCATION_HISTORY",
        "com.google.android.gms.location.settings.LOCATION_REPORTING_SETTINGS",
        "com.google.android.location.internal.GoogleLocationManagerService",
        "com.google.android.gms.locationsharing.api.START",
        "com.google.android.gms.locationsharingreporter.service.START",
        "com.google.android.gms.lockbox.service.START",
        "com.google.android.gms.matchstick.lighter.service.START",
        "com.google.android.gms.mdm.services.DeviceManagerApiService.START",
        "com.google.android.gms.mdm.services.START",
        "com.google.android.gms.mdns.service.START",
        "com.google.android.gms.measurement.START",
        "com.google.android.gms.nearby.bootstrap.service.NearbyBootstrapService.START",
        "com.google.android.gms.nearby.connection.service.START",
        "com.google.android.gms.nearby.fastpair.START",
        "com.google.android.gms.nearby.messages.service.NearbyMessagesService.START",
        "com.google.android.gms.nearby.sharing.service.NearbySharingService.START",
        "com.google.android.gms.nearby.sharing.START_SERVICE",
        "com.google.android.gms.notifications.service.START",
        "com.google.android.gms.ocr.service.internal.START",
        "com.google.android.gms.ocr.service.START",
        "com.google.android.gms.oss.licenses.service.START",
        "com.google.android.gms.payse.service.BIND",
        "com.google.android.gms.people.contactssync.service.START",
        "com.google.android.gms.people.service.START",
        "com.google.android.gms.phenotype.service.START",
        "com.google.android.gms.photos.autobackup.service.START",
        "com.google.android.gms.playlog.service.START",
        "com.google.android.gms.plus.service.default.INTENT",
        "com.google.android.gms.plus.service.image.INTENT",
        "com.google.android.gms.plus.service.internal.START",
        "com.google.android.gms.plus.service.START",
        "com.google.android.gms.potokens.service.START",
        "com.google.android.gms.pseudonymous.service.START",
        "com.google.android.gms.rcs.START",
        "com.google.android.gms.reminders.service.START",
        "com.google.android.gms.romanesco.MODULE_BACKUP_AGENT",
        "com.google.android.gms.romanesco.service.START",
        "com.google.android.gms.safetynet.service.START",
        "com.google.android.gms.scheduler.ACTION_PROXY_SCHEDULE",
        "com.google.android.gms.search.service.SEARCH_AUTH_START",
        "com.google.android.gms.semanticlocation.service.START_ODLH",
        "com.google.android.gms.sesame.service.BIND",
        "com.google.android.gms.settings.EXPOSURE_NOTIFICATION_SETTINGS",
        "com.google.android.gms.setup.auth.SecondDeviceAuth.START",
        "com.google.android.gms.signin.service.START",
        "com.google.android.gms.smartdevice.d2d.SourceDeviceService.START",
        "com.google.android.gms.smartdevice.d2d.TargetDeviceService.START",
        "com.google.android.gms.smartdevice.directtransfer.SourceDirectTransferService.START",
        "com.google.android.gms.smartdevice.directtransfer.TargetDirectTransferService.START",
        "com.google.android.gms.smartdevice.postsetup.PostSetupService.START",
        "com.google.android.gms.smartdevice.setup.accounts.AccountsService.START",
        "com.google.android.gms.smartdevice.wifi.START_WIFI_HELPER_SERVICE",
        "com.google.android.gms.social.location.activity.service.START",
        "com.google.android.gms.speech.service.START",
        "com.google.android.gms.statementservice.EXECUTE",
        "com.google.android.gms.stats.ACTION_UPLOAD_DROPBOX_ENTRIES",
        "com.google.android.gms.tapandpay.service.BIND",
        "com.google.android.gms.telephonyspam.service.START",
        "com.google.android.gms.testsupport.service.START",
        "com.google.android.gms.thunderbird.service.START",
        "com.google.android.gms.trustagent.BridgeApi.START",
        "com.google.android.gms.trustagent.StateApi.START",
        "com.google.android.gms.trustagent.trustlet.trustletmanagerservice.BIND",
        "com.google.android.gms.trustlet.bluetooth.service.BIND",
        "com.google.android.gms.trustlet.connectionlessble.service.BIND",
        "com.google.android.gms.trustlet.face.service.BIND",
        "com.google.android.gms.trustlet.nfc.service.BIND",
        "com.google.android.gms.trustlet.onbody.service.BIND",
        "com.google.android.gms.trustlet.place.service.BIND",
        "com.google.android.gms.trustlet.voiceunlock.service.BIND",
        "com.google.android.gms.udc.service.START",
        "com.google.android.gms.update.START_API_SERVICE",
        "com.google.android.gms.update.START_SERVICE",
        "com.google.android.gms.update.START_SINGLE_USER_API_SERVICE",
        "com.google.android.gms.update.START_TV_API_SERVICE",
        "com.google.android.gms.usagereporting.service.START",
        "com.google.android.gms.userlocation.service.START",
        "com.google.android.gms.vehicle.cabin.service.START",
        "com.google.android.gms.vehicle.climate.service.START",
        "com.google.android.gms.vehicle.info.service.START",
        "com.google.android.gms.wallet.firstparty.ACTION_PURCHASE_MANAGER",
        "com.google.android.gms.wallet.service.BIND",
        "com.google.android.gms.walletp2p.service.firstparty.BIND",
        "com.google.android.gms.walletp2p.service.zeroparty.BIND",
        "com.google.android.gms.wearable.BIND",
        "com.google.android.gms.wearable.BIND_LISTENER",
        "com.google.android.gms.wearable.DATA_CHANGED",
        "com.google.android.gms.wearable.MESSAGE_RECEIVED",
        "com.google.android.gms.wearable.NODE_CHANGED",
        "com.google.android.gsf.action.GET_GLS",
        "com.google.android.location.settings.LOCATION_REPORTING_SETTINGS",
        "com.google.android.mdd.service.START",
        "com.google.android.mdh.service.listener.START",
        "com.google.android.mdh.service.START",
        "com.google.android.mobstore.service.START",
        "com.google.iid.TOKEN_REQUEST",
        "com.google.android.gms.location.places.ui.PICK_PLACE"
    )
private val GMS_AUTHORITIES = setOf(
        "com.google.android.gms.auth.accounts",
        "com.google.android.gms.chimera",
        "com.google.android.gms.fonts",
        "com.google.android.gms.phenotype",
        "com.google.android.gsf.gservices",
        "com.google.android.gsf.subscribedfeeds",
        "com.google.settings"
    )

@Suppress("unused")
val youTubeGmsCoreSupportPatch = patch(
    name = "MicroG support (YouTube)",
    description = "Allows the patched YouTube app to run with MicroG-RE instead of Google Play Services: renames the package to com.revancify.youtube (when still stock), rewrites Play services references to MicroG, adds spoofed-package metadata, and bypasses startup Play-services checks. Required pairing for YouTube patches in this bundle when MicroG-RE is installed and real Play Services is present."
) {
    category("MicroG & playback")
    compatibleWith(MetaCompatibilities.YOUTUBE)

    execute {
        // Startup-critical availability checks must not abort the app.
        GooglePlayUtilityCheckFingerprint.method.returnEarly(0)
        ServiceCheckFingerprint.method.returnEarly()

        var renaming = false
        var targetPackage = STOCK_PACKAGE
        val providerReplacements = mutableListOf<Pair<String, String>>()

        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val pkg = manifest.getAttribute("package")
            renaming = pkg == STOCK_PACKAGE
            targetPackage = if (renaming) TARGET_PACKAGE else pkg

            if (renaming) {
                manifest.setAttribute("package", TARGET_PACKAGE)

                val permissions = manifest.getElementsByTagName("permission")
                val usesPermissions = manifest.getElementsByTagName("uses-permission")
                for (i in 0 until permissions.length) {
                    val permission = permissions.item(i) as? Element ?: continue
                    val oldName = permission.getAttribute("android:name")
                    if (oldName.startsWith('.')) continue
                    val renamed = oldName.replace(STOCK_PACKAGE, TARGET_PACKAGE)
                    permission.setAttribute("android:name", renamed)
                    for (j in 0 until usesPermissions.length) {
                        val usesPermission = usesPermissions.item(j) as? Element ?: continue
                        if (usesPermission.getAttribute("android:name") == oldName) {
                            usesPermission.setAttribute("android:name", renamed)
                        }
                    }
                }

                val application = manifest.getElementsByTagName("application").item(0) as? Element
                    ?: error("AndroidManifest.xml has no application element")
                val providers = application.getElementsByTagName("provider")
                for (i in 0 until providers.length) {
                    val provider = providers.item(i) as? Element ?: continue
                    for (attr in listOf("android:readPermission", "android:writePermission")) {
                        val perm = provider.getAttribute(attr)
                        if (perm.contains(STOCK_PACKAGE)) {
                            provider.setAttribute(attr, perm.replace(STOCK_PACKAGE, TARGET_PACKAGE))
                        }
                    }
                    val oldAuthority = provider.getAttribute("android:authorities")
                    if (oldAuthority.isBlank() || oldAuthority.startsWith("@")) continue
                    val newAuthority =
                        if (oldAuthority.startsWith("$STOCK_PACKAGE.")) {
                            oldAuthority.replaceFirst(STOCK_PACKAGE, TARGET_PACKAGE)
                        } else {
                            "${TARGET_PACKAGE}_$oldAuthority"
                        }
                    provider.setAttribute("android:authorities", newAuthority)
                    providerReplacements += oldAuthority to newAuthority
                }
            }

            // Attribute transformations (c2dm/photos permissions) + authorities prefix.
            val transformations = mapOf(
                "$STOCK_PACKAGE.permission.C2D_MESSAGE" to "$TARGET_PACKAGE.permission.C2D_MESSAGE",
                "$STOCK_PACKAGE.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" to "$TARGET_PACKAGE.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
                "com.google.android.c2dm" to "app.revanced.android.c2dm",
                "com.google.android.libraries.photos.api.mars" to "app.revanced.android.apps.photos.api.mars"
            )
            val allElements = manifest.getElementsByTagName("*")
            for (i in 0 until allElements.length) {
                val element = allElements.item(i) as? Element ?: continue
                val attrMap = element.attributes ?: continue
                for (a in 0 until attrMap.length) {
                    val attr = attrMap.item(a).nodeName
                    var value = element.getAttribute(attr)
                    if (renaming && attr == "android:authorities" && value.startsWith(STOCK_PACKAGE)) {
                        value = TARGET_PACKAGE + value.removePrefix(STOCK_PACKAGE)
                    }
                    transformations.forEach { (from, to) -> value = value.replace(from, to) }
                    element.setAttribute(attr, value)
                }
            }

            // Spoofing metadata + MicroG visibility queries (only when absent).
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: error("AndroidManifest.xml has no application element")
            val existingMeta = mutableSetOf<String>()
            val metaNodes = application.getElementsByTagName("meta-data")
            for (i in 0 until metaNodes.length) {
                (metaNodes.item(i) as? Element)?.getAttribute("android:name")?.let { existingMeta += it }
            }
            fun addMeta(name: String, value: String) {
                if (name in existingMeta) return
                application.appendChild(document.createElement("meta-data").apply {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                })
            }
            addMeta("app.revanced.android.gms.SPOOFED_PACKAGE_NAME", STOCK_PACKAGE)
            addMeta("app.revanced.android.gms.SPOOFED_PACKAGE_SIGNATURE", ORIGINAL_SIGNATURE_SHA1)
            addMeta("app.revanced.MICROG_PACKAGE_NAME", MICROG_PACKAGE)

            var queries = manifest.getElementsByTagName("queries").item(0) as? Element
            if (queries == null) {
                queries = document.createElement("queries")
                manifest.insertBefore(queries, application)
            }
            val queried = (0 until queries.childNodes.length).mapNotNull {
                (queries.childNodes.item(it) as? Element)?.getAttribute("android:name")
            }
            if (MICROG_PACKAGE !in queried) {
                queries.appendChild(document.createElement("package").apply {
                    setAttribute("android:name", MICROG_PACKAGE)
                })
            }
        }

        // Dex string rewrites: Play services references -> MicroG package.
        val exact = linkedMapOf(
            "com.google" to "app.revanced",
            "com.google.android.gms" to MICROG_PACKAGE
        )
        if (renaming) {
            exact["$STOCK_PACKAGE.SuggestionProvider"] = "$TARGET_PACKAGE.SuggestionProvider"
            exact["$STOCK_PACKAGE.fileprovider"] = "$TARGET_PACKAGE.fileprovider"
        }
        (GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES).forEach { from ->
            exact[from] = from.replace("com.google", "app.revanced")
        }
        val targets = exact.keys.map { string(it) } +
            providerReplacements.map { string(it.first, StringComparisonType.CONTAINS) }
        transformStringReferences(targets) { value ->
            exact[value] ?: providerReplacements.firstOrNull { value.contains(it.first) }
                ?.let { value.replaceFirst(it.first, it.second) }
        }

        // content:// URIs for the rewritten authorities.
        val authorityPrefixes = GMS_AUTHORITIES.map { it to "content://$it" }
        Fingerprint(filters = listOf(string("content://", StringComparisonType.STARTS_WITH)))
            .matchAllMethodIndicesForEach(requireMatches = false) { index ->
                val instruction = getInstruction(index)
                val found = instruction.getReference<StringReference>()!!.string
                val transformed = authorityPrefixes.firstOrNull { (authority, prefix) ->
                    found.startsWith(prefix)
                }?.let { (authority, prefix) ->
                    found.replace(prefix, "content://${authority.replace("com.google", "app.revanced")}")
                } ?: return@matchAllMethodIndicesForEach
                replaceInstruction(
                    index,
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        (instruction as OneRegisterInstruction).registerA,
                        ImmutableStringReference(transformed)
                    )
                )
            }

        // Prime method: point its hardcoded package constant at the new package.
        if (renaming) {
            PrimeMethodFingerprint.method.apply {
                val instructions = instructionsOf(this)
                val index = instructions.indexOfFirst { stringOf(it) == STOCK_PACKAGE }
                check(index >= 0) { "MicroG support: prime package constant not found" }
                val register = (instructions[index] as OneRegisterInstruction).registerA
                replaceInstruction(index, "const-string v$register, \"$TARGET_PACKAGE\"")
            }
        }

        // GNP registration must keep using the original package name.
        GnpRegistrationTargetFingerprint.matchOrNull()?.let { match ->
            val instructions = instructionsOf(match.method)
            val callIndex = instructions.indexOfFirst { instruction ->
                methodRefOf(instruction)?.let { ref ->
                    ref.definingClass == "Landroid/content/Context;" && ref.name == "getPackageName"
                } == true
            }
            val resultIndex = callIndex + 1
            if (callIndex >= 0 && instructions.getOrNull(resultIndex)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
                val register = (instructions[resultIndex] as OneRegisterInstruction).registerA
                match.method.replaceInstruction(
                    resultIndex,
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        register,
                        ImmutableStringReference(STOCK_PACKAGE)
                    )
                )
            }
        } ?: println("MicroG support: GNP registration target not found, skipping.")

        // GNP API-key headers spoof (21.39+ has the API-key code path).
        listOf(GnpRegistrationHeadersFingerprint, GnpRequestHeadersFingerprint).forEach { fingerprint ->
            val match = fingerprint.matchOrNull()
            if (match == null) {
                println("MicroG support: GNP header host not found, skipping.")
                return@forEach
            }
            val instructions = instructionsOf(match.method)
            val packageCall = instructions.withIndex().firstOrNull { (_, instruction) ->
                methodRefOf(instruction)?.let { ref ->
                    ref.definingClass == "Landroid/content/Context;" && ref.name == "getPackageName"
                } == true
            }
            if (packageCall != null) {
                instructions.withIndex()
                    .firstOrNull { (index, instruction) ->
                        index > packageCall.index && index <= packageCall.index + 6 &&
                            methodRefOf(instruction)?.parameterTypes?.map { it.toString() } ==
                                listOf("Ljava/lang/Object;", "Ljava/lang/String;")
                    }?.let { (index, instruction) ->
                        val register = instruction.registersUsed.first()
                        match.method.addInstruction(index + 1, "const-string v$register, \"$STOCK_PACKAGE\"")
                    }
                instructions.withIndex()
                    .firstOrNull { (index, instruction) ->
                        index > packageCall.index && index <= packageCall.index + 10 &&
                            methodRefOf(instruction)?.parameterTypes?.map { it.toString() } ==
                                listOf("Ljava/lang/Object;", "Ljava/lang/String;")
                    }?.let { (index, instruction) ->
                        val register = instruction.registersUsed[2]
                        match.method.addInstruction(
                            index,
                            "const-string v$register, \"${ORIGINAL_SIGNATURE_SHA1.uppercase()}\""
                        )
                    }
            }
        }

        // Device-compliance check must not background the app under MicroG.
        DeviceComplianceCheckFingerprint.matchOrNull()?.let { match ->
            val emitter = instructionsOf(match.method).asReversed().firstNotNullOfOrNull { instruction ->
                methodRefOf(instruction)?.takeIf { ref ->
                    ref.returnType == "V" && ref.parameterTypes.map { it.toString() } ==
                        listOf("Ljava/lang/Object;")
                }?.descriptor()
            }
            if (emitter != null) {
                match.method.addInstructions(
                    0,
                    """
                    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    invoke-virtual { p1, v0 }, $emitter
                    return-void
                    """.trimIndent()
                )
            }
        } ?: println("MicroG support: device-compliance check not found, skipping.")
    }
}

private fun transformStringReferences(
    targets: List<StringFilter>,
    transform: (String) -> String?
) {
    targets.forEach { filter ->
        Fingerprint(filters = listOf(filter)).matchAllMethodIndicesForEach(requireMatches = false) { index ->
            val instruction = getInstruction(index)
            val found = instruction.getReference<StringReference>()!!.string
            val replacement = transform(found) ?: return@matchAllMethodIndicesForEach
            replaceInstruction(
                index,
                BuilderInstruction21c(
                    Opcode.CONST_STRING,
                    (instruction as OneRegisterInstruction).registerA,
                    ImmutableStringReference(replacement)
                )
            )
        }
    }
}
