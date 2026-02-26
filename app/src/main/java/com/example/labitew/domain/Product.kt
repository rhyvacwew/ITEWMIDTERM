package com.example.labitew.domain

data class Product(
    val id: String,
    val name: String,
    val price: Double,
    val lastModified: Long,
    val isSynced: Boolean
)