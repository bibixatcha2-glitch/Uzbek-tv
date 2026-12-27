package com.example.data.payment

import android.net.Uri
import android.util.Base64
import com.example.BuildConfig
import com.example.data.model.SubscriptionTier
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class PaymentProvider(val title: String, val officialPortalUrl: String) {
    PAYME("Payme", "https://merchant.payme.uz"),
    CLICK("Click", "https://my.click.uz"),
}

object PaymentGateway {
    val paymeMerchantId: String
        get() = BuildConfig.PAYME_MERCHANT_ID.trim()

    val clickServiceId: String
        get() = BuildConfig.CLICK_SERVICE_ID.trim()

    val clickMerchantId: String
        get() = BuildConfig.CLICK_MERCHANT_ID.trim()

    val uzsPerUsd: Long
        get() = BuildConfig.PAYMENT_UZS_PER_USD.coerceAtLeast(1L)

    val isPaymeConfigured: Boolean
        get() = paymeMerchantId.isNotEmpty()

    val isClickConfigured: Boolean
        get() = clickServiceId.isNotEmpty() && clickMerchantId.isNotEmpty()

    val isAnyRealGatewayConfigured: Boolean
        get() = isPaymeConfigured || isClickConfigured

    fun amountUzs(tier: SubscriptionTier): Long = tier.priceUsd.toLong() * uzsPerUsd

    fun formatUzs(amountUzs: Long): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply { groupingSeparator = ' ' }
        return "${DecimalFormat("#,###", symbols).format(amountUzs)} so‘m"
    }

    /**
     * Builds the real Payme hosted checkout URL (no raw card PAN or CVV ever touches the app).
     * Requires server-side Payme Merchant API webhook to verify and activate paid subscriptions.
     */
    fun buildPaymeCheckoutUrl(tier: SubscriptionTier, username: String): String? {
        if (!isPaymeConfigured) return null
        val tiyin = amountUzs(tier) * 100L
        val safeUser = username.trim().ifBlank { "guest" }
        val payload = "m=$paymeMerchantId;ac.username=$safeUser;ac.plan=${tier.name};a=$tiyin"
        val encoded = Base64.encodeToString(payload.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        return "https://checkout.paycom.uz/$encoded"
    }

    /**
     * Builds the real Click hosted checkout URL (no raw card PAN or CVV ever touches the app).
     * Requires server-side Click Prepare/Complete webhook to verify and activate paid subscriptions.
     */
    fun buildClickCheckoutUrl(tier: SubscriptionTier, username: String): String? {
        if (!isClickConfigured) return null
        val amount = amountUzs(tier)
        val safeUser = username.trim().ifBlank { "guest" }
        val orderParam = "${safeUser}_${tier.name}_${System.currentTimeMillis() / 1000L}"
        return Uri.parse("https://my.click.uz/services/pay")
            .buildUpon()
            .appendQueryParameter("service_id", clickServiceId)
            .appendQueryParameter("merchant_id", clickMerchantId)
            .appendQueryParameter("amount", amount.toString())
            .appendQueryParameter("transaction_param", orderParam)
            .build()
            .toString()
    }
}
