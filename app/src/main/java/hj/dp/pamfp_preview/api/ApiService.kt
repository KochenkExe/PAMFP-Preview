package hj.dp.pamfp_preview.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("recipes")
    suspend fun getRecipes(
        @Query("select") select: String = SupabaseConfig.SELECT_QUERY
    ): List<RecipeResponse>
}

data class RecipeResponse(
    val id: Int,
    val title: String,
    val description: String?,
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("recipe_ingredients") val ingredients: List<IngredientResponse> = emptyList(),
    @SerializedName("recipe_steps") val steps: List<StepResponse> = emptyList()
)

data class IngredientResponse(
    val id: Int,
    @SerializedName("order_no") val orderNo: Int,
    val quantity: String,
    val name: String,
    @SerializedName("is_allergen") val isAllergen: Boolean
)

data class StepResponse(
    val id: Int,
    @SerializedName("step_no") val stepNo: Int,
    val description: String
)
