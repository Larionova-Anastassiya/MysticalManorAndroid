package com.anastassiya.mysticalmanor.data.repository
import com.anastassiya.mysticalmanor.data.remote.*
import com.anastassiya.mysticalmanor.data.local.*
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
class BestiaryRepository(private val database: ManorDatabase, private val api: BestiaryApi = RetrofitClient.api) {
 private val gson = Gson()
 private suspend fun <T: Any> fetch(key: String, type: Class<T>, force: Boolean, request: suspend () -> T): T {
   val cached = database.cacheDao().get(key)
   if (!force && cached != null && System.currentTimeMillis()-cached.updatedAt < 3600000) return gson.fromJson(cached.json,type)
   return try {
     val value = request()
     database.cacheDao().put(CacheEntry(key,gson.toJson(value),System.currentTimeMillis()))
     value
   } catch(e: CancellationException) { throw e } catch(e: Exception) {
     if(cached != null && !force) gson.fromJson(cached.json,type) else throw e
   }
 }
 suspend fun getMonsters(force: Boolean = false) = fetch("list",MonsterListResponse::class.java,force){api.getMonsters()}.results.sortedBy { it.name }
 suspend fun getMonsterDetails(index: String, force: Boolean = false) = fetch("monster:$index",MonsterDetailDto::class.java,force){api.getMonsterDetails(index)}
 suspend fun cachedMonsters(): List<MonsterSummaryDto>? = database.cacheDao().get("list")?.let { gson.fromJson(it.json,MonsterListResponse::class.java).results.sortedBy { m -> m.name } }
 suspend fun cachedDetails(index: String): MonsterDetailDto? = database.cacheDao().get("monster:$index")?.let { gson.fromJson(it.json,MonsterDetailDto::class.java) }
}
