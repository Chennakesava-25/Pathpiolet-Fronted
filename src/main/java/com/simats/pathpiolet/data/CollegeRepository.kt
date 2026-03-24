package com.simats.pathpiolet.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.simats.pathpiolet.api.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.awaitResponse

object CollegeRepository {
    private var cachedColleges: List<College>? = null
    private var isUpdating = false

    /**
     * Get colleges instantly from cache, or load from assets if cache is empty.
     */
    suspend fun getColleges(context: Context, forceRefresh: Boolean = false): List<College> = withContext(Dispatchers.IO) {
        if (!forceRefresh && cachedColleges != null) {
            return@withContext cachedColleges!!
        }

        // Try to load from assets first for "instant" feel if it's the first time
        if (cachedColleges == null) {
            loadFromAssets(context)
        }

        // Trigger background update from API if needed
        if (forceRefresh || cachedColleges == null) {
            updateFromApi()
        }

        return@withContext cachedColleges ?: emptyList()
    }

    /**
     * Pre-loads the college list into the cache. Call this during splash screen.
     */
    suspend fun preLoad(context: Context) = withContext(Dispatchers.IO) {
        if (cachedColleges == null) {
            loadFromAssets(context)
            updateFromApi()
        }
    }

    private fun loadFromAssets(context: Context) {
        try {
            val jsonString = context.assets.open("colleges.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<College>>() {}.type
            val colleges: List<College> = Gson().fromJson(jsonString, listType)
            updateCache(colleges)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun updateFromApi() {
        if (isUpdating) return
        isUpdating = true
        try {
            val response = RetrofitClient.instance.getColleges().awaitResponse()
            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                updateCache(response.body()!!)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isUpdating = false
        }
    }

    private fun updateCache(colleges: List<College>) {
        // Sort by NIRF Rank, then by name
        cachedColleges = colleges.sortedWith(compareBy<College> {
            if (it.nirfRank == 0) Int.MAX_VALUE else it.nirfRank
        }.thenBy { it.name ?: "" })
    }
}
