package com.jibin.daggerhilttemplate.data.remote.dto

import com.jibin.daggerhilttemplate.domain.model.Product

data class ProductDto(
    val id: Int,
    val title: String?,
    val description: String?,
    val price: Double?,
    val discountPercentage: Double?,
    val rating: Double?,
    val stock: Int?,
    val brand: String?,
    val category: String?,
    val thumbnail: String?,
    val images: List<String>?
)

data class ProductResponseDto(
    val products: List<ProductDto>,
    val total: Int,
    val skip: Int,
    val limit: Int
)

fun ProductDto.toDomain(): Product {
    return Product(
        id = id,
        title = title.orEmpty(),
        description = description.orEmpty(),
        price = price ?: 0.0,
        discountPercentage = discountPercentage ?: 0.0,
        rating = rating ?: 0.0,
        stock = stock ?: 0,
        brand = brand.orEmpty(),
        category = category.orEmpty(),
        thumbnail = thumbnail.orEmpty(),
        images = images.orEmpty()
    )
}