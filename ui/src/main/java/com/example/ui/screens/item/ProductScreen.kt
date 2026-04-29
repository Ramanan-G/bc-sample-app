package com.example.ui.screens.item

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.example.model.Product
import com.example.ui.R
import com.example.ui.screens.item.ProductScreenViewModel.UiAction
import com.example.ui.screens.list.ProductCard

@Composable
fun ProductScreen(viewModel: ProductScreenViewModel = hiltViewModel(), onBackClick: () -> Unit) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.navigation.collect {
            when (it) {
                ProductScreenViewModel.Destination.Up -> onBackClick()
            }
        }
    }
    Scaffold() { innerPadding ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(state) {
                when (it) {
                    is ProductScreenViewModel.UiState.Content -> Content(product = it.item) {
                        viewModel.onAction(UiAction.BackClick)
                    }

                    is ProductScreenViewModel.UiState.Error -> Error(it.message, {
                        viewModel.onAction(UiAction.RefreshList)
                    })

                    ProductScreenViewModel.UiState.Loading -> Loading()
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


@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun Content(
    product: Product,
    onBackClick: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { product.images.size })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // --- TOP HALF: ViewPager & Back Button ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                var alpha by remember { mutableFloatStateOf(1f) }
                AsyncImage(
                    model = product.images[page],
                    contentDescription = null,
                    onError = {
                        alpha = 0.3f
                    },
                    alpha = alpha,
                    contentScale = ContentScale.Crop,
                    error = painterResource(R.drawable.broken_image_24px),
                    modifier = Modifier.fillMaxSize(),
                )
            }
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.TopStart)
            ) {
                Icon(painterResource(R.drawable.arrow_back_24px), contentDescription = "Back")
            }
            // --- Progress Dots (Indicator) ---
            Row(
                Modifier
                    .height(50.dp)
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(product.images.size) { iteration ->
                    val color = if (pagerState.currentPage == iteration)
                        MaterialTheme.colorScheme.primary
                    else
                        Color.LightGray

                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(color)
                            .size(if (pagerState.currentPage == iteration) 10.dp else 8.dp)
                    )
                }
            }
        }

        // --- BOTTOM HALF: Info ---
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = product.brand,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = product.category.replaceFirstChar { it.uppercase() },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Text(
                text = product.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // Rating and Stock
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painterResource(R.drawable.star_24px),
                    contentDescription = null,
                    tint = Color(0xFFFFB800)
                )
                Text(
                    text = "${product.rating}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text(
                text = "Description",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = product.description,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(100.dp)) // Padding for bottom bar
        }
    }
}


@Preview(showBackground = true, backgroundColor = 0xFFF5F5F5)
@Composable
fun ProductContentPreview() {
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

        Content(
            product = mockProduct,
            onBackClick = { /* Navigate to details */ }
        )
    }

}