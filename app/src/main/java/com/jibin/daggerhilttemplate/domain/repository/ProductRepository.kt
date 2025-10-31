package com.jibin.daggerhilttemplate.domain.repository

import androidx.paging.PagingData
import com.jibin.daggerhilttemplate.domain.model.Product
import com.jibin.daggerhilttemplate.utils.Resource
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getProducts(): Flow<PagingData<Product>>
    suspend fun refreshProducts(): Resource<Unit>
}