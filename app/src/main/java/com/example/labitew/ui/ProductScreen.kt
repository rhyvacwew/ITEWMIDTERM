package com.example.labitew.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun ProductScreen(
    viewModel: ProductViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            Column {
                if (state.isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                Text(
                    "Product Sync App",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                viewModel.addProduct("Product ${System.currentTimeMillis() % 1000}", 99.9)
            }) {
                Text("+")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {

            Column {
                // Show error message if any
                state.error?.let {
                    Text(
                        text = "Error: $it",
                        color = Color.Red,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                if (state.products.isEmpty() && !state.isLoading) {
                    Text(
                        "No products found.",
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp)
                    )
                }

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.products) { product ->
                        ListItem(
                            headlineContent = { Text(product.name) },
                            supportingContent = { 
                                Text("Price: ₱${product.price}") 
                            },
                            trailingContent = {
                                if (!product.isSynced) {
                                    Text("Pending Sync", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                                } else {
                                    Text("Synced", color = Color(0xFF4CAF50), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        )
                        HorizontalDivider()
                    }
                }
            }

            // Full screen loader only if list is empty and we are loading
            if (state.isLoading && state.products.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}
