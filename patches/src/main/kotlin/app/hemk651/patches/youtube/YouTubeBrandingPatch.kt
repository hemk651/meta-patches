/*
 * Meta Patches — YouTube Revancify branding.
 *
 * Applies the Revancify name and (optionally) logo to the patched YouTube
 * app: the launcher label becomes the chosen app name and the launcher
 * icon can be replaced with a custom image, following the Revancify
 * convention of a rebranded patched app.
 *
 * This file is part of Meta Patches, licensed under the GNU General Public
 * License version 3. https://www.gnu.org/licenses/gpl-3.0.html
 */

package app.hemk651.patches.youtube

import app.hemk651.patches.shared.MetaCompatibilities
import app.morphe.patcher.patch.ImageSize
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.imageOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element
import org.w3c.dom.NodeList
import java.io.File

private const val ORIGINAL_PACKAGE_NAME = "com.google.android.youtube"

/** New drawable created when a custom launcher icon is supplied. */
private const val CUSTOM_ICON_RESOURCE = "ic_revancify_launcher"

@Suppress("unused")
val youTubeBrandingPatch = patch(
    name = "Revancify branding",
    description = "Rename YouTube to Revancify (or a custom name) and replace the launcher icon with the Revancify logo or a custom image. This patch intentionally does not rename the package: package renaming must go through Morphe GmsCore support for MicroG pairing. IMPORTANT: when applying YouTube patches in Morphe Manager, also enable Morphe's 'GmsCore support' and 'Spoof signature' patches (Morphe source) and install MicroG-RE — without them the patched app crashes on startup from the signature mismatch.",
    default = false
) {
    category("Branding & clone")
    compatibleWith(MetaCompatibilities.YOUTUBE)

    val appName by stringOption(
        key = "appName",
        default = "Revancify",
        title = "App name",
        description = "Launcher name for the patched app.",
        required = false
    )

    val customIcon by imageOption(
        key = "customIcon",
        default = null,
        title = "Custom launcher icon",
        description =
            "Optional image (PNG/JPG) used as the launcher icon. Leave empty to keep the original YouTube icon.",
        required = false,
        allowedExtensions = listOf("png", "jpg", "jpeg"),
        recommendedSize = ImageSize(1024, 1024)
    )

    execute {
        val name = appName?.takeIf { it.isNotBlank() && !it.startsWith("@") } ?: "Revancify"

        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            if (manifest.getAttribute("package") == ORIGINAL_PACKAGE_NAME) {
                println(
                    "WARNING: stock YouTube package detected. For the patched app to open, " +
                        "also enable 'MicroG support (YouTube)' from this bundle (or Morphe's 'GmsCore support') " +
                        "and install MicroG-RE; otherwise it crashes on startup (signature mismatch)."
                )
            }

            fun relabel(tag: String) {
                val nodes: NodeList = manifest.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val element = nodes.item(i) as? Element ?: continue
                    if (element.hasAttribute("android:label")) {
                        element.setAttribute("android:label", name)
                    }
                }
            }
            relabel("application")
            relabel("activity-alias")

            // Rebrand the Morphe extension settings surface (header text and
            // settings icons added by Morphe patches) as Revancify.
            document("res/values/strings.xml").use { doc ->
                val strings = doc.getElementsByTagName("string")
                for (i in 0 until strings.length) {
                    val element = strings.item(i) as? Element ?: continue
                    // Only rewrite plain single-text-node strings; flattening
                    // markup (xliff:g, b/i tags) or escapes can corrupt them.
                    if (element.childNodes.length != 1 ||
                        element.childNodes.item(0).nodeType != org.w3c.dom.Node.TEXT_NODE
                    ) continue
                    val text = element.textContent ?: continue
                    if (text.startsWith("http")) continue
                    val replaced = (if (text == "YouTube") name else text)
                        .replace("Morphe", "Revancify")
                        .replace("MORPHE", "REVANCIFY")
                    if (replaced != text) element.textContent = replaced
                }
            }
            val settingsIconVector = """
                <?xml version="1.0" encoding="utf-8"?>
                <vector xmlns:android="http://schemas.android.com/apk/res/android"
                    android:width="24dp" android:height="24dp"
                    android:viewportWidth="24" android:viewportHeight="24">
                    <path android:fillColor="#FF0033"
                        android:pathData="M3,5 L21,5 A2,2 0 0,1 23,7 L23,17 A2,2 0 0,1 21,19 L3,19 A2,2 0 0,1 1,17 L1,7 A2,2 0 0,1 3,5 Z"/>
                    <path android:fillColor="#FFFFFF" android:pathData="M9,8 L17,12 L9,16 Z"/>
                </vector>
            """.trimIndent()
            listOf(
                "morphe_settings_logo",
                "morphe_settings_icon_dark",
                "morphe_settings_icon_light",
                "morphe_settings_icon_bold_dark",
                "morphe_settings_icon_bold_light",
                "morphe_settings_icon_dynamic",
                "morphe_settings_screen_morphe",
                "morphe_settings_screen_morphe_bold"
            ).forEach { iconName ->
                val iconFile = resourceFile("res/drawable/$iconName.xml")
                if (iconFile.exists()) iconFile.writeText(settingsIconVector)
            }
            val stringsDir = resourceFile("assets/morphe/strings")
            if (stringsDir.isDirectory) {
                stringsDir.listFiles()?.forEach { file ->
                    if (file.extension == "json") {
                        val original = file.readText()
                        val replaced = original
                            .replace("Morphe", "Revancify")
                            .replace("MORPHE", "REVANCIFY")
                        if (replaced != original) file.writeText(replaced)
                    }
                }
            }

            if (customIcon != null) {
                installCustomIcon(customIcon!!, manifest)
            } else {
                RevancifyLogo.installDefaultIcon(manifest, CUSTOM_ICON_RESOURCE)
            }
        }
    }
}

