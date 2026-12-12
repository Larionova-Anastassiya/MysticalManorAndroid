
package com.anastassiya.mysticalmanor.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        QuestEntity::class,
        QuestHistoryEntity::class, CacheEntry::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ManorDatabase : RoomDatabase() {

    abstract fun cacheDao(): CacheDao
    abstract fun questDao(): QuestDao

    companion object {

        @Volatile
        private var INSTANCE: ManorDatabase? = null

        private val accounts = mutableMapOf<String, ManorDatabase>()
        @Synchronized fun accountDatabase(context: Context, uid: String): ManorDatabase = accounts.getOrPut(uid) { Room.databaseBuilder(context.applicationContext, ManorDatabase::class.java, "journal_${uid}.db").build() }

        fun getDatabase(context: Context): ManorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ManorDatabase::class.java,
                    "mystical_manor_journal.db"
                ).addMigrations(object : androidx.room.migration.Migration(1, 2) {
                    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS network_cache (`key` TEXT NOT NULL PRIMARY KEY, json TEXT NOT NULL, updatedAt INTEGER NOT NULL)")
                    }
                }).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
