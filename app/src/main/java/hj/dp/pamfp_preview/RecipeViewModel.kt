package hj.dp.pamfp_preview

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.reflect.TypeToken
import hj.dp.pamfp_preview.api.IngredientResponse
import hj.dp.pamfp_preview.api.RecipeResponse
import hj.dp.pamfp_preview.api.RetrofitClient
import hj.dp.pamfp_preview.api.StepResponse
import hj.dp.pamfp_preview.api.SupabaseConfig
import kotlinx.coroutines.launch
import java.net.URLEncoder

class RecipeViewModel : ViewModel() {
    var recipes by mutableStateOf<List<Recipe>>(emptyList())
        private set

    var currentScreen by mutableStateOf(RecipeScreen.List)
        private set

    var selectedRecipe by mutableStateOf<Recipe?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var volleyAttempted = false

    init {
        loadRecipes()
    }

    fun loadRecipes() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val remoteRecipes = runCatching { RetrofitClient.apiService.getRecipes() }
                    .getOrElse { RetrofitClient.fetchRecipesWithHttpUrlConnection() }
                updateRecipes(remoteRecipes)
            } catch (e: Exception) {
                errorMessage = "Gagal memuat resep: ${e.localizedMessage ?: "Tidak diketahui"}"
            } finally {
                isLoading = false
            }
        }
    }

    fun loadRecipesWithVolley(context: Context) {
        if (volleyAttempted) return
        volleyAttempted = true
        isLoading = true
        errorMessage = null

        val queue = Volley.newRequestQueue(context.applicationContext)
        val encodedSelect = URLEncoder.encode(SupabaseConfig.SELECT_QUERY, "UTF-8")
        val url = "${SupabaseConfig.BASE_URL}recipes?select=$encodedSelect"

        val stringRequest = object : StringRequest(Request.Method.GET, url, { response ->
            val listType = object : TypeToken<List<RecipeResponse>>() {}.type
            val parsed = RetrofitClient.gson.fromJson<List<RecipeResponse>>(response, listType) ?: emptyList()
            updateRecipes(parsed)
            isLoading = false
        }, { error ->
            errorMessage = error.message ?: "Gagal memuat resep melalui Volley"
            isLoading = false
        }) {
            override fun getHeaders(): MutableMap<String, String> = RetrofitClient.defaultHeaders()
        }

        queue.add(stringRequest)
    }

    private fun updateRecipes(remoteRecipes: List<RecipeResponse>) {
        recipes = remoteRecipes.map { it.toDomain() }
        if (selectedRecipe == null && recipes.isNotEmpty()) {
            selectedRecipe = recipes.first()
        }
    }

    fun selectRecipe(recipe: Recipe) {
        selectedRecipe = recipe
        currentScreen = RecipeScreen.Detail
    }

    fun backToList() {
        currentScreen = RecipeScreen.List
    }
}

enum class RecipeScreen { List, Detail }

data class IngredientItem(
    val number: Int,
    val quantity: String,
    val name: String,
    val isAllergen: Boolean = false
)

data class StepItem(
    val number: Int,
    val description: String
)

data class Recipe(
    val id: Int,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val ingredients: List<IngredientItem>,
    val steps: List<StepItem>
)

private fun RecipeResponse.toDomain(): Recipe = Recipe(
    id = id,
    title = title,
    description = description.orEmpty(),
    imageUrl = imageUrl,
    ingredients = ingredients
        .sortedBy { it.orderNo }
        .map { it.toDomain() },
    steps = steps
        .sortedBy { it.stepNo }
        .map { it.toDomain() }
)

private fun IngredientResponse.toDomain() = IngredientItem(
    number = orderNo,
    quantity = quantity,
    name = name,
    isAllergen = isAllergen
)

private fun StepResponse.toDomain() = StepItem(
    number = stepNo,
    description = description
)
