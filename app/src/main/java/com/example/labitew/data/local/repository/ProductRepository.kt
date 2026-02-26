package com.example.labitew.data.local.repository

import com.example.labitew.data.local.ProductDao
import com.example.labitew.data.local.mapper.toDomain
import com.example.labitew.data.local.mapper.toDto
import com.example.labitew.data.local.mapper.toEntity
import com.example.labitew.data.local.remote.ProductApi
import com.example.labitew.domain.Product
import com.example.labitew.util.NetworkChecker
import com.example.labitew.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val dao: ProductDao,
    private val api: ProductApi,
    private val networkChecker: NetworkChecker
) {

    fun getProducts(): Flow<Resource<List<Product>>> =
        dao.getProducts()
            .map { entities ->
                Resource.Success(
                    entities.map { it.toDomain() }
                ) as Resource<List<Product>>
            }
            .onStart {
                emit(Resource.Loading())

                if (networkChecker.isConnected()) {
                    try {
                        syncWithRemote()
                    } catch (e: Exception) {
                        emit(Resource.Error("Sync failed: ${e.message}"))
                    }
                }
            }

    private suspend fun syncWithRemote() {
        val remoteProducts = api.fetchProducts()
        val localUnsynced = dao.getUnsyncedProducts()

        // Sync remote → local
        remoteProducts.forEach { remoteDto ->
            val localEntity = dao.getProductById(remoteDto.id)

            if (localEntity == null) {
                dao.insertProduct(remoteDto.toEntity(isSynced = true))
            } else {
                when {
                    remoteDto.lastModified > localEntity.lastModified -> {
                        dao.insertProduct(remoteDto.toEntity(isSynced = true))
                    }
                    localEntity.lastModified > remoteDto.lastModified -> {
                        api.updateProduct(localEntity.toDto())
                        dao.insertProduct(localEntity.copy(isSynced = true))
                    }
                    else -> {
                        dao.insertProduct(localEntity.copy(isSynced = true))
                    }
                }
            }
        }

        // Push local unsynced → remote
        localUnsynced.forEach { local ->
            val existsInRemote = remoteProducts.any { it.id == local.id }
            if (!existsInRemote) {
                api.updateProduct(local.toDto())
                dao.insertProduct(local.copy(isSynced = true))
            }
        }
    }

    suspend fun addOrEdit(product: Product) {
        val isSynced = networkChecker.isConnected()
        val entity = product.toEntity().copy(isSynced = isSynced)

        // Save locally first
        dao.insertProduct(entity)

        if (isSynced) {
            try {
                api.updateProduct(entity.toDto())
            } catch (e: Exception) {
                dao.insertProduct(entity.copy(isSynced = false))
            }
        }
    }
}