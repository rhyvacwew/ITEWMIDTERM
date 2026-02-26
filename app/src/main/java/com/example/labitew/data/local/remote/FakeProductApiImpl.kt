package com.example.labitew.data.local.remote

import kotlinx.coroutines.delay

class FakeProductApiImpl : ProductApi {

    private val fakeProducts = mutableListOf(
        ProductDto(
            id = "1",
            name = "Laptop",
            price = 50000.0,
            lastModified = System.currentTimeMillis()
        ),
        ProductDto(
            id = "2",
            name = "Phone",
            price = 20000.0,
            lastModified = System.currentTimeMillis()
        )
    )

    override suspend fun fetchProducts(): List<ProductDto> {
        delay(1000)
        return fakeProducts
    }

    override suspend fun updateProduct(product: ProductDto) {
        fakeProducts.removeAll { it.id == product.id }
        fakeProducts.add(product)
    }
}