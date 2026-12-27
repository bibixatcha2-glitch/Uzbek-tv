package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SubscriptionTier
import com.example.data.payment.PaymentGateway
import com.example.data.payment.PaymentProvider
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.LiveTeal
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UzTurquoise

@Composable
fun RealPaymentGatewayCard(
    username: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedTier by remember { mutableStateOf(SubscriptionTier.PRO) }
    var showSetupDialog by remember { mutableStateOf(false) }

    val anyConfigured = PaymentGateway.isAnyRealGatewayConfigured
    val uzsAmount = remember(selectedTier) { PaymentGateway.formatUzs(PaymentGateway.amountUzs(selectedTier)) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("real_payment_card"),
        color = ObsidianCard,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            1.dp,
            if (anyConfigured) LiveTeal.copy(alpha = 0.6f) else UzTurquoise.copy(alpha = 0.45f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = null,
                        tint = if (anyConfigured) LiveTeal else UzTurquoise,
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = "Haqiqiy to‘lov (Payme / Click)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                        )
                        Text(
                            text = "Xavfsiz rasmiy kassa • karta ma’lumotlari ilovada saqlanmaydi",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }

                QualityBadge(
                    text = if (anyConfigured) "FAOL" else "SOZLASH",
                    accent = if (anyConfigured) LiveTeal else CinemaGold,
                )
            }

            // Plan selector chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(SubscriptionTier.START, SubscriptionTier.PRO, SubscriptionTier.PREMIUM).forEach { tier ->
                    val selected = selectedTier == tier
                    FilterChip(
                        selected = selected,
                        onClick = { selectedTier = tier },
                        label = {
                            Text(
                                text = "${tier.title} $${tier.priceUsd}",
                                maxLines = 1,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ObsidianCardElevated,
                            labelColor = TextSecondary,
                            selectedContainerColor = UzTurquoise.copy(alpha = 0.22f),
                            selectedLabelColor = UzTurquoise,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ObsidianOutline,
                            selectedBorderColor = UzTurquoise,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Text(
                text = "Tanlangan tarif: ${selectedTier.title} — $${selectedTier.priceUsd}/oy (≈ $uzsAmount)",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        val url = PaymentGateway.buildPaymeCheckoutUrl(selectedTier, username)
                        if (url != null) {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        } else {
                            showSetupDialog = true
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pay_with_payme_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00CCCC),
                        contentColor = Color.Black,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Payme", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        val url = PaymentGateway.buildClickCheckoutUrl(selectedTier, username)
                        if (url != null) {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        } else {
                            showSetupDialog = true
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pay_with_click_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0073FF),
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Click", fontWeight = FontWeight.Bold)
                }
            }

            if (!anyConfigured) {
                Text(
                    text = "To‘lov qabul qilishni ishga tushirish uchun Payme yoki Click merchant ID hamda server webhook kerak. Batafsil ko‘rish uchun tugmalardan birini bosing.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
            }
        }
    }

    if (showSetupDialog) {
        PaymentSetupGuideDialog(
            onDismiss = { showSetupDialog = false },
        )
    }
}

@Composable
private fun PaymentSetupGuideDialog(
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        icon = {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = UzTurquoise,
            )
        },
        title = {
            Text(
                text = "Haqiqiy to‘lovni ulash",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Ilovadan haqiqiy pul ishlash va xavfsiz to‘lov qabul qilish uchun:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                )
                Text(
                    text = "1. Payme Business (merchant.payme.uz) yoki Click (my.click.uz) da YaTT/MChJ sifatida merchant hisob oching.\n\n" +
                        "2. Server (backend webhook) ulang — u to‘lov haqiqatan o‘tganini tekshirib, foydalanuvchi obunasini avtomatik yoqadi. Maxfiy kalitlar HECH QACHON APK ichida saqlanmaydi.\n\n" +
                        "3. Ochiq merchant ID larni (PAYME_MERCHANT_ID, CLICK_SERVICE_ID, CLICK_MERCHANT_ID) GitHub Secrets / build muhitiga kiriting — ilova tugmalari darhol jonli kassani ochadi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PaymentProvider.PAYME.officialPortalUrl)))
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        border = BorderStroke(1.dp, Color(0xFF00CCCC)),
                    ) {
                        Text("Payme", color = Color(0xFF00CCCC))
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PaymentProvider.CLICK.officialPortalUrl)))
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        border = BorderStroke(1.dp, Color(0xFF3B82F6)),
                    ) {
                        Text("Click", color = Color(0xFF3B82F6))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tushunarli", color = UzTurquoise)
            }
        },
    )
}
