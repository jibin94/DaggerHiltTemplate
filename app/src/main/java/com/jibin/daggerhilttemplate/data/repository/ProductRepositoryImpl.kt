package com.jibin.daggerhilttemplate.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.jibin.daggerhilttemplate.data.local.ProductDao
import com.jibin.daggerhilttemplate.data.local.entity.toDomain
import com.jibin.daggerhilttemplate.data.local.entity.toEntity
import com.jibin.daggerhilttemplate.data.remote.ApiService
import com.jibin.daggerhilttemplate.data.remote.dto.toDomain
import com.jibin.daggerhilttemplate.domain.model.Product
import com.jibin.daggerhilttemplate.domain.repository.ProductRepository
import com.jibin.daggerhilttemplate.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val productDao: ProductDao
) : ProductRepository {

    override fun getProducts(): Flow<PagingData<Product>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { productDao.getAllProducts() }
        ).flow.map { pagingData ->
            pagingData.map { it.toDomain() }
        }
    }

    override suspend fun refreshProducts(): Resource<Unit> {
        return try {
            val response = apiService.getProducts(limit = 100)
            val products = response.products.map { it.toDomain().toEntity() }
            productDao.clearAll()
            productDao.insertProducts(products)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error occurred")
        }
    }
}