package hj.dp.pamfp_preview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hj.dp.pamfp_preview.ui.theme.DangerRed
import hj.dp.pamfp_preview.ui.theme.DividerGray
import hj.dp.pamfp_preview.ui.theme.LightGrayBackground
import hj.dp.pamfp_preview.ui.theme.PAMFPPreviewTheme
import hj.dp.pamfp_preview.ui.theme.SkyBlue
import hj.dp.pamfp_preview.ui.theme.TextBlack
import hj.dp.pamfp_preview.ui.theme.TextGray
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PAMFPPreviewTheme {
                val recipes = remember { sampleRecipes }
                var currentScreen by rememberSaveable { mutableStateOf(RecipeScreen.List) }
                var selectedRecipe by remember { mutableStateOf(recipes.first()) }

                Surface(color = MaterialTheme.colorScheme.background) {
                    when (currentScreen) {
                        RecipeScreen.List -> RecipeListScreen(
                            onBack = { finish() },
                            recipes = recipes,
                            onRecipeClick = {
                                selectedRecipe = it
                                currentScreen = RecipeScreen.Detail
                            }
                        )

                        RecipeScreen.Detail -> RecipeDetailScreen(
                            recipe = selectedRecipe,
                            onBack = { currentScreen = RecipeScreen.List }
                        )
                    }
                }
            }
        }
    }
}

private enum class RecipeScreen { List, Detail }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreen(
    onBack: () -> Unit,
    recipes: List<Recipe>,
    onRecipeClick: (Recipe) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SkyBlue
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = "",
                onValueChange = {},
                placeholder = { Text(text = "Cari resep masakan", color = TextGray) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cari",
                        tint = TextGray
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent,
                    focusedContainerColor = Color(0xFFE0E0E0),
                    unfocusedContainerColor = Color(0xFFE0E0E0)
                ),
                singleLine = true,
                enabled = false
            )

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = DividerGray, thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(recipes) { recipe ->
                    RecipeListItem(
                        recipe = recipe,
                        onClick = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Memilih: ${recipe.title}"
                                )
                            }
                            onRecipeClick(recipe)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(onBack: () -> Unit, recipe: Recipe) {
    var showAllergyDialog by remember { mutableStateOf(false) }
    val highlightedIngredients = recipe.ingredients.filter { it.isHighlighted }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SkyBlue
                )
            )
        },
        containerColor = LightGrayBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Image(
                painter = painterResource(id = recipe.imageRes),
                contentDescription = recipe.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = recipe.title,
                    color = TextBlack,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = recipe.description,
                    color = TextGray,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(text = "Bahan-bahan", fontWeight = FontWeight.Bold, fontSize = 18.sp,  color = TextBlack)
            Spacer(modifier = Modifier.height(12.dp))
            recipe.ingredients.forEach { ingredient ->
                IngredientRow(
                    item = ingredient,
                    onHighlightClick = { if (ingredient.isHighlighted) showAllergyDialog = true }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Cara membuat", fontWeight = FontWeight.Bold, fontSize = 18.sp,  color = TextBlack)
            Spacer(modifier = Modifier.height(12.dp))
            recipe.steps.forEachIndexed { index, step ->
                StepRow(index = index + 1, description = step)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showAllergyDialog && highlightedIngredients.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { showAllergyDialog = false },
            confirmButton = {
                TextButton(onClick = { showAllergyDialog = false }) {
                    Text(text = "Mengerti")
                }
            },
            title = { Text(text = "Perhatian Alergi") },
            text = {
                Text(
                    text = "Resep ini menggunakan bahan yang mungkin memicu alergi: " +
                        highlightedIngredients.joinToString { it.name } + "."
                )
            }
        )
    }
}

@Composable
fun RecipeListItem(recipe: Recipe, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF7F7F7))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = recipe.imageRes),
            contentDescription = recipe.title,
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = recipe.title, fontWeight = FontWeight.Bold, fontSize = 16.sp,  color = TextBlack)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = recipe.description, color = TextGray, fontSize = 13.sp)
        }
    }
}

@Composable
fun IngredientRow(item: IngredientItem, onHighlightClick: (IngredientItem) -> Unit) {
    val contentColor = if (item.isHighlighted) DangerRed else MaterialTheme.colorScheme.onSurface
    val backgroundColor = if (item.isHighlighted) DangerRed.copy(alpha = 0.15f) else Color.White

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable(enabled = item.isHighlighted) { onHighlightClick(item) }
            .padding(vertical = 10.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = DividerGray,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = item.number.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGray,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = item.quantity,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(72.dp),
            color = TextGray
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = item.name,
            color = TextGray,
            fontSize = 14.sp,
            fontWeight = if (item.isHighlighted) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun StepRow(index: Int, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = Color.White,
            border = null,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = index.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGray,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = description, color = TextGray, fontSize = 14.sp)
    }
}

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

private val sampleRecipes = listOf(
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

@Preview(showBackground = true)
@Composable
fun RecipeListPreview() {
    PAMFPPreviewTheme {
        RecipeListScreen(onBack = {}, recipes = sampleRecipes, onRecipeClick = {})
    }
}

@Preview(showBackground = true)
@Composable
fun RecipeDetailPreview() {
    PAMFPPreviewTheme {
        RecipeDetailScreen(onBack = {}, recipe = sampleRecipes.first())
    }
}
