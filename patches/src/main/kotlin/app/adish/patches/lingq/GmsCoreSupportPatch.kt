package app.adish.patches.lingq

import app.adish.patches.shared.Constants.COMPATIBILITY_LINGQ
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags

private const val GMS_CORE_VENDOR_GROUP_ID = "app.revanced"
private const val FROM_PACKAGE_NAME = "com.linguist"
private const val TO_PACKAGE_NAME = "com.linguist.morphe"
private const val SPOOFED_SIGNATURE_SHA1 = "ae86639acf06aa48403837819cb50ffd1a386fa3"

private object LingqGooglePlayUtilityFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    filters = listOf(
        string("MetadataValueReader"),
        string("This should never happen."),
        string("com.google.android.gms"),
    ),
)

private object LingqServiceCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Google Play Services not available"),
)

private val GMS_PERMISSIONS = setOf(
    "com.google.android.c2dm.permission.RECEIVE",
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.gms.auth.api.phone.permission.SEND",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.gms.permission.AD_ID_NOTIFICATION",
    "com.google.android.googleapps.permission.GOOGLE_AUTH",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
    "com.google.android.gtalkservice.permission.GTALK_SERVICE",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
)

private val GMS_ACTIONS = setOf(
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.UNREGISTER",
    "com.google.android.gcm.intent.SEND",
    "com.google.android.gms.accounts.ACCOUNT_SERVICE",
    "com.google.android.gms.auth.GOOGLE_SIGN_IN",
    "com.google.android.gms.auth.login.LOGIN",
    "com.google.android.gms.auth.service.START",
    "com.google.android.gms.auth.account.authapi.START",
    "com.google.android.gms.auth.account.data.service.START",
    "com.google.android.gms.auth.api.credentials.PICKER",
    "com.google.android.gms.auth.api.credentials.service.START",
    "com.google.android.gms.auth.api.identity.service.authorization.START",
    "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
    "com.google.android.gms.auth.api.identity.service.signin.START",
    "com.google.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.blockstore.service.START",
    "com.google.android.gms.clearcut.service.START",
    "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
    "com.google.android.gms.common.service.START",
    "com.google.android.gms.credential.manager.service.firstparty.START",
    "com.google.android.gms.measurement.START",
    "com.google.android.gms.phenotype.service.START",
    "com.google.android.gms.signin.service.START",
    "com.google.iid.TOKEN_REQUEST",
)

private val GMS_AUTHORITIES = setOf(
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.chimera",
    "com.google.android.gms.fonts",
    "com.google.android.gms.phenotype",
    "com.google.android.gsf.gservices",
    "com.google.android.gsf.subscribedfeeds",
    "com.google.settings",
)

/**
 * Redirects Google Play Services calls and manifest references to MicroG/GmsCore (`app.revanced.android.gms`)
 * for LingQ without root.
 */
@Suppress("unused")
val lingqGmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Allows LingQ to use MicroG/GmsCore for Google login without root.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LINGQ)

    execute {
        LingqGooglePlayUtilityFingerprint.method.returnEarly(0)
        runCatching { LingqServiceCheckFingerprint.method }.getOrNull()?.returnEarly()

        val exactReplacements = listOf(
            "com.google" to GMS_CORE_VENDOR_GROUP_ID,
            "com.google.android.gms" to "$GMS_CORE_VENDOR_GROUP_ID.android.gms",
            "$FROM_PACKAGE_NAME.fileprovider" to "$TO_PACKAGE_NAME.fileprovider",
        ) + (GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES).map { fromString ->
            fromString to fromString.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)
        }

        replaceStrings(exactReplacements.map { (from, to) -> string(from) to to })

        val authoritiesPrefix = GMS_AUTHORITIES.map { it to "content://$it" }
        replaceStrings(string("content://", StringComparisonType.STARTS_WITH)) { _, _, str ->
            authoritiesPrefix.firstNotNullOfOrNull { (authority, uriPrefix) ->
                if (str.startsWith(uriPrefix)) {
                    str.replace(
                        uriPrefix,
                        "content://${authority.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)}",
                    )
                } else {
                    null
                }
            }
        }

        val manifestTransformations = mapOf(
            "$FROM_PACKAGE_NAME.permission.C2D_MESSAGE" to "$TO_PACKAGE_NAME.permission.C2D_MESSAGE",
            "$FROM_PACKAGE_NAME.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" to
                "$TO_PACKAGE_NAME.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            "com.google.android.c2dm" to "$GMS_CORE_VENDOR_GROUP_ID.android.c2dm",
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements().forEach { element ->
                element.attributeNames.forEach attributes@{ name ->
                    val value = element.attribute(name) ?: return@attributes
                    var replaced = if ((name == "package" || name == "android:authorities") &&
                        value.startsWith(FROM_PACKAGE_NAME)
                    ) {
                        TO_PACKAGE_NAME + value.removePrefix(FROM_PACKAGE_NAME)
                    } else {
                        value
                    }
                    manifestTransformations.forEach { (from, to) -> replaced = replaced.replace(from, to) }
                    if (replaced != value) element.setAttribute(name, replaced)
                }
            }

            manifest.elements("queries").firstOrNull()?.let { queries ->
                queries.appendChild("package") {
                    setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms")
                }
            }

            manifest.elements("application").first().let { application ->
                application.appendChild("meta-data") {
                    setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_NAME")
                    setAttribute("android:value", FROM_PACKAGE_NAME)
                }
                application.appendChild("meta-data") {
                    setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_SIGNATURE")
                    setAttribute("android:value", SPOOFED_SIGNATURE_SHA1)
                }
            }
        }
    }
}
