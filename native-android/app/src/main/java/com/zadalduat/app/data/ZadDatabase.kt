package com.zadalduat.app.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ZadDao {
    @Query("SELECT * FROM khutab ORDER BY createdAt DESC") fun khutab(): Flow<List<Khutbah>>
    @Query("SELECT * FROM khutab WHERE id = :id") fun khutbah(id: String): Flow<Khutbah?>
    @Query("SELECT * FROM azkar ORDER BY sortOrder, title") fun azkar(): Flow<List<Dhikr>>
    @Query("SELECT * FROM categories ORDER BY name") fun categories(): Flow<List<Category>>
    @Query("SELECT value FROM settings WHERE `key` = :key") fun setting(key: String): Flow<String?>

    @Upsert suspend fun upsertKhutab(rows: List<Khutbah>)
    @Upsert suspend fun upsertAzkar(rows: List<Dhikr>)
    @Upsert suspend fun upsertCategories(rows: List<Category>)
    @Upsert suspend fun upsertSetting(row: Setting)
    @Query("DELETE FROM khutab") suspend fun clearKhutab()
    @Query("DELETE FROM azkar") suspend fun clearAzkar()
    @Query("DELETE FROM categories") suspend fun clearCategories()
}

@Database(entities = [Khutbah::class, Dhikr::class, Category::class, Setting::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class ZadDatabase : RoomDatabase() {
    abstract fun dao(): ZadDao

    companion object {
        @Volatile private var instance: ZadDatabase? = null
        fun get(context: Context): ZadDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, ZadDatabase::class.java, "zad.db")
                .fallbackToDestructiveMigration()
                .build().also { instance = it }
        }
    }
}
