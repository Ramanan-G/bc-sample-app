package com.example.network.api

import com.example.network.model.ProductListResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ProductApi {

    @GET("randomproducts")
    suspend fun getProducts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
    ) : ProductListResponse
}