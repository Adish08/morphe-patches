package app.adish.patches.astrosage

import app.adish.patches.shared.Constants.COMPATIBILITY_ASTROSAGE
import app.adish.patches.shared.createGmsCoreSupportPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags

private const val SPOOFED_SIGNATURE_SHA1 = "22766373255565a76cfad9cc2790a8cbd4f58253"

private object AstroSageUserPlanFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("PurchasePlan", "USER_PLAN"),
)

@Suppress("unused")
val unlockAstroSagePremiumPatch = patch(
    name = "Unlock Premium",
    description = "Sets AstroSage active user plan to Dhruv/top-tier (plan 11) and removes plan-gated ads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ASTROSAGE)

    execute {
        AstroSageUserPlanFingerprint.method.returnEarly(11)
    }
}

@Suppress("unused")
val astroSageGmsCoreSupportPatch = createGmsCoreSupportPatch(
    compatibility = COMPATIBILITY_ASTROSAGE,
    spoofedSignatureSha1 = SPOOFED_SIGNATURE_SHA1,
)