/**
 * Copies the chosen image into a new drawable resource, registers it in public.xml and points
 * the launcher components at it. Same approach as the Clone package patch: the original image
 * bytes are kept and the launcher scales the drawable to its icon bounds.
 */
private fun installCustomIcon(iconPath: String, manifest: Element) {
    val source = File(iconPath)
    check(source.isFile) { "Custom launcher icon does not exist: $iconPath" }

    val extension = source.extension.lowercase()
    check(extension in setOf("png", "jpg", "jpeg")) {
        "Custom launcher icon must be a PNG or JPEG image: $iconPath"
    }

    val destination = resourceFile("res/drawable/$CUSTOM_ICON_RESOURCE.$extension")
    destination.parentFile?.mkdirs()
    source.copyTo(destination, overwrite = true)

    document("res/values/public.xml").use { it.ensurePublicDrawableResource(CUSTOM_ICON_RESOURCE) }

    val reference = "@drawable/$CUSTOM_ICON_RESOURCE"
    val components = mutableListOf<Element>()
    listOf("application", "activity", "activity-alias").forEach { tag ->
        val nodes: NodeList = manifest.getElementsByTagName(tag)
        for (i in 0 until nodes.length) (nodes.item(i) as? Element)?.let { components += it }
    }

    components.forEach { component ->
        component.setAttribute("android:icon", reference)
        if (component.hasAttribute("android:roundIcon")) {
            component.setAttribute("android:roundIcon", reference)
        }
    }
}


