/*
 * Meta Patches — YouTube hide video ads.
 *
 * Static anchor audited on YouTube 21.47.482-BETA and verified to apply on
 * 21.51.370: the video-ads loader reads an int field and immediately looks
 * it up in a SparseArray of ad requests. Returning at the start of that
 * loader stops video ads from being scheduled. General/banner ads are
 * handled by the full Morphe Hide ads patch; this patch covers video ads.
 *
 * This file is part of Meta Patches, licensed under the GNU General Public
 * License version 3. https://www.gnu.org/licenses/gpl-3.0.html
 */

package app.hemk651.patches.youtube

import app.hemk651.patches.shared.MetaCompatibilities
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The video-ads loader: a void method whose int-field read is immediately
 * followed by a SparseArray.get(I) lookup.
 */
internal object LoadVideoAdsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList()
        // The loader is obfuscated (short name); requiring that plus the
        // immediate SparseArray.get(I) after the int-field read avoids
        // matching unrelated List methods in merged builds.
        method.name.length <= 3 && instructions != null && instructions.withIndex().any { (index, instruction) ->
            if (instruction.opcode != Opcode.IGET) return@any false
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                ?: return@any false
            if (field.type != "I") return@any false
            instructions.getOrNull(index + 1)?.let { hasSparseArrayGet(it) } == true
        }
    }
)

private fun hasSparseArrayGet(instruction: Instruction): Boolean {
    if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return false
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        ?: return false
    return reference.definingClass == "Landroid/util/SparseArray;" &&
        reference.name == "get" &&
        reference.parameterTypes.map { it.toString() } == listOf("I")
}

@Suppress("unused")
val youTubeHideVideoAdsPatch = patch(
    name = "Hide video ads (YouTube)",
    description = "Stops YouTube video ads from being scheduled (pre-roll/mid-roll loader). Also enable Morphe's 'GmsCore support' + 'Spoof signature' and install MicroG-RE, otherwise the patched app crashes on startup.",
    default = true
) {
    category("Ads")
    compatibleWith(MetaCompatibilities.YOUTUBE)

    execute {
        LoadVideoAdsFingerprint.method.addInstructions(0, "return-void")
    }
}
