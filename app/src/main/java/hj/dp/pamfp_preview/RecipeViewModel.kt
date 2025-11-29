package hj.dp.pamfp_preview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class RecipeViewModel : ViewModel() {
    private val _recipes = sampleRecipes
    val recipes: List<Recipe> get() = _recipes

    var currentScreen by mutableStateOf(RecipeScreen.List)
        private set

    var selectedRecipe by mutableStateOf(_recipes.first())
        private set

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
    val isHighlighted: Boolean = false
)

data class Recipe(
    val title: String,
    val description: String,
    val imageRes: Int,
    val ingredients: List<IngredientItem>,
    val steps: List<String>
)

val sampleRecipes = listOf(
    Recipe(
        title = "Nasi Goreng Spesial",
        description = "Resep nasi goreng sederhana yang pas disajikan untuk anak-anak dan keluarga.",
        imageRes = R.drawable.nasi_goreng,
        ingredients = listOf(
            IngredientItem(1, "500 gram", "Nasi"),
            IngredientItem(2, "40 gram", "Bumbu halus"),
            IngredientItem(3, "2 butir", "Telur", isHighlighted = true),
            IngredientItem(4, "20 gr", "Saus tiram"),
            IngredientItem(5, "30 ml", "Kecap asin"),
            IngredientItem(6, "2 sdm", "Kecap manis"),
            IngredientItem(7, "3 gr", "Lada"),
            IngredientItem(8, "3 gr", "Garam"),
            IngredientItem(9, "30 gr", "Bawang putih"),
            IngredientItem(10, "50 ml", "Minyak")
        ),
        steps = listOf(
            "Panaskan wajan dengan api sedang dan masukkan 30 ml minyak (sisihkan sedikit untuk telur)",
            "Masukkan bumbu halus dan tumis hingga harum",
            "Pecahkan 2 butir telur dan masak hingga matang",
            "Masukkan nasi dan masak sejenak",
            "Matikan api dan masukkan kecap asin, kecap manis, saus tiram, lada serta garam",
            "Campurkan hingga merata dan nyalakan api besar",
            "Masak dengan api besar hingga matang dan sesuai dengan hasil yang diinginkan"
        )
    ),
    Recipe(
        title = "Cheeseburger Juicy",
        description = "Burger keju dengan patty daging sapi tebal dan saus sederhana.",
        imageRes = R.drawable.cheeseburger,
        ingredients = listOf(
            IngredientItem(1, "2 buah", "Roti burger"),
            IngredientItem(2, "150 gr", "Daging sapi giling"),
            IngredientItem(3, "1 lembar", "Keju cheddar", isHighlighted = true),
            IngredientItem(4, "2 lembar", "Daun selada"),
            IngredientItem(5, "2 iris", "Tomat"),
            IngredientItem(6, "1 sdm", "Saus tomat"),
            IngredientItem(7, "1 sdm", "Mayones", isHighlighted = true),
            IngredientItem(8, "Secukupnya", "Garam & lada")
        ),
        steps = listOf(
            "Bentuk daging sapi giling menjadi patty dan bumbui dengan garam serta lada.",
            "Panggang atau pan-fry patty hingga matang sesuai selera.",
            "Letakkan keju di atas patty panas agar sedikit meleleh.",
            "Panggang roti burger sebentar hingga hangat dan renyah.",
            "Susun selada, tomat, patty berkeju, dan saus di antara roti burger."
        )
    ),
    Recipe(
        title = "Sandwich Deli",
        description = "Sandwich ham dan sayuran yang segar untuk makan siang praktis.",
        imageRes = R.drawable.sandwich,
        ingredients = listOf(
            IngredientItem(1, "2 lembar", "Roti tawar"),
            IngredientItem(2, "2 lembar", "Daging asap"),
            IngredientItem(3, "1 lembar", "Keju slice", isHighlighted = true),
            IngredientItem(4, "3 iris", "Tomat"),
            IngredientItem(5, "Beberapa lembar", "Selada"),
            IngredientItem(6, "1 sdm", "Mayones", isHighlighted = true),
            IngredientItem(7, "Sedikit", "Lada hitam")
        ),
        steps = listOf(
            "Olesi roti dengan mayones secara merata.",
            "Tata daun selada, tomat, dan daging asap di atas roti.",
            "Tambahkan keju dan taburkan lada hitam.",
            "Tutup dengan roti kedua lalu potong menjadi dua segitiga."
        )
    )
)