/** Embedded default Revancify logo (512x512 PNG), used when no custom icon is supplied. */
internal object RevancifyLogo {
    private const val BASE64 =
        "iVBORw0KGgoAAAANSUhEUgAAAgAAAAIACAYAAAD0eNT6AAAS+klEQVR4nO3dTYjW1R7A8TMz5iQJ40qkRUZI5KZSbrSRXhaGRFSG" +
        "EEEE4SKIIHsjonGVRgRB1CZooaAg7YqKQCiKhCTDkoo2N4uCKDJMdCFhzl2E3Rkdx3me5/9yzvl9PnA3l57pzHn4n993zjNaSgAA" +
        "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAADA+cb6XgAXNzU1NdP3GgBGdeLECbMmQ96UnhnyQGTioD82vkOGPcCliYJu2OQW" +
        "GfgAoxME7bCpDTLwAdonCJphE0dk6AP0RwwMz8YNyeAHyIcQGJwNG4ChD5A/MbA4NmkRDH6A8giBhdmcBRj8AOUTAvOzKfMw+AHq" +
        "IwTmshmzGPwA9RMC/7AJyeAHiCh6CIT+5g1+AKKGwHjfC+iL4Q9ASnHnQbjqifpGA3BpkW4DQt0AGP4ALCTSnAhROpHeUACaUftt" +
        "QPU3AIY/AMOofX5UHQC1v3kAtKvmOVLl9UbNbxgA/ajtI4HqbgAMfwDaUNt8qSoAantzAMhLTXOmmgCo6U0BIF+1zJviP8+o5Y0A" +
        "oDwl/15A0TcAhj8AfSp5DhUbACVvOgD1KHUeFRkApW42AHUqcS4VFwAlbjIA9SttPhUVAKVtLgCxlDSnigmAkjYVgLhKmVdFBEAp" +
        "mwkAKZUxt7IPgBI2EQDOl/v8yj4AAIDmZR0AudcTACwk5zmWbQDkvGkAsFi5zrMsAyDXzQKAYeQ417ILgBw3CQBGldt8yy4AAID2" +
        "ZRUAudURADQppzmXTQDktCkA0JZc5l0WAZDLZgBAF3KYe1kEAADQrd4DIIcKAoCu9T3/eg2Avr95AOhTn3Ow9xsAAKB7vQWAn/4B" +
        "oL952EsAGP4A8H99zEUfAQBAQJ0HgJ/+AeBCXc9HNwAAEFCnAeCnfwC4uC7npBsAAAioswDw0z8AXFpX89INAAAE1EkA+OkfABav" +
        "i7npBgAAAmo9APz0DwCDa3t+ugEAgIBaDQA//QPA8Nqco24AACAgAQAAAbUWAK7/AWB0bc1TNwAAEFArAeCnfwBoThtz1Q0AAAQk" +
        "AAAgoMYDwPU/ADSv6fnqBgAAAhIAABCQAACAgBoNAJ//A0B7mpyzbgAAICABAAABCQAACKixAPD5PwC0r6l56wYAAAISAAAQkAAA" +
        "gIAEAAAE1EgA+AVAAOhOE3PXDQAABCQAACAgAQAAAQkAAAhIAABAQAIAAAIaOQD8EUAA6N6o89cNAAAEJAAAICABAAABCQAACEgA" +
        "AEBAAgAAAhIAABCQAACAgAQAAAQkAAAgIAEAAAEJAAAISAAAQEACAAACEgAAEJAAAICABAAABCQAACAgAQAAAQkAAAhIAABAQAIA" +
        "AAISAAAQkAAAgIAEAAAEJAAAICABAAABCQAACEgAAEBAAgAAAhIAABCQAACAgAQAAAQkAAAgIAEAAAEJAAAISAAAQEACAAACEgAA" +
        "EJAAAICABAAABCQAACAgAQAAAQkAAAhIAABAQAIAAAISAAAQkAAAgIAEAAAEJAAAICABAAABCQAACEgAAEBAAgAAAhIAABCQAACA" +
        "gAQAAAQkAAAgIAEAAAEJAAAISAAAQEACAAACEgAAEJAAAICABAAABCQAACAgAQAAAQkAAAhIAABAQAIAAAISAAAQkAAAgICW9L0A" +
        "yvDniTV9LwEYwIqp//a9BDInALiAYQ/lm+85FgXMJgAw8CGI8591QRCbAAjM4IfYzp0BQiAmARCMoQ+cb/a5IAbiEABBGPzAYrgV" +
        "iEMAVM7gB4YhBOrn7wGomOEPjMo5Ui83ABXywAJNchtQJzcAlTH8gbY4X+oiACri4QTa5pyph48AKuCBBLrkI4E6uAEonOEP9MX5" +
        "UzYBUDAPH9A351C5BEChPHRALpxHZRIABfKwAblxLpVHABTGQwbkyvlUFgFQEA8XkDvnVDkEAAAEJAAKoaqBUjivyiAACuBhAkrj" +
        "3MqfAMichwgolfMrbwIAAAISABlTz0DpnGP5EgCZ8tAAtXCe5UkAAEBAAiBDahmojXMtPwIAAAISAJlRyUCtnG95EQAAEJAAAICA" +
        "BEBGXI8BtXPO5UMAAEBAAiATqhiIwnmXBwEAAAEJAAAISAAAQEACIAM+DwOice71TwAAQEACAAACEgDQppkv+l4BwLwEALRt5gsh" +
        "AGRHAPTML8IEIgRgDudfvwQAdE0IABkQANAXIQD0SABA34QA0AMBALkQAkCHBADkRggAHRAAkCshALRIAEDuhADQAgEApRACQIME" +
        "AJRGCAANEABQKiEAjEAAQOmEADAEAQC1EALAAAQA1EYIAIsgAKBWQgBYgACA2gkBYB4CAKIQAsAsAgCiEQJAEgAQlxCA0AQARCcE" +
        "ICQBAPxDCEAoAgCYSwhACAIAmJ8QgKoJAGBhQgCqJACAxRECUBUBAAxGCEAVBAAwHCEARRMAwGiEABRJAADNEAJQFAEANEsIQBEE" +
        "ANAOIQBZEwBAu4QAZEkAAN0QApAVAQB0SwhAFgQA0A8hAL0SAEC/hAD0QgAAeRAC0CkBAORFCEAnBACQJyEArVrS9wIA5jX2n75X" +
        "AFUTAEBeDH7ohAAA8mDwQ6cEANAvgx96IQCAfhj80CsBAHTL4IcsCACgGwY/ZEUAAO0y+CFLAgBoh8EPWRMAQLMMfiiCAACaYfBD" +
        "UQQAMBqDH4okAIDhGPxQNAEADMbghyoIAGBxDH6oigAAFmbwQ5UEADA/gx+qJgCAuQx+CEEAAP8w+CEUAQDRGfwQkgCAqAx+CE0A" +
        "QDQGP5AEAMRh8AOzCAConcEPzEMAQK0MfmABAgBqY/ADiyAAoBYGPzAAAQClM/iBIQgAKJXBD4xAAEBpDH6gAQIASmHwAw0SAJA7" +
        "gx9ogQCAXBn8QIsEAOTG4Ac6IAAgFwY/0CEBAH0z+IEeCADoi8EP9EgAQNcMfiAD430vILoVU//tewl0Zew/hj/M4vzrlxsAaJuh" +
        "D2TIDQC0yfAHMiUAACAgAQAAAQmADPhFGCAa517/BAAABCQAACAgAQAAAQmATPg8DIjCeZcHAQAAAQmAjKhioHbOuXwIAAAISAAA" +
        "QEACIDOux4BaOd/yIgAAICABkCGVDNTGuZYfAQAAAQmATKlloBbOszwJgIx5aIDSOcfyJQAAICABkDn1DJTK+ZU3AVAADxFQGudW" +
        "/gRAITxMQCmcV2UQAAAQkAAoiKoGcuecKocAKIyHC8iV86ksAqBAHjIgN86l8giAQnnYgFw4j8okAArmoQP65hwqlwAonIcP6Ivz" +
        "p2xL+l4Aozv3EP55Yk3PKwEiMPjr4AagIh5KoG3OmXoIgMp4OIG2OF/q4iOACvlIAGiSwV8nNwAV89ACo3KO1MsNQOXcBgDDMPjr" +
        "JwCCEALAYhj8cQiAYGY/3GIASMnQj0oABOZWAGIz+GMTAFxwCAgCqJOBz2wCgAvMd0iIAiiLYc+lCAAWxWECUBd/DwAABCQAACAg" +
        "AQAAAQkAAAhIAABAQAIAAAISAAAQkAAAgIAEAAAEJAAAICABAAABCQAACEgAAEBAAgAAAhIAABCQAACAgAQAAAQkAAAgIAEAAAEJ" +
        "AAAISAAAQEACAAACEgAAEJAAAICABAAABCQAACAgAQAAAQkAAAhIAABAQAIAAAISAAAQkAAAgIAEAAAEJAAAICABAAABLel7AcCl" +
        "PfTQQ+m1115r9GvOzMykv/76K505cyadPHkyHT9+PP3222/pp59+St9//336+uuv05dffpmOHz/e6L8XyIMAgKDGxsbS5ORkmpyc" +
        "TFdccUVatWpVWrt27Zx/5uzZs+nIkSPp/fffT2+99Vb6+eefe1ot0DQfAQAXNT4+ntatW5emp6fTkSNH0q5du9K1117b97KABggA" +
        "YFHGx8fT5s2b04EDB9JTTz2VxsbG+l4SMAIBAAxk6dKlafv27enNN99MExMTfS8HGJIAAIayZcuW9PLLL/e9DGBIAgAY2tatW9Om" +
        "TZv6XgYwBAEAjGTHjh0+CoACCQBgJGvWrEkbN27sexnAgAQAMLItW7b0vQRgQP4iIKjY+vXr09GjRy/4/y+//PK0fPnydNVVV6Xr" +
        "r78+3X333en2228f+o/2bdiwYdSlAh1zAwABnT59Oh07diwdPnw47d69O913333pzjvvTMeOHRvq661atSqtXLmy4VUCbRIAQEop" +
        "pc8++yw98MADaWZmZqjXr169uuEVAW0SAMC/Dh06lPbv3z/Ua6emphpeDdAmAQDM8dFHHw31usnJyYZXArRJAABz/PDDD0O97tSp" +
        "Uw2vBGiTAADmOHny5FCvO3HiRMMrAdokAIA5hvksf2ZmJv3444/NLwZojQAA5rjmmmsGfs3Ro0fTn3/+2fxigNYIAGCOO+64Y+DX" +
        "fPrppy2sBGiTAAD+tWHDhnTbbbcN/Lq9e/c2vxigVQIASCmldMstt6Q9e/YM/LqDBw+mL774ooUVAW3y3wKAgCYnJ9Py5cvT1Vdf" +
        "nW644YZ0zz33pFtvvXXgr3PmzJn01FNPtbBCoG0CACp2+PDhVr/+9PR0+vbbb1v9dwDt8BEAMJSXXnopvfHGG30vAxiSGwBgIKdO" +
        "nUqPPfZYevvtt/teCjACNwDAovz9999p79696aabbjL8oQJuAIAF/fLLL2nfvn1p7969Q/93AoD8uAEAFrRkyZK0YsWKNDY21vdS" +
        "gAYJAGBBK1euTFu3bk2HDh1K09PTackSF4dQAwEALMrExER6+umn0759+9KyZcv6Xg4wIgEADGTjxo1p165daWJiou+lACMQAMDA" +
        "Nm3alKanp/teBjACAQAVW79+fVqxYsW//1u1alW67rrr0r333ptef/319Pvvvw/9tR9//PG0YcOGBlcLdEkAQCCnT59Ov/76a/r4" +
        "44/T9u3b07p169Lu3buH+lrj4+Pp1VdfTUuXLm12kUAnBAAEdurUqbRt27b0yiuvDPX6NWvWpEcffbThVQFdEABAeuGFF9K77747" +
        "1GufeOKJtGLFimYXBLRu5AA4ceKEvx0EKrBt27ahfidgamoqbdu2rfkFAQsadf66AQBSSin98ccfaceOHUO99pFHHkkrV65seEVA" +
        "mwQA8K89e/ak7777buDXLVu2LD355JMtrAhoiwAA/nX27Nm0c+fOoV778MMPpyuvvLLhFQFtEQDAHO+991766quvBn7d5ORkeuaZ" +
        "Z5pfENAKAQBc4MUXXxzqdQ8++GBavXp1w6sB2iAAgAvs378/ff755wO/7rLLLkvPPvtsCysCmtZIAPijgFCfYX8X4P77709r1qxp" +
        "eDXAbE3MXTcAwLw++eSTdODAgYFfNzExkZ577rkWVgQ0SQAAFzXs3wuwefPmtHbt2oZXAzRJAAAXdfDgwfThhx8O/Lrx8fH0/PPP" +
        "t7AioCkCAFjQsL8LcNddd6Ubb7yx2cUAjWksAPwiINTp8OHD6YMPPhjqtW4BoHlNzVs3AMAl7dy5M83MzAz8uo0bN6abb765hRUB" +
        "oxIAwCV988036Z133hnqtdPT0w2vBmhCo9f2U1NTg/+IAAAsWpYfAfg9AABoT5Nz1kcAABCQAACAgAQAAATUeAD4PQAAaF7T89UN" +
        "AAAEJAAAIKBWAsDHAADQnDbmqhsAAAiotQBwCwAAo2trnroBAICABAAABNRqAPgYAACG1+YcdQMAAAG1HgBuAQBgcG3PTzcAABBQ" +
        "JwHgFgAAFq+LuekGAAAC6iwA3AIAwKV1NS/dAABAQJ0GgFsAALi4LuekGwAACKjzAHALAAAX6no+ugEAgIB6CQC3AADwf33Mxd5u" +
        "AEQAAPQ3D30EAAAB9RoAbgEAiKzPOdj7DYAIACCivudf7wEAAHQviwDou4IAoEs5zL0sAiClPDYDANqWy7zLJgBSymdTAKANOc25" +
        "rAIAAOhGdgGQUx0BQFNym2/ZBUBK+W0SAIwix7mWZQCklOdmAcCgcp1n2QZASvluGgAsRs5zLOsAAADakX0A5FxPAHAxuc+v7AMg" +
        "pfw3EQBmK2FuFREAKZWxmQBQyrwqJgBSKmdTAYippDlVVACkVNbmAhBHafOpuABIqbxNBqBuJc6lIgMgpTI3G4D6lDqPig2AlMrd" +
        "dADqUPIcKnbh55uamprpew0AxFDy4D+n6BuA2Wp4MwDIXy3zppoASKmeNwWAPNU0Z6oKgJTqenMAyEdt86Wqb+Z8fi8AgFHVNvjP" +
        "qe4GYLZa3zQAulHzHKk6AFKq+80DoD21z4+qv7nz+UgAgEupffCfU/0NwGxR3lQAhhNpToT5Rs/nNgCAcyIN/nNC3QDMFvHNBuBC" +
        "UedByG/6fG4DAOKJOvjPCf3Nn08IANQv+uA/xybMQwgA1Mfgn8tmLEAIAJTP4J+fTVkEIQBQHoN/YTZnAEIAIH8G/+LYpCGJAYB8" +
        "GPqDs2EjEgIA/TH4h2fjGiQGANpn6DfDJrZIEACMzsBvh03tkCAAuDQDvxs2uWeiAIjMsO+Pjc+YOABqYMgDAAAAAAAAAAAAAAAA" +
        "AAAAAAAAAAAAAAAAAAAAAACF+h+OGl535pHbTAAAAABJRU5ErkJggg=="

