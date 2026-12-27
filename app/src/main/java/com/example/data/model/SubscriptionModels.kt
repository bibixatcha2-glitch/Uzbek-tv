package com.example.data.model

import androidx.compose.runtime.Immutable

enum class SubscriptionTier(
    val title: String,
    val priceUsd: Int,
    val priceCents: Long,
    val maxQualityLabel: String,
    val deviceLimit: Int,
    val perks: List<String>,
) {
    FREE(
        title = "Bepul",
        priceUsd = 0,
        priceCents = 0L,
        maxQualityLabel = "480p",
        deviceLimit = 1,
        perks = listOf(
            "Asosiy ochiq kanallar",
            "Standart video sifati",
            "1 ta qurilma",
        ),
    ),
    START(
        title = "Start",
        priceUsd = 1,
        priceCents = 100L,
        maxQualityLabel = "720p HD",
        deviceLimit = 1,
        perks = listOf(
            "O‘zbekistonning barcha ochiq TV kanallari",
            "720p HD sifatda silliq ko‘rish",
            "20 tagacha saqlangan kanal va film",
            "1 ta qurilma",
        ),
    ),
    PRO(
        title = "Pro",
        priceUsd = 5,
        priceCents = 500L,
        maxQualityLabel = "1080p Full HD",
        deviceLimit = 2,
        perks = listOf(
            "O‘zbekiston + 2000+ jahon telekanallari",
            "1080p Full HD yuqori sifat",
            "Cheksiz saqlanganlar va shaxsiy M3U import",
            "Sport va kino kanallarga ustuvor ulanish",
            "2 ta qurilma",
        ),
    ),
    PREMIUM(
        title = "Premium",
        priceUsd = 10,
        priceCents = 1000L,
        maxQualityLabel = "4K HDR",
        deviceLimit = 4,
        perks = listOf(
            "Barcha kanallar, kino va 2000+ jahon TV cheksiz",
            "4K HDR eng yuqori sifat va tezkor bufer",
            "Setanta Sports 1 va 2 tezkor M3U8 boshqaruvi",
            "Reklamasiz va barcha maxsus glass mavzular",
            "4 ta qurilma",
        ),
    );

    companion object {
        fun fromKey(key: String): SubscriptionTier =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: FREE
    }
}

@Immutable
data class UserAccount(
    val username: String,
    val fullName: String,
    val balanceCents: Long,
    val tier: SubscriptionTier,
    val planExpiresAt: Long?,
    val isLifetime: Boolean,
    val usedPromos: Set<String>,
    val linkedCardLast4: String?,
    val linkedCardBrand: String?,
    val linkedCardExpiry: String?,
    val linkedCardHolder: String?,
    val createdAt: Long,
) {
    val isPlanActive: Boolean
        get() = when {
            tier == SubscriptionTier.FREE -> false
            isLifetime -> true
            planExpiresAt == null -> true
            else -> planExpiresAt > System.currentTimeMillis()
        }

    val effectiveTier: SubscriptionTier
        get() = if (isPlanActive) tier else SubscriptionTier.FREE

    val balanceFormatted: String
        get() {
            val dollars = balanceCents / 100L
            val cents = kotlin.math.abs(balanceCents % 100L)
            return "$%d.%02d".format(dollars, cents)
        }
}

@Immutable
data class WalletTransaction(
    val id: Long,
    val title: String,
    val subtitle: String,
    val amountCents: Long,
    val isCredit: Boolean,
    val timestamp: Long,
) {
    val formattedAmount: String
        get() {
            val dollars = amountCents / 100L
            val cents = kotlin.math.abs(amountCents % 100L)
            val sign = if (isCredit) "+" else "-"
            return if (amountCents == 0L) "PROMO" else "$sign$%d.%02d".format(dollars, cents)
        }
}

data class PromoReward(
    val code: String,
    val tier: SubscriptionTier,
    val isLifetime: Boolean,
    val durationDays: Int,
    val description: String,
)

object PromoCodeCatalog {
    const val LIFETIME_PREMIUM_CODE = "nukusweb1"

    val proOneMonthCodes: List<String> = listOf(
        "UZPRO1",
        "TVPRO30",
        "KINO2026",
        "SPORT30",
        "UZSTREAM1",
    )

    fun resolve(rawCode: String): PromoReward? {
        val normalized = rawCode.trim()
        if (normalized.equals(LIFETIME_PREMIUM_CODE, ignoreCase = true)) {
            return PromoReward(
                code = LIFETIME_PREMIUM_CODE,
                tier = SubscriptionTier.PREMIUM,
                isLifetime = true,
                durationDays = 0,
                description = "Cheksiz (umrbod) Premium obuna!",
            )
        }
        val matchedPro = proOneMonthCodes.firstOrNull { it.equals(normalized, ignoreCase = true) }
        if (matchedPro != null) {
            return PromoReward(
                code = matchedPro,
                tier = SubscriptionTier.PRO,
                isLifetime = false,
                durationDays = 30,
                description = "1 oylik Pro obuna (30 kun)!",
            )
        }
        return null
    }
}
