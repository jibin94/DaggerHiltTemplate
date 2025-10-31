package com.jibin.daggerhilttemplate.data.remote

import com.jibin.daggerhilttemplate.data.remote.dto.ProductResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int = 20,
        @Query("skip") skip: Int = 0
    ): ProductResponseDto
}