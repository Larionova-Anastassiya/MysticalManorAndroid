package com.anastassiya.mysticalmanor.data.local
import androidx.room.*
@Entity(tableName="network_cache")
data class CacheEntry(@PrimaryKey val key: String, val json: String, val updatedAt: Long)
@Dao interface CacheDao {
 @Query("SELECT * FROM network_cache WHERE `key` = :key") suspend fun get(key: String): CacheEntry?
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(entry: CacheEntry)
}
