package com.jibin.daggerhilttemplate.presentation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.jibin.daggerhilttemplate.domain.model.Product
import com.jibin.daggerhilttemplate.domain.usecase.GetProductsUseCase
import com.jibin.daggerhilttemplate.domain.usecase.RefreshProductsUseCase
import com.jibin.daggerhilttemplate.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase,
    private val refreshProductsUseCase: RefreshProductsUseCase
) : ViewModel() {

    val products: Flow<PagingData<Product>> = getProductsUseCase()
        .cachedIn(viewModelScope)

    private val _refreshState = MutableStateFlow<Resource<Unit>?>(null)
    val refreshState: StateFlow<Resource<Unit>?> = _refreshState

    init {
        refreshProducts()
    }

    fun refreshProducts() {
        viewModelScope.launch {
            _refreshState.value = Resource.Loading()
            _refreshState.value = refreshProductsUseCase()
        }
    }
}