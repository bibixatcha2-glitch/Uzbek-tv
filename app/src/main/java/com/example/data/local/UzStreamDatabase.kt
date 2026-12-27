package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val streamUrl: String,
    val fallbackUrl: String?,
    val logoUrl: String?,
    val localArtworkKey: String?,
    val category: String,
    val mediaType: String,
    val description: String,
    val year: String,
    val durationLabel: String,
    val rating: String,
    val qualityBadge: String,
    val countryCode: String,
    val playlistName: String,
    val isLive: Boolean,
    val addedAt: Long,
)

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val streamUrl: String,
    val fallbackUrl: String?,
    val logoUrl: String?,
    val localArtworkKey: String?,
    val category: String,
    val mediaType: String,
    val description: String,
    val year: String,
    val durationLabel: String,
    val rating: String,
    val qualityBadge: String,
    val countryCode: String,
    val playlistName: String,
    val isLive: Boolean,
    val positionMs: Long,
    val durationMs: Long,
    val lastWatchedAt: Long,
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val url: String,
    val channelCount: Int,
    val isEnabled: Boolean,
    val isBuiltIn: Boolean,
    val categoryHint: String,
    val lastUpdatedAt: Long,
)

@Dao
interface UzStreamDao {
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(entity: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavoriteById(id: String)

    @Query("SELECT * FROM watch_history ORDER BY lastWatchedAt DESC LIMIT 20")
    fun observeWatchHistory(): Flow<List<WatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchHistory(entity: WatchHistoryEntity)

    @Query("SELECT * FROM watch_history WHERE id = :id LIMIT 1")
    suspend fun getWatchHistoryById(id: String): WatchHistoryEntity?

    @Query("DELETE FROM watch_history")
    suspend fun clearWatchHistory()

    @Query("SELECT * FROM playlists ORDER BY isBuiltIn DESC, name ASC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylist(entity: PlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlaylistsIfAbsent(entities: List<PlaylistEntity>)

    @Query("UPDATE playlists SET isEnabled = :enabled WHERE id = :id")
    suspend fun setPlaylistEnabled(id: String, enabled: Boolean)

    @Query("UPDATE playlists SET channelCount = :count, lastUpdatedAt = :timestamp WHERE id = :id")
    suspend fun updatePlaylistMeta(id: String, count: Int, timestamp: Long)

    @Query("DELETE FROM playlists WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomPlaylist(id: String)
}

@Database(
    entities = [
        FavoriteEntity::class,
        WatchHistoryEntity::class,
        PlaylistEntity::class,
        UserAccountEntity::class,
        SessionEntity::class,
        WalletTransactionEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class UzStreamDatabase : RoomDatabase() {
    abstract fun dao(): UzStreamDao
    abstract fun accountDao(): AccountDao

    companion object {
        @Volatile
        private var instance: UzStreamDatabase? = null

        fun getInstance(context: Context): UzStreamDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    UzStreamDatabase::class.java,
                    "uzstream_local.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
