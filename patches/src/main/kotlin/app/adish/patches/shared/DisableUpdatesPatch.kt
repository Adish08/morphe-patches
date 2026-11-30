package app.adish.patches.shared

import app.adish.patches.shared.Constants.COMPATIBILITY_JAINPANCHANG
import app.adish.patches.shared.Constants.COMPATIBILITY_LINGQ
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.one4wall.patches.shared.Constants.ONE4WALL

@Suppress("unused")
val disableUpdatesPatch = patch(
    name = "Disable update check",
    description = "Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE.",
    default = true,
) {
    compatibleWith(
        ONE4WALL,
        COMPATIBILITY_LINGQ,
        COMPATIBILITY_JAINPANCHANG,
    )

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }
    }
}
