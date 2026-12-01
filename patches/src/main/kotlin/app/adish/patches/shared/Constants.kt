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

    val COMPATIBILITY_ASTROSAGE = Compatibility(
        name = "AstroSage Kundli",
        packageName = "com.ojassoft.astrosage",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF6F00,
        targets = listOf(
            AppTarget(version = "32.6", minSdk = 23, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_BLINKIST = Compatibility(
        name = "Blinkist",
        packageName = "com.blinkslabs.blinkist.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2CE080,
        targets = listOf(
            AppTarget(version = "10.10.13", minSdk = 29, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_HEADWAY = Compatibility(
        name = "Headway",
        packageName = "com.headway.books",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0066FF,
        targets = listOf(
            AppTarget(version = "3.184.0", minSdk = 32, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
