package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.CropListingEntity
import com.example.ui.components.CropCard
import com.example.ui.theme.AgroGreenContainer
import com.example.ui.theme.AgroGreenDark
import com.example.ui.theme.AgroGreenLight
import com.example.ui.theme.AgroGreenPrimary
import com.example.ui.viewmodel.AgroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(
    viewModel: AgroViewModel,
    onOpenNewListing: () -> Unit,
    onOpenNewTransport: () -> Unit,
    onNegotiate: (CropListingEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedRegion by viewModel.selectedRegion.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val organicOnly by viewModel.organicOnly.collectAsState()
    val listings by viewModel.filteredListings.collectAsState()

    val regions = listOf("Todas", "Junín", "Cusco", "Piura", "Huánuco", "Cajamarca", "Puno", "Ica", "Lima")
    val categories = listOf("Todas", "Frutas", "Tubérculos", "Cereales", "Café y Cacao", "Hortalizas")

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenNewListing,
                containerColor = AgroGreenPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("fab_add_crop")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Publicar Cosecha"
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Publicar Lote",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchQuery.value = it },
                placeholder = { Text("Buscar palta, cacao, café, papa, región...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = AgroGreenPrimary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Limpiar búsqueda"
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("marketplace_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Region Filter Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Región:",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(end = 8.dp)
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(regions) { region ->
                        FilterChip(
                            selected = selectedRegion == region,
                            onClick = { viewModel.selectedRegion.value = region },
                            label = { Text(region, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AgroGreenContainer,
                                selectedLabelColor = AgroGreenDark
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Category & Organic Filter Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    FilterChip(
                        selected = organicOnly,
                        onClick = { viewModel.organicOnly.value = !organicOnly },
                        label = { Text("🌱 Solo Orgánicos", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFC8E6C9),
                            selectedLabelColor = AgroGreenDark
                        )
                    )
                }

                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { viewModel.selectedCategory.value = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AgroGreenContainer,
                            selectedLabelColor = AgroGreenDark
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Result count bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Lotes Disponibles (${listings.size})",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = AgroGreenDark
                    )
                )

                if (searchQuery.isNotEmpty() || selectedRegion != "Todas" || selectedCategory != "Todas" || organicOnly) {
                    Text(
                        text = "Restablecer Filtros",
                        style = MaterialTheme.typography.labelSmall.copy(color = AgroGreenPrimary),
                        modifier = Modifier.clickable {
                            viewModel.searchQuery.value = ""
                            viewModel.selectedRegion.value = "Todas"
                            viewModel.selectedCategory.value = "Todas"
                            viewModel.organicOnly.value = false
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Listings Feed
            if (listings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "🌾 No se encontraron lotes agrícolas",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Prueba cambiando los filtros o publica la primera oferta de tu región.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(listings) { crop ->
                        CropCard(
                            crop = crop,
                            onFavoriteToggle = { viewModel.toggleFavorite(crop.id, crop.isFavorite) },
                            onNegotiateClick = { onNegotiate(crop) },
                            onRequestTransportClick = onOpenNewTransport
                        )
                    }
                }
            }
        }
    }
}
