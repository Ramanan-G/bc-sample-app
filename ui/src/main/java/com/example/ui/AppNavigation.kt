package com.example.ui

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.item.ProductScreen
import com.example.ui.screens.list.ProductListScreen
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route {

    @Serializable
    data object ProductList : Route

    @Serializable
    data class Product(val id: Int) : Route
}


@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    Surface{
        NavHost(navController, Route.ProductList) {
            composable<Route.ProductList> {
                ProductListScreen(
                    navigateToProduct = { navController.navigate(Route.Product(it)) }
                )
            }
            composable<Route.Product> {
                ProductScreen(
                    onBackClick = { navController.navigateUp() }
                )
            }
        }
    }
}