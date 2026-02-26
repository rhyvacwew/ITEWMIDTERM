package com.example.labitew.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.labitew.data.local.repository.ProductRepository
import com.example.labitew.domain.Product
import com.example.labitew.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProductUiState())
    val state: StateFlow<ProductUiState> = _state.asStateFlow()

    init {
        loadProducts()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            repository.getProducts().collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _state.value = _state.value.copy(
                            isLoading = true,
                            products = result.data ?: _state.value.products
                        )
                    }
                    is Resource.Success -> {
                        _state.value = ProductUiState(
                            products = result.data ?: emptyList(),
                            isLoading = false,
                            error = null
                        )
                    }
                    is Resource.Error -> {
                        _state.value = ProductUiState(
                            products = result.data ?: _state.value.products,
                            error = result.message,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    fun addProduct(name: String, price: Double) {
        viewModelScope.launch {
            repository.addOrEdit(
                Product(
                    id = System.currentTimeMillis().toString(),
                    name = name,
                    price = price,
                    lastModified = System.currentTimeMillis(),
                    isSynced = false
                )
            )
        }
    }
}
