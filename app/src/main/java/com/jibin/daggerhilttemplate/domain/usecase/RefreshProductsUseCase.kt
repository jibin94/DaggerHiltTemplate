package com.jibin.daggerhilttemplate.domain.usecase

import com.jibin.daggerhilttemplate.domain.repository.ProductRepository
import com.jibin.daggerhilttemplate.utils.Resource
import javax.inject.Inject

class RefreshProductsUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(): Resource<Unit> {
        return repository.refreshProducts()
    }
}