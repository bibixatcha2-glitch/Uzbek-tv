package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val username: String,
    val fullName: String,
    val passwordSalt: String,
    val passwordHash: String,
    val balanceCents: Long = 0L,
    val activePlan: String = "FREE",
    val planExpiresAt: Long? = null, // null when FREE or lifetime PREMIUM
    val isLifetime: Boolean = false,
    val usedPromosCsv: String = "",
    val linkedCardLast4: String? = null,
    val linkedCardBrand: String? = null,
    val linkedCardExpiry: String? = null,
    val linkedCardHolder: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "active_session")
data class SessionEntity(
    @PrimaryKey val id: Int = 1,
    val username: String?,
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val username: String,
    val title: String,
    val subtitle: String,
    val amountCents: Long,
    val isCredit: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
)

@Dao
interface AccountDao {
    @Query("SELECT * FROM active_session WHERE id = 1 LIMIT 1")
    fun observeSession(): Flow<SessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSession(session: SessionEntity)

    @Query("SELECT * FROM user_accounts WHERE username = :username LIMIT 1")
    fun observeAccount(username: String): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE username = :username LIMIT 1")
    suspend fun getAccount(username: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: UserAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateAccount(account: UserAccountEntity)

    @Query("SELECT * FROM wallet_transactions WHERE username = :username ORDER BY timestamp DESC LIMIT 30")
    fun observeTransactions(username: String): Flow<List<WalletTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: WalletTransactionEntity)
}