    fun installDefaultIcon(manifest: Element, resourceName: String) {
        val destination = resourceFile("res/drawable/$resourceName.png")
        destination.parentFile?.mkdirs()
        destination.writeBytes(java.util.Base64.getDecoder().decode(BASE64))

        document("res/values/public.xml").use { it.ensurePublicDrawableResource(resourceName) }

        val reference = "@drawable/$resourceName"
        val components = mutableListOf<Element>()
        listOf("application", "activity", "activity-alias").forEach { tag ->
            val nodes: NodeList = manifest.getElementsByTagName(tag)
            for (i in 0 until nodes.length) (nodes.item(i) as? Element)?.let { components += it }
        }
        components.forEach { component ->
            component.setAttribute("android:icon", reference)
            if (component.hasAttribute("android:roundIcon")) {
                component.setAttribute("android:roundIcon", reference)
            }
        }
    }
}

private fun org.w3c.dom.Document.ensurePublicDrawableResource(name: String) {
    val publicNodes = getElementsByTagName("public")
    val typeIds = mutableListOf<Long>()
    for (i in 0 until publicNodes.length) {
        val resource = publicNodes.item(i) as? Element ?: continue
        if (resource.getAttribute("name") == name) {
            check(resource.getAttribute("type") == "drawable") {
                "Resource $name already exists with another type"
            }
            return
        }
        if (resource.getAttribute("type") == "drawable") {
            typeIds += resource.getAttribute("id").removePrefix("0x").toLong(16)
        }
    }

    check(typeIds.isNotEmpty()) { "Unable to allocate public drawable resource $name" }
    val typePrefix = typeIds.first() and 0xffff0000L
    check(typeIds.all { it and 0xffff0000L == typePrefix }) {
        "Unexpected public resource type IDs for drawable"
    }
    val newId = typeIds.max() + 1L
    check(newId and 0xffff0000L == typePrefix) { "No public resource IDs remain for drawable" }

    documentElement.appendChild(
        createElement("public").apply {
            setAttribute("type", "drawable")
            setAttribute("name", name)
            setAttribute("id", "0x%08x".format(newId))
        }
    )
}

