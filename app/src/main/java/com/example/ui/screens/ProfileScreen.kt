package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.SubscriptionTier
import com.example.data.model.UserAccount
import com.example.data.model.WalletTransaction
import com.example.ui.components.RealPaymentGatewayCard
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.LiveTeal
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UzTurquoise
import com.example.ui.viewmodel.ProfileUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    user: UserAccount?,
    transactions: List<WalletTransaction>,
    uiState: ProfileUiState,
    onSetAuthMode: (Boolean) -> Unit,
    onRegister: (fullName: String, username: String, password: String) -> Unit,
    onLogin: (username: String, password: String) -> Unit,
    onLogout: () -> Unit,
    onOpenLinkCard: () -> Unit,
    onUnlinkCard: () -> Unit,
    onOpenTopUp: () -> Unit,
    onPurchasePlan: (SubscriptionTier) -> Unit,
    onRedeemPromo: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(top = statusBarTop)
            .testTag("profile_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "profile_header") {
            Column {
                Text(
                    text = "Profil",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                )
                Text(
                    text = if (user == null) {
                        "Shaxsiy hisob, balans va obunalar"
                    } else {
                        "Obuna, virtual karta va promokodlar"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        }

        if (user == null) {
            item(key = "auth_card") {
                AuthFormCard(
                    isRegisterMode = uiState.isRegisterMode,
                    isBusy = uiState.isBusy,
                    authError = uiState.authError,
                    onSetMode = onSetAuthMode,
                    onRegister = onRegister,
                    onLogin = onLogin,
                )
            }

            item(key = "plans_preview_header") {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Obuna tariflari",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                )
            }

            items(
                items = listOf(SubscriptionTier.START, SubscriptionTier.PRO, SubscriptionTier.PREMIUM),
                key = { "preview_${it.name}" },
            ) { tier ->
                SubscriptionPlanCard(
                    tier = tier,
                    isCurrentActive = false,
                    isCurrentLifetime = false,
                    buttonLabel = "Kirish orqali olish",
                    onSelect = { onSetAuthMode(true) },
                )
            }
        } else {
            // Active User Identity Card
            item(key = "user_card") {
                UserIdentityCard(user = user, onLogout = onLogout)
            }

            // Real Payment Gateway (Payme / Click Hosted Checkout)
            item(key = "real_payment_card") {
                RealPaymentGatewayCard(username = user.username)
            }

            // Local Test Wallet & Linked Card
            item(key = "wallet_card") {
                WalletAndCardSection(
                    user = user,
                    onOpenLinkCard = onOpenLinkCard,
                    onUnlinkCard = onUnlinkCard,
                    onOpenTopUp = onOpenTopUp,
                )
            }

            // Promo Code Card
            item(key = "promo_card") {
                PromoCodeCard(
                    message = uiState.promoMessage,
                    isError = uiState.isPromoError,
                    onRedeem = onRedeemPromo,
                )
            }

            // Subscription Plans Header
            item(key = "plans_header") {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Obuna tariflari",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                )
                Text(
                    text = "Balans orqali 1 oylik tarifni darhol faollashtiring",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }

            items(
                items = listOf(SubscriptionTier.START, SubscriptionTier.PRO, SubscriptionTier.PREMIUM),
                key = { "plan_${it.name}" },
            ) { tier ->
                val isCurrent = user.effectiveTier == tier && user.isPlanActive
                val isLifetimeHere = isCurrent && user.isLifetime
                val buttonLabel = when {
                    isLifetimeHere -> "Cheksiz faol ∞"
                    isCurrent -> "Yana 1 oy uzaytirish"
                    user.isLifetime && user.effectiveTier == SubscriptionTier.PREMIUM -> "Premium ∞ faol"
                    else -> "$${tier.priceUsd} ga sotib olish"
                }
                SubscriptionPlanCard(
                    tier = tier,
                    isCurrentActive = isCurrent,
                    isCurrentLifetime = isLifetimeHere,
                    buttonLabel = buttonLabel,
                    enabled = !(user.isLifetime && user.effectiveTier == SubscriptionTier.PREMIUM),
                    onSelect = { onPurchasePlan(tier) },
                )
            }

            // Recent Transactions
            if (transactions.isNotEmpty()) {
                item(key = "tx_header") {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = CinemaGold, modifier = Modifier.size(20.dp))
                        Text(
                            text = "To‘lovlar va amallar tarixi",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                        )
                    }
                }

                items(transactions, key = { "tx_${it.id}" }) { tx ->
                    TransactionRow(tx = tx)
                }
            }

            item(key = "virtual_note") {
                Surface(
                    color = ObsidianCard.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.5.dp, ObsidianOutline),
                ) {
                    Text(
                        text = "Eslatma: Haqiqiy to‘lovlar faqat Payme / Click rasmiy kassasi va server tekshiruvi orqali amalga oshiriladi (karta raqami yoki CVV ilovada saqlanmaydi). Yuqoridagi «Sinov hamyoni» esa hozircha faqat ichki test uchun xizmat qiladi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthFormCard(
    isRegisterMode: Boolean,
    isBusy: Boolean,
    authError: String?,
    onSetMode: (Boolean) -> Unit,
    onRegister: (String, String, String) -> Unit,
    onLogin: (String, String) -> Unit,
) {
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Surface(
        color = ObsidianCard,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Mode Switch Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianBg)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AuthModePill(
                    label = "Kirish",
                    selected = !isRegisterMode,
                    onClick = { onSetMode(false) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auth_tab_login"),
                )
                AuthModePill(
                    label = "Ro‘yxatdan o‘tish",
                    selected = isRegisterMode,
                    onClick = { onSetMode(true) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auth_tab_register"),
                )
            }

            Text(
                text = if (isRegisterMode) {
                    "Shaxsiy login va parol yarating. Chiqib ketsangiz ham o‘sha login bilan barcha ma’lumotlaringizga qaytasiz."
                } else {
                    "Avval yaratilgan login va parolingizni kiriting."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            if (isRegisterMode) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Ism va familiya") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_fullname_input"),
                    colors = authFieldColors(),
                )
            }

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Login") },
                placeholder = { Text("masalan: alisher99", color = TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_username_input"),
                colors = authFieldColors(),
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Parol") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Parolni ko‘rsatish",
                            tint = TextSecondary,
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_password_input"),
                colors = authFieldColors(),
            )

            if (!authError.isNullOrBlank()) {
                Text(
                    text = authError,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinemaCrimson,
                )
            }

            Button(
                onClick = {
                    if (isRegisterMode) onRegister(fullName, username, password)
                    else onLogin(username, password)
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("auth_submit_button"),
            ) {
                Text(
                    text = if (isRegisterMode) "Ro‘yxatdan o‘tish" else "Kirish",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun AuthModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) CinemaCrimson else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else TextSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun UserIdentityCard(
    user: UserAccount,
    onLogout: () -> Unit,
) {
    val tier = user.effectiveTier
    val accent = when (tier) {
        SubscriptionTier.PREMIUM -> CinemaGold
        SubscriptionTier.PRO -> UzTurquoise
        SubscriptionTier.START -> LiveTeal
        SubscriptionTier.FREE -> TextMuted
    }
    val statusText = when {
        tier == SubscriptionTier.FREE -> "Bepul tarif"
        user.isLifetime -> "Cheksiz (Umrbod) faol ∞"
        user.planExpiresAt != null -> {
            val daysLeft = (((user.planExpiresAt - System.currentTimeMillis()) / (24L * 60L * 60L * 1000L)) + 1L).coerceAtLeast(1L)
            "$daysLeft kun qoldi"
        }
        else -> "Faol"
    }

    Surface(
        color = ObsidianCard,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.18f), ObsidianCard)))
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = user.fullName
                            .split(" ")
                            .filter { it.isNotBlank() }
                            .take(2)
                            .joinToString("") { it.first().uppercase() }
                            .ifBlank { "U" },
                        style = MaterialTheme.typography.headlineMedium,
                        color = accent,
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "@${user.username}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            color = accent.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = if (user.isLifetime && tier == SubscriptionTier.PREMIUM) "PREMIUM ∞" else tier.title.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                        )
                    }
                }

                IconButton(
                    onClick = onLogout,
                    modifier = Modifier.testTag("profile_logout_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Chiqish",
                        tint = CinemaCrimson,
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletAndCardSection(
    user: UserAccount,
    onOpenLinkCard: () -> Unit,
    onUnlinkCard: () -> Unit,
    onOpenTopUp: () -> Unit,
) {
    Surface(
        color = ObsidianCard,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = Modifier.fillMaxWidth(),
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
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = CinemaGold, modifier = Modifier.size(18.dp))
                        Text("Sinov hamyoni (test)", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = user.balanceFormatted,
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary,
                        modifier = Modifier.testTag("profile_balance_text"),
                    )
                }

                Button(
                    onClick = { if (user.linkedCardLast4.isNullOrBlank()) onOpenLinkCard() else onOpenTopUp() },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaGold, contentColor = Color.Black),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("profile_topup_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (user.linkedCardLast4.isNullOrBlank()) "Karta ulash" else "To‘ldirish")
                }
            }

            // Linked Card Box
            Surface(
                color = ObsidianCardElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    0.8.dp,
                    if (user.linkedCardLast4 != null) UzTurquoise.copy(alpha = 0.45f) else ObsidianOutline,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CreditCard,
                        contentDescription = null,
                        tint = if (user.linkedCardLast4 != null) UzTurquoise else TextMuted,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (user.linkedCardLast4 != null) {
                                "${user.linkedCardBrand ?: "Karta"} •••• ${user.linkedCardLast4}"
                            } else {
                                "Karta ulanmagan"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = if (user.linkedCardLast4 != null) {
                                "Muddati: ${user.linkedCardExpiry ?: "--/--"} • Virtual to‘lov"
                            } else {
                                "Uzcard, Humo, Visa yoki Mastercard ulang"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                        )
                    }
                    if (user.linkedCardLast4 != null) {
                        OutlinedButton(
                            onClick = onUnlinkCard,
                            border = BorderStroke(0.8.dp, ObsidianOutline),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("Uzish", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onOpenLinkCard,
                            border = BorderStroke(0.8.dp, UzTurquoise.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("profile_link_card_button"),
                        ) {
                            Text("Ulash", color = UzTurquoise, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PromoCodeCard(
    message: String?,
    isError: Boolean,
    onRedeem: (String) -> Unit,
) {
    var code by remember { mutableStateOf("") }

    Surface(
        color = ObsidianCard,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, CinemaCrimson.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(CinemaCrimson.copy(alpha = 0.14f), ObsidianCard)))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = CinemaCrimson, modifier = Modifier.size(20.dp))
                Text(
                    text = "Promokod faollashtirish",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
            }
            Text(
                text = "Obuna olish uchun maxsus promokodingizni kiriting.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    placeholder = { Text("Promokodni kiriting", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("promo_code_input"),
                    colors = authFieldColors(),
                )
                Button(
                    onClick = {
                        onRedeem(code)
                        code = ""
                    },
                    enabled = code.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("promo_redeem_button"),
                ) {
                    Text("Qo‘llash")
                }
            }
            if (!message.isNullOrBlank()) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isError) CinemaCrimson else LiveTeal,
                )
            }
        }
    }
}

@Composable
private fun SubscriptionPlanCard(
    tier: SubscriptionTier,
    isCurrentActive: Boolean,
    isCurrentLifetime: Boolean,
    buttonLabel: String,
    enabled: Boolean = true,
    onSelect: () -> Unit,
) {
    val accent = when (tier) {
        SubscriptionTier.START -> LiveTeal
        SubscriptionTier.PRO -> UzTurquoise
        SubscriptionTier.PREMIUM -> CinemaGold
        SubscriptionTier.FREE -> TextMuted
    }

    Surface(
        color = ObsidianCard,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (isCurrentActive || tier == SubscriptionTier.PREMIUM) 1.4.dp else 1.dp,
            color = if (isCurrentActive) accent else accent.copy(alpha = 0.42f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("plan_card_${tier.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.14f), ObsidianCard)))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = tier.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = "${tier.maxQualityLabel} • ${tier.deviceLimit} ta qurilma",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$${tier.priceUsd}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "oyiga",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                tier.perks.forEach { perk ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = perk,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary.copy(alpha = 0.9f),
                        )
                    }
                }
            }

            Button(
                onClick = onSelect,
                enabled = enabled && !isCurrentLifetime,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCurrentActive) accent.copy(alpha = 0.25f) else accent,
                    contentColor = if (isCurrentActive) accent else Color.Black,
                    disabledContainerColor = accent.copy(alpha = 0.18f),
                    disabledContentColor = accent,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("buy_plan_${tier.name.lowercase()}"),
            ) {
                Text(buttonLabel, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun TransactionRow(tx: WalletTransaction) {
    val formatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }
    Surface(
        color = ObsidianCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.5.dp, ObsidianOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(tx.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(
                    text = "${tx.subtitle} • ${formatter.format(Date(tx.timestamp))}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = tx.formattedAmount,
                style = MaterialTheme.typography.titleSmall,
                color = if (tx.isCredit) LiveTeal else CinemaCrimson,
            )
        }
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CinemaCrimson,
    unfocusedBorderColor = ObsidianOutline,
    focusedContainerColor = ObsidianBg,
    unfocusedContainerColor = ObsidianBg,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
)
