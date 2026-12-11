package com.zadalduat.app.data

import androidx.room.withTransaction
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class Repository(private val db: ZadDatabase) {
    val dao = db.dao()
    private val lock = Mutex()

    /**
     * Mirrors the backend into Room. Everything is downloaded first and written in one
     * transaction, so a failed sync never leaves half-updated or duplicated data.
     */
    suspend fun sync(): Result<Unit> = lock.withLock {
        runCatching {
            coroutineScope {
                val kh = async { RemoteApi.khutab() }
                val az = async { RemoteApi.azkar() }
                val cat = async { RemoteApi.categories() }
                val hadith = async { RemoteApi.hadithOfDay() }
                val k = kh.await().distinctBy { it.id }
                val a = az.await().distinctBy { it.id }
                val c = cat.await().distinctBy { it.id }
                val h = hadith.await()
                // Replace atomically: observers see either the old or the new full snapshot.
                db.withTransaction {
                    dao.clearKhutab(); dao.upsertKhutab(k)
                    dao.clearAzkar(); dao.upsertAzkar(a)
                    dao.clearCategories(); dao.upsertCategories(c)
                    h?.takeIf { it.isNotBlank() }?.let { dao.upsertSetting(Setting(HADITH_KEY, it)) }
                    dao.upsertSetting(Setting(LAST_SYNC_KEY, System.currentTimeMillis().toString()))
                }
            }
        }
    }

    companion object {
        const val HADITH_KEY = "hadith_of_day"
        const val LAST_SYNC_KEY = "last_sync"
    }
}
