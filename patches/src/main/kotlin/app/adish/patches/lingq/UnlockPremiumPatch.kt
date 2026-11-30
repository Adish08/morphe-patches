package app.adish.patches.lingq

import app.adish.patches.shared.Constants.COMPATIBILITY_LINGQ
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private const val ACCOUNT_TIER_PATCH_SMALI = """
    const-string v0, "PLUS"
    iput-object v0, p0, Lcom/lingq/core/domain/user/account/model/AccountTier;->b:Ljava/lang/String;
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    iput-object v0, p0, Lcom/lingq/core/domain/user/account/model/AccountTier;->c:Ljava/lang/Boolean;
"""

private const val PROFILE_ACCOUNT_PATCH_SMALI = """
    const/4 v0, 0x0
    iput-object v0, p0, Lcom/lingq/core/domain/user/account/model/ProfileAccount;->h:Ljava/lang/Integer;
    iput-boolean v0, p0, Lcom/lingq/core/domain/user/account/model/ProfileAccount;->l:Z
    new-instance v0, Lcom/lingq/core/domain/user/account/model/AccountTier;
    invoke-direct {v0}, Lcom/lingq/core/domain/user/account/model/AccountTier;-><init>()V
    iput-object v0, p0, Lcom/lingq/core/domain/user/account/model/ProfileAccount;->j:Lcom/lingq/core/domain/user/account/model/AccountTier;
    iput-object v0, p0, Lcom/lingq/core/domain/user/account/model/ProfileAccount;->m:Lcom/lingq/core/domain/user/account/model/AccountTier;
"""

private const val SUBSCRIPTION_DETAILS_PATCH_SMALI = """
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    iput-object v0, p0, Lcom/lingq/core/domain/user/account/model/SubscriptionDetails;->h:Ljava/lang/Boolean;
    iput-object v0, p0, Lcom/lingq/core/domain/user/account/model/SubscriptionDetails;->n:Ljava/lang/Boolean;
    iput-object v0, p0, Lcom/lingq/core/domain/user/account/model/SubscriptionDetails;->o:Ljava/lang/Boolean;
    iput-object v0, p0, Lcom/lingq/core/domain/user/account/model/SubscriptionDetails;->p:Ljava/lang/Boolean;
    iput-object v0, p0, Lcom/lingq/core/domain/user/account/model/SubscriptionDetails;->q:Ljava/lang/Boolean;
"""

@Suppress("unused")
val unlockLingqPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Forces LingQ account tier to PLUS with lifetime premium and removes local card limits.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LINGQ)

    execute {
        ProfileAccountIsPremiumFingerprint.method.returnEarly(true)

        listOf(
            AccountTierDefaultConstructorFingerprint,
            AccountTierSerializerConstructorFingerprint,
        ).forEach { fp ->
            fp.method.apply {
                addInstructions(instructions.lastIndex, ACCOUNT_TIER_PATCH_SMALI)
            }
        }

        listOf(
            ProfileAccountConstructorFingerprint,
            ProfileAccountSerializerConstructorFingerprint,
        ).forEach { fp ->
            fp.method.apply {
                addInstructions(instructions.lastIndex, PROFILE_ACCOUNT_PATCH_SMALI)
            }
        }

        listOf(
            SubscriptionDetailsConstructorFingerprint,
            SubscriptionDetailsSerializerConstructorFingerprint,
        ).forEach { fp ->
            fp.method.apply {
                addInstructions(instructions.lastIndex, SUBSCRIPTION_DETAILS_PATCH_SMALI)
            }
        }
    }
}
