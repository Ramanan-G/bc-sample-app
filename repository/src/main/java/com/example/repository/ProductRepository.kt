package com.example.repository

import arrow.core.Either
import com.example.model.Product
import com.example.network.api.ProductApi
import com.example.storage.MyCache
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import javax.inject.Inject
import javax.inject.Singleton

interface ProductRepository {
    suspend fun getProducts(force : Boolean = false): Either<Throwable, Flow<List<Product>>>
    suspend fun getProduct(id: Int): Either<Throwable, Flow<Product>>
}

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApi,
    private val cache: MyCache<Int, Product>
) : ProductRepository {
    override suspend fun getProducts(force: Boolean): Either<Throwable, Flow<List<Product>>> {
        return try {
            if (force || cache.getAll().isEmpty()) {
                api.getProducts().data.data.map { it.toDomain() }.forEach { cache.put(it.id, it) }
            }
            Either.Right(cache.observeAll())
        } catch (e: Exception) {
            Either.Left(e)
        }
    }

    override suspend fun getProduct(id: Int): Either<Throwable, Flow<Product>> {
        return try {
            cache.observe(id).filterNotNull().let {
                Either.Right(it)
            }
        } catch (e: Exception) {
            Either.Left(e)
        }
    }


}