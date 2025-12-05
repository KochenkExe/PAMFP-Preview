@file:OptIn(ExperimentalMaterial3Api::class)

package hj.dp.pamfp_preview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import hj.dp.pamfp_preview.ui.theme.DangerRed
import hj.dp.pamfp_preview.ui.theme.DividerGray
import hj.dp.pamfp_preview.ui.theme.LightGrayBackground
import hj.dp.pamfp_preview.ui.theme.PAMFPPreviewTheme
import hj.dp.pamfp_preview.ui.theme.SkyBlue
import hj.dp.pamfp_preview.ui.theme.TextBlack
import hj.dp.pamfp_preview.ui.theme.TextGray

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PAMFPPreviewTheme {
                val viewModel: RecipeViewModel = viewModel()
                val recipes = viewModel.recipes
                val currentScreen = viewModel.currentScreen
                val selectedRecipe = viewModel.selectedRecipe
                val isLoading = viewModel.isLoading
                val errorMessage = viewModel.errorMessage
                val snackbarHostState = remember { SnackbarHostState() }
                val context = LocalContext.current

                LaunchedEffect(errorMessage) {
                    errorMessage?.let { message ->
                        snackbarHostState.showSnackbar(message)
                        if (recipes.isEmpty()) {
                            viewModel.loadRecipesWithVolley(context)
                        }
                    }
                }

                Surface(color = MaterialTheme.colorScheme.background) {
                    when (currentScreen) {
                        RecipeScreen.List -> RecipeListScreen(
                            onBack = { finish() },
                            recipes = recipes,
                            onRecipeClick = viewModel::selectRecipe,
                            isLoading = isLoading,
                            onRefresh = viewModel::loadRecipes,
                            snackbarHostState = snackbarHostState
                        )

                        RecipeScreen.Detail -> selectedRecipe?.let {
                            RecipeDetailScreen(
                                recipe = it,
                                onBack = viewModel::backToList
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecipeListScreen(
    onBack: () -> Unit,
    recipes: List<Recipe>,
    onRecipeClick: (Recipe) -> Unit,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Daftar Resep",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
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

            when {
                isLoading && recipes.isEmpty() -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 48.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    CircularProgressIndicator()
                }

                recipes.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Belum ada resep", color = TextGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        TextButton(onClick = onRefresh) {
                            Text(text = "Muat ulang")
                        }
                    }
                }

                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(recipes) { recipe ->
                        RecipeListItem(
                            recipe = recipe,
                            onClick = {
                                onRecipeClick(recipe)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecipeDetailScreen(onBack: () -> Unit, recipe: Recipe) {
    var showAllergyDialog by remember { mutableStateOf(false) }
    val highlightedIngredients = recipe.ingredients.filter { it.isAllergen }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = recipe.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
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
            AsyncImage(
                model = recipe.imageUrl,
                contentDescription = recipe.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp)),
                placeholder = painterResource(id = R.drawable.nasi_goreng_placeholder),
                error = painterResource(id = R.drawable.nasi_goreng_placeholder)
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
            Text(text = "Bahan-bahan", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextBlack)
            Spacer(modifier = Modifier.height(12.dp))
            recipe.ingredients.forEach { ingredient ->
                IngredientRow(
                    item = ingredient,
                    onHighlightClick = { if (ingredient.isAllergen) showAllergyDialog = true }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Cara membuat", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextBlack)
            Spacer(modifier = Modifier.height(12.dp))
            recipe.steps.forEach { step ->
                StepRow(item = step)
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
        AsyncImage(
            model = recipe.imageUrl,
            contentDescription = recipe.title,
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(id = R.drawable.nasi_goreng_placeholder),
            error = painterResource(id = R.drawable.nasi_goreng_placeholder)
        )

        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = recipe.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextBlack)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = recipe.description, color = TextGray, fontSize = 13.sp)
        }
    }
}

@Composable
fun IngredientRow(item: IngredientItem, onHighlightClick: (IngredientItem) -> Unit) {
    val textColor = if (item.isAllergen) DangerRed else TextGray
    val backgroundColor = if (item.isAllergen) DangerRed.copy(alpha = 0.15f) else Color.White

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable(enabled = item.isAllergen) { onHighlightClick(item) }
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
            color = textColor,
            fontSize = 14.sp,
            fontWeight = if (item.isAllergen) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun StepRow(item: StepItem) {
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
                    text = item.number.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGray,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = item.description, color = TextGray, fontSize = 14.sp)
    }
}

private val previewIngredients = listOf(
    IngredientItem(1, "500 gram", "Nasi"),
    IngredientItem(2, "2 butir", "Telur", isAllergen = true)
)

private val previewSteps = listOf(
    StepItem(1, "Langkah pertama"),
    StepItem(2, "Langkah kedua")
)

private val previewRecipes = listOf(
    Recipe(
        id = 1,
        title = "Contoh Resep",
        description = "Deskripsi singkat resep dari Supabase.",
        imageUrl = "https://via.placeholder.com/300",
        ingredients = previewIngredients,
        steps = previewSteps
    )
)

@Preview(showBackground = true)
@Composable
fun RecipeListPreview() {
    PAMFPPreviewTheme {
        RecipeListScreen(
            onBack = {},
            recipes = previewRecipes,
            onRecipeClick = {},
            isLoading = false,
            onRefresh = {},
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RecipeDetailPreview() {
    PAMFPPreviewTheme {
        RecipeDetailScreen(onBack = {}, recipe = previewRecipes.first())
    }
}
