package com.example.labitew.data.local.mapper

import com.example.labitew.data.local.ProductEntity
import com.example.labitew.data.local.remote.ProductDto
import com.example.labitew.domain.Product

fun ProductEntity.toDomain(): Product = Product(id, name, price, lastModified, isSynced)

fun Product.toEntity(): ProductEntity = ProductEntity(id, name, price, lastModified, isSynced)

fun ProductDto.toEntity(isSynced: Boolean): ProductEntity = ProductEntity(id, name, price, lastModified, isSynced)

fun ProductEntity.toDto(): ProductDto = ProductDto(id, name, price, lastModified)
