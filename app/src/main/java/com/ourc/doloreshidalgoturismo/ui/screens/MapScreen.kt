package com.ourc.doloreshidalgoturismo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.ourc.doloreshidalgoturismo.ui.components.PlaceDialog
import com.ourc.doloreshidalgoturismo.ui.components.PlacesList
import com.ourc.doloreshidalgoturismo.ui.viewmodel.MapViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: MapViewModel
) {
    val places by viewModel.places.collectAsState()
    val showDialog by viewModel.showDialog.collectAsState()
    val selectedPlace by viewModel.selectedPlace.collectAsState()

    val doloreshidalgoCenter = LatLng(21.1560, -100.9318)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(doloreshidalgoCenter, 14f)
    }

    val errorMessage by viewModel.errorMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Turismo Dolores Hidalgo") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.showAddDialog(cameraPositionState.position.target)
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar lugar")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = false // Cambiar a true si necesitas ubicación
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    myLocationButtonEnabled = false
                ),
                onMapLongClick = { latLng ->
                    viewModel.showAddDialog(latLng)
                }
            ) {
                places.forEach { place ->
                    val position = LatLng(place.latitude, place.longitude)

                    Marker(
                        state = MarkerState(position = position),
                        title = place.name,
                        snippet = place.description,
                        onInfoWindowClick = {
                            viewModel.showEditDialog(place)
                        }
                    )
                }
            }

            PlacesList(
                places = places,
                onPlaceClick = { place ->
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(
                        LatLng(place.latitude, place.longitude),
                        16f
                    )
                },
                onEditClick = { place ->
                    viewModel.showEditDialog(place)
                },
                onDeleteClick = { place ->
                    viewModel.deletePlace(place)
                },
                onFavoriteClick = { place ->
                    viewModel.toggleFavorite(place)
                }
            )
        }

        if (showDialog) {
            PlaceDialog(
                place = selectedPlace,
                onDismiss = { viewModel.dismissDialog() },
                onSave = { name, description, latLng, category, color ->
                    if (selectedPlace != null) {
                        viewModel.updatePlace(
                            selectedPlace!!.copy(
                                name = name,
                                description = description,
                                latitude = latLng.latitude,
                                longitude = latLng.longitude,
                                category = category,
                                markerColor = color
                            )
                        )
                    } else {
                        viewModel.addPlace(name, description, latLng, category, color)
                    }
                }
            )
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var showSearchBar by remember { mutableStateOf(false) }

    val filteredPlaces = remember(places, searchQuery) {
        if (searchQuery.isBlank()) {
            places
        } else {
            places.filter { place ->
                place.name.contains(searchQuery, ignoreCase = true) ||
                        place.description.contains(searchQuery, ignoreCase = true) ||
                        place.category.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    TopAppBar(
        title = { Text("Turismo Dolores Hidalgo") },
        actions = {
            IconButton(onClick = { showSearchBar = !showSearchBar }) {
                Icon(Icons.Default.Search, contentDescription = "Buscar")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )

    if (showSearchBar) {
        SearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            onSearch = { },
            active = false,
            onActiveChange = { },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text("Buscar lugares...") }
        ) { }
    }

}
