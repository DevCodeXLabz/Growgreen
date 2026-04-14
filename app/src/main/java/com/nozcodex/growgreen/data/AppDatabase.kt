package com.nozcodex.growgreen.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import net.sqlcipher.database.SupportFactory

@Database(entities = [PlantEntity::class, LogEntity::class, EnvironmentEntity::class, SeedEntity::class, InventoryEntity::class, ShadowNoteEntity::class, StrainEntity::class], version = 9, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun plantDao(): PlantDao
    abstract fun logDao(): LogDao
    abstract fun environmentDao(): EnvironmentDao
    abstract fun seedDao(): SeedDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun shadowNoteDao(): ShadowNoteDao
    abstract fun strainDao(): StrainDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, passphrase: ByteArray): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val factory = SupportFactory(passphrase)
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "growgreen_secure_db"
                )
                    .openHelperFactory(factory)
                    .fallbackToDestructiveMigration(true)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            val dao = INSTANCE?.strainDao()
                            GlobalScope.launch(Dispatchers.IO) {
                                dao?.insertAll(StrainInitializer.defaultStrains)
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
