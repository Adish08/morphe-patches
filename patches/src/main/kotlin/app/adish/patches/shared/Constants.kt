package app.adish.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_JAINPANCHANG = Compatibility(
        name = "Jain Panchang",
        packageName = "com.jaindarshan.panchangtithi",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xD50000,
        targets = listOf(
            AppTarget(version = "10.4.2", description = "Verified build"),
            AppTarget(version = "10.2"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_LINGQ = Compatibility(
        name = "LingQ",
        packageName = "com.linguist",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2F7CF6,
        targets = listOf(
            AppTarget(version = "7.0.36", minSdk = 32, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
