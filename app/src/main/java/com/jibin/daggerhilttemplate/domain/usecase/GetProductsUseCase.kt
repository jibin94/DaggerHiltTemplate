package com.jibin.daggerhilttemplate.domain.usecase

import androidx.paging.PagingData
import com.jibin.daggerhilttemplate.domain.model.Product
import com.jibin.daggerhilttemplate.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    operator fun invoke(): Flow<PagingData<Product>> {
        return repository.getProducts()
    }
}