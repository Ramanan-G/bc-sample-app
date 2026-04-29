package com.example.ui.screens.list

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import arrow.core.some
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.model.Product
import com.example.ui.R
import com.example.ui.screens.list.ProductListScreenViewModel.UiAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    navigateToProduct: (Int) -> Unit,
    viewModel: ProductListScreenViewModel = hiltViewModel()
) {
    val scrollBehavior: TopAppBarScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    val state by viewModel.state.collectAsState()

    var showFilterBottomSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.navigation.collect {
            when (it) {
                is ProductListScreenViewModel.Destination.Product -> navigateToProduct(it.id)
            }
        }
    }
    if (showFilterBottomSheet) {
        val content = if (state is ProductListScreenViewModel.UiState.Content)
            (state as ProductListScreenViewModel.UiState.Content)
        else null
        content?.let {
            FilterBottomSheet(it.allCategories, it.selectedCategories, applyNewActiveCategories = {
                viewModel.onAction(UiAction.UpdateFilter(it))
            }) { showFilterBottomSheet = false }

        }
    }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Product List")
                },
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton({
                        showFilterBottomSheet = true
                    }) {
                        Icon(
                            painterResource(R.drawable.filter_alt_24px),
                            contentDescription = "Filter"
                        )
                    }
                }
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(state) {
                when (it) {
                    is ProductListScreenViewModel.UiState.Content -> Content(it.items.filter { item -> item.category in it.selectedCategories }) {
                        viewModel.onAction(UiAction.ProductClick(it))
                    }

                    is ProductListScreenViewModel.UiState.Error -> Error(it.message, {
                        viewModel.onAction(UiAction.RefreshList)
                    })

                    ProductListScreenViewModel.UiState.Loading -> Loading()
                }
            }
        }
    }

}

@Composable
private fun Error(message: String, retry: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.error
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Text("This is Unexpected!", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Something went wrong! Please try later",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(message)
            Button(onClick = retry) {
                Text("Retry")
            }

        }
    }
}

@Preview
@Composable
private fun ErrorPreview() {
    MaterialTheme {
        Error("Wohoo!") { }
    }
}

@Composable
private fun Loading() {
    CircularProgressIndicator()
}

@Composable
@Preview
private fun LoadingPreview() {
    MaterialTheme {
        Loading()

    }
}

@Composable
private fun Content(items: List<Product>, onClick: (Int) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {

        items(items, key = { it.id }) {
            ProductCard(it, onClick = { onClick(it.id) })
        }
    }
}

@Preview
@Composable
private fun ContentPreview() {
    MaterialTheme {
        Content((1..5).map {
            Product(
                id = it,
                title = "Essence Mascara Lash Princess",
                description = "The Essence Mascara Lash Princess is a popular mascara known for its volumizing effect.",
                category = "beauty",
                price = 10,
                discountPercentage = 7.17,
                rating = 4.94,
                stock = 5,
                brand = "Essence",
                thumbnail = "https://cdn.dummyjson.com/products/images/beauty/Essence%20Mascara%20Lash%20Princess/thumbnail.jpg",
                images = listOf()
            )
        }) { }
    }
}

@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
    ) {
        Column {
            // --- Product Image ---
            Box(
                modifier = Modifier
                    .height(180.dp)
                    .fillMaxWidth()
            ) {
                var alpha by remember { mutableFloatStateOf(1f) }
                AsyncImage(
                    model = product.thumbnail,
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    onError = {
                        alpha = 0.3f
                    },
                    alpha = alpha,
                    error = painterResource(R.drawable.broken_image_24px),
                    modifier = Modifier.fillMaxSize()
                )

                // Floating Badge for Discount
                if (product.discountPercentage > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.error,
                        shape = RoundedCornerShape(topStart = 0.dp, bottomEnd = 12.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "-${product.discountPercentage.toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // --- Product Details ---
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.brand,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.star_24px),
                        contentDescription = null,
                        tint = Color(0xFFFFB800), // Gold
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${product.rating}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    val (statusText, color) = when (product.stock) {
                        0 -> "Unavailable" to Color.Red
                        in 1..50 -> "Limited" to Color(0xFFFF5722)
                        else -> "Available" to Color.Green
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = color
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // --- Pricing ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        val originalPrice = product.price / (1 - (product.discountPercentage / 100))
                        Text(
                            text = "%.2f".format(originalPrice),
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = Color.Gray
                        )
                        Text(
                            text = "$${product.price}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F5F5)
@Composable
fun ProductCardPreview() {
    val mockProduct = Product(
        id = 1,
        title = "Essence Mascara Lash Princess",
        description = "The Essence Mascara Lash Princess is a popular mascara known for its volumizing effect.",
        category = "beauty",
        price = 10,
        discountPercentage = 7.17,
        rating = 4.94,
        stock = 5,
        brand = "Essence",
        thumbnail = "https://cdn.dummyjson.com/products/images/beauty/Essence%20Mascara%20Lash%20Princess/thumbnail.jpg",
        images = listOf()
    )

    MaterialTheme {
        Box(
            modifier = Modifier
                .padding(16.dp)
                .width(200.dp)
        ) {
            ProductCard(
                product = mockProduct,
                onClick = { /* Navigate to details */ }
            )
        }
    }
}