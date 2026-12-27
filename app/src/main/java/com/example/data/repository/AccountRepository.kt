package com.example.data.repository

import com.example.data.local.AccountDao
import com.example.data.local.SessionEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.model.PromoCodeCatalog
import com.example.data.model.SubscriptionTier
import com.example.data.model.UserAccount
import com.example.data.model.WalletTransaction
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom

@OptIn(ExperimentalCoroutinesApi::class)
class AccountRepository(
    private val accountDao: AccountDao,
) {
    val activeUser: Flow<UserAccount?> = accountDao.observeSession().flatMapLatest { session ->
        val username = session?.username
        if (username.isNullOrBlank()) {
            flowOf(null)
        } else {
            accountDao.observeAccount(username).map { it?.toDomain() }
        }
    }

    val transactions: Flow<List<WalletTransaction>> = accountDao.observeSession().flatMapLatest { session ->
        val username = session?.username
        if (username.isNullOrBlank()) {
            flowOf(emptyList())
        } else {
            accountDao.observeTransactions(username).map { list ->
                list.map {
                    WalletTransaction(
                        id = it.id,
                        title = it.title,
                        subtitle = it.subtitle,
                        amountCents = it.amountCents,
                        isCredit = it.isCredit,
                        timestamp = it.timestamp,
                    )
                }
            }
        }
    }

    suspend fun register(fullName: String, rawUsername: String, password: String): Result<UserAccount> {
        val cleanName = fullName.trim()
        val username = normalizeUsername(rawUsername)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Ismingiz kamida 2 ta harf bo‘lishi kerak"))
        }
        if (username.length < 3) {
            return Result.failure(IllegalArgumentException("Login kamida 3 ta belgidan iborat bo‘lsin"))
        }
        if (password.length < 4) {
            return Result.failure(IllegalArgumentException("Parol kamida 4 ta belgidan iborat bo‘lsin"))
        }
        if (accountDao.getAccount(username) != null) {
            return Result.failure(IllegalArgumentException("Bu login allaqachon band. Boshqa login tanlang yoki Kirish bo‘limiga o‘ting."))
        }

        val salt = generateSalt()
        val hash = hashPassword(password, salt)
        val entity = UserAccountEntity(
            username = username,
            fullName = cleanName,
            passwordSalt = salt,
            passwordHash = hash,
            balanceCents = 0L,
            activePlan = SubscriptionTier.FREE.name,
            planExpiresAt = null,
            isLifetime = false,
            createdAt = System.currentTimeMillis(),
        )
        accountDao.insertAccount(entity)
        accountDao.setSession(SessionEntity(id = 1, username = username))
        return Result.success(entity.toDomain())
    }

    suspend fun login(rawUsername: String, password: String): Result<UserAccount> {
        val username = normalizeUsername(rawUsername)
        if (username.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Login va parolni kiriting"))
        }
        val entity = accountDao.getAccount(username)
            ?: return Result.failure(IllegalArgumentException("Bunday login topilmadi"))
        val computed = hashPassword(password, entity.passwordSalt)
        if (computed != entity.passwordHash) {
            return Result.failure(IllegalArgumentException("Parol noto‘g‘ri"))
        }
        accountDao.setSession(SessionEntity(id = 1, username = username))
        return Result.success(entity.toDomain())
    }

    suspend fun logout() {
        accountDao.setSession(SessionEntity(id = 1, username = null))
    }

    /**
     * Stores only masked last-4 digits, brand, expiry, and holder name.
     * Never persists full card PAN or CVV.
     */
    suspend fun linkCard(
        username: String,
        rawCardNumber: String,
        expiry: String,
        holderName: String,
    ): Result<String> {
        val digits = rawCardNumber.filter { it.isDigit() }
        if (digits.length < 16) {
            return Result.failure(IllegalArgumentException("Karta raqami 16 ta raqamdan iborat bo‘lishi kerak"))
        }
        val cleanExpiry = expiry.trim()
        if (!Regex("""^(0[1-9]|1[0-2])/\d{2}$""").matches(cleanExpiry)) {
            return Result.failure(IllegalArgumentException("Amal qilish muddatini MM/YY formatda kiriting"))
        }
        val entity = accountDao.getAccount(username)
            ?: return Result.failure(IllegalArgumentException("Hisob topilmadi"))
        val brand = detectCardBrand(digits)
        val last4 = digits.takeLast(4)
        val holder = holderName.trim().ifBlank { entity.fullName }.uppercase()

        accountDao.updateAccount(
            entity.copy(
                linkedCardLast4 = last4,
                linkedCardBrand = brand,
                linkedCardExpiry = cleanExpiry,
                linkedCardHolder = holder,
            )
        )
        return Result.success("$brand •••• $last4 muvaffaqiyatli ulandi")
    }

    suspend fun unlinkCard(username: String): Result<Unit> {
        val entity = accountDao.getAccount(username)
            ?: return Result.failure(IllegalArgumentException("Hisob topilmadi"))
        accountDao.updateAccount(
            entity.copy(
                linkedCardLast4 = null,
                linkedCardBrand = null,
                linkedCardExpiry = null,
                linkedCardHolder = null,
            )
        )
        return Result.success(Unit)
    }

    suspend fun topUpBalance(username: String, amountUsd: Long): Result<String> {
        if (amountUsd <= 0L) {
            return Result.failure(IllegalArgumentException("Summa $1 dan kam bo‘lmasligi kerak"))
        }
        val entity = accountDao.getAccount(username)
            ?: return Result.failure(IllegalArgumentException("Hisob topilmadi"))
        if (entity.linkedCardLast4.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("Avval virtual karta ulang"))
        }
        val addedCents = amountUsd * 100L
        accountDao.updateAccount(
            entity.copy(balanceCents = entity.balanceCents + addedCents)
        )
        accountDao.insertTransaction(
            WalletTransactionEntity(
                username = username,
                title = "Balans to‘ldirildi",
                subtitle = "${entity.linkedCardBrand ?: "Karta"} •••• ${entity.linkedCardLast4} (virtual)",
                amountCents = addedCents,
                isCredit = true,
            )
        )
        return Result.success("Virtual balans +$$amountUsd to‘ldirildi")
    }

    suspend fun purchaseSubscription(username: String, tier: SubscriptionTier): Result<String> {
        if (tier == SubscriptionTier.FREE) {
            return Result.failure(IllegalArgumentException("Pullik tarifni tanlang"))
        }
        val entity = accountDao.getAccount(username)
            ?: return Result.failure(IllegalArgumentException("Hisob topilmadi"))
        val current = entity.toDomain()
        if (current.isLifetime && current.tier == SubscriptionTier.PREMIUM) {
            return Result.failure(IllegalArgumentException("Sizda allaqachon cheksiz Premium obuna faol!"))
        }
        if (entity.balanceCents < tier.priceCents) {
            return Result.failure(
                IllegalArgumentException("Balans yetarli emas. Kerak: $${tier.priceUsd}, mavjud: ${current.balanceFormatted}")
            )
        }
        val now = System.currentTimeMillis()
        val thirtyDaysMs = 30L * 24L * 60L * 60L * 1000L
        val baseTime = if (current.isPlanActive && current.effectiveTier == tier && (entity.planExpiresAt ?: 0L) > now) {
            entity.planExpiresAt ?: now
        } else {
            now
        }
        val newExpiry = baseTime + thirtyDaysMs

        accountDao.updateAccount(
            entity.copy(
                balanceCents = entity.balanceCents - tier.priceCents,
                activePlan = tier.name,
                planExpiresAt = newExpiry,
                isLifetime = false,
            )
        )
        accountDao.insertTransaction(
            WalletTransactionEntity(
                username = username,
                title = "${tier.title} obuna sotib olindi",
                subtitle = "30 kun amal qiladi • ${tier.maxQualityLabel}",
                amountCents = tier.priceCents,
                isCredit = false,
            )
        )
        return Result.success("${tier.title} obunasi 30 kunga faollashtirildi!")
    }

    suspend fun redeemPromoCode(username: String, rawCode: String): Result<String> {
        val code = rawCode.trim()
        if (code.isBlank()) {
            return Result.failure(IllegalArgumentException("Promokodni kiriting"))
        }
        val reward = PromoCodeCatalog.resolve(code)
            ?: return Result.failure(IllegalArgumentException("Promokod noto‘g‘ri yoki muddati tugagan"))

        val entity = accountDao.getAccount(username)
            ?: return Result.failure(IllegalArgumentException("Hisob topilmadi"))
        val current = entity.toDomain()
        val usedKey = reward.code.lowercase()

        if (current.usedPromos.contains(usedKey)) {
            return Result.failure(IllegalArgumentException("Bu promokoddan allaqachon foydalangansiz"))
        }
        if (current.isLifetime && current.effectiveTier == SubscriptionTier.PREMIUM && !reward.isLifetime) {
            return Result.failure(IllegalArgumentException("Sizda allaqachon cheksiz Premium obuna faol!"))
        }

        val updatedPromos = (current.usedPromos + usedKey).joinToString(",")
        val now = System.currentTimeMillis()
        val newExpiry = if (reward.isLifetime) {
            null
        } else {
            val baseTime = if (current.isPlanActive && (entity.planExpiresAt ?: 0L) > now && current.effectiveTier == reward.tier) {
                entity.planExpiresAt ?: now
            } else {
                now
            }
            baseTime + reward.durationDays.toLong() * 24L * 60L * 60L * 1000L
        }

        accountDao.updateAccount(
            entity.copy(
                activePlan = reward.tier.name,
                planExpiresAt = newExpiry,
                isLifetime = reward.isLifetime,
                usedPromosCsv = updatedPromos,
            )
        )
        accountDao.insertTransaction(
            WalletTransactionEntity(
                username = username,
                title = "Promokod: ${reward.code}",
                subtitle = reward.description,
                amountCents = 0L,
                isCredit = true,
            )
        )
        return Result.success("Tabriklaymiz! ${reward.description}")
    }

    private fun normalizeUsername(raw: String): String =
        raw.trim().lowercase().replace(Regex("""[^a-z0-9_.-]"""), "")

    private fun detectCardBrand(digits: String): String = when {
        digits.startsWith("8600") || digits.startsWith("5614") -> "Uzcard"
        digits.startsWith("9860") -> "Humo"
        digits.startsWith("4") -> "Visa"
        digits.startsWith("5") || digits.startsWith("2") -> "Mastercard"
        else -> "Bank karta"
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun UserAccountEntity.toDomain(): UserAccount = UserAccount(
        username = username,
        fullName = fullName,
        balanceCents = balanceCents,
        tier = SubscriptionTier.fromKey(activePlan),
        planExpiresAt = planExpiresAt,
        isLifetime = isLifetime,
        usedPromos = usedPromosCsv
            .split(',')
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .toSet(),
        linkedCardLast4 = linkedCardLast4,
        linkedCardBrand = linkedCardBrand,
        linkedCardExpiry = linkedCardExpiry,
        linkedCardHolder = linkedCardHolder,
        createdAt = createdAt,
    )
}
