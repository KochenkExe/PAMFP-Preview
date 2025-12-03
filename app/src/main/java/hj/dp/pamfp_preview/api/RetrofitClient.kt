package hj.dp.pamfp_preview.api

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SupabaseConfig {
    const val BASE_URL = "https://hglfbypvduopgddmwpgr.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_sUxBIDXuVjuRHJlCxOW30w_H9Th5q0y"
    const val SELECT_QUERY = "id,title,description,image_url,recipe_ingredients(id,order_no,quantity,name,is_allergen),recipe_steps(id,step_no,description)"
}

object RetrofitClient {
    val gson: Gson = GsonBuilder().create()

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val request = chain.request()
                    .newBuilder()
                    .addHeader("apikey", SupabaseConfig.API_KEY)
                    .addHeader("Authorization", "Bearer ${SupabaseConfig.API_KEY}")
                    .addHeader("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(SupabaseConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }

    fun defaultHeaders(): MutableMap<String, String> = mutableMapOf(
        "apikey" to SupabaseConfig.API_KEY,
        "Authorization" to "Bearer ${SupabaseConfig.API_KEY}",
        "Accept" to "application/json"
    )

    suspend fun fetchRecipesWithHttpUrlConnection(): List<RecipeResponse> = withContext(Dispatchers.IO) {
        val encodedSelect = URLEncoder.encode(SupabaseConfig.SELECT_QUERY, "UTF-8")
        val url = URL("${SupabaseConfig.BASE_URL}recipes?select=$encodedSelect")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("apikey", SupabaseConfig.API_KEY)
            setRequestProperty("Authorization", "Bearer ${SupabaseConfig.API_KEY}")
            setRequestProperty("Accept", "application/json")
        }
        try {
            val responseText = connection.inputStream.bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<RecipeResponse>>() {}.type
            gson.fromJson<List<RecipeResponse>>(responseText, listType) ?: emptyList()
        } finally {
            connection.disconnect()
        }
    }
}
