package com.example.network.model

import com.example.model.Product
import kotlinx.serialization.Serializable

@Serializable
data class ProductListResponse(
    val data: Data = Data(),
    val message: String = "",
    val statusCode: Int = 0,
    val success: Boolean = false
)

@Serializable
data class Data(
    val currentPageItems: Int = 0,
    val data: List<ProductResponse> = listOf(),
    val limit: Int = 0,
    val nextPage: Boolean = false,
    val page: Int = 0,
    val previousPage: Boolean = false,
    val totalItems: Int = 0,
    val totalPages: Int = 0
)

@Serializable
data class ProductResponse(
    val brand: String = "",
    val category: String = "",
    val description: String = "",
    val discountPercentage: Double = 0.0,
    val id: Int = 0,
    val images: List<String> = listOf(),
    val price: Int = 0,
    val rating: Double = 0.0,
    val stock: Int = 0,
    val thumbnail: String = "",
    val title: String = ""
) {
    fun toDomain() = Product(
        brand = brand,
        category = category,
        description = description,
        discountPercentage = discountPercentage,
        id = id,
        images = images,
        price = price,
        rating = rating,
        stock = stock,
        thumbnail = thumbnail,
        title = title,
    )
}
