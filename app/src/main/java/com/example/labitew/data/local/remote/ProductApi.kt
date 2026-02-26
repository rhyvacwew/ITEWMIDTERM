package com.example.labitew.data.local.remote

interface ProductApi {

    suspend fun fetchProducts(): List<ProductDto>

    suspend fun updateProduct(product: ProductDto)
}