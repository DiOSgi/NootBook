package eus.julen.wherewasi.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import eus.julen.wherewasi.ui.components.EmptyStateCard
import eus.julen.wherewasi.ui.components.FiltrosNotasBottomSheet
import eus.julen.wherewasi.ui.components.NotaCard
import eus.julen.wherewasi.ui.theme.WhereWasIBlue
import eus.julen.wherewasi.ui.theme.WhereWasIFavorito
import eus.julen.wherewasi.ui.theme.WhereWasIInk
import eus.julen.wherewasi.ui.theme.WhereWasIMuted
import eus.julen.wherewasi.ui.theme.WhereWasIPaper
import eus.julen.wherewasi.ui.theme.WhereWasISage
import eus.julen.wherewasi.ui.theme.WhereWasIWhite
import eus.julen.wherewasi.ui.viewmodels.AppViewModelProvider
import eus.julen.wherewasi.ui.viewmodels.NotasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotasScreen(
    modifier: Modifier = Modifier,
    viewModel: NotasViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onNotaClick: (Int) -> Unit = {},
    onAddNotaClick: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState()
    val filtros = uiState.filtrosState
    val soloFavoritas = filtros.soloFavoritas
    val hayFiltrosOBusqueda = uiState.busquedaQuery.isNotBlank() || filtros.totalFiltrosActivos > 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WhereWasIPaper)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                onClick = {
                    val aleatoria = viewModel.obtenerNotaAleatoria()
                    aleatoria?.let { onNotaClick(it.nota.id) }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = WhereWasIWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Casino,
                        contentDescription = null,
                        tint = WhereWasIInk,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Nota aleatoria",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = WhereWasIInk
                    )
                }
            }

            Card(
                onClick = { viewModel.onFavoritasClick() },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (soloFavoritas) WhereWasIFavorito else WhereWasIWhite
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (soloFavoritas) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Notas favoritas",
                        tint = if (soloFavoritas) WhereWasIWhite else WhereWasIInk,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Favoritas",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (soloFavoritas) WhereWasIWhite else WhereWasIInk
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = uiState.busquedaQuery,
                onValueChange = { viewModel.onBusquedaChanged(it) },
                placeholder = {
                    Text(text = "Buscar", color = WhereWasIMuted, fontSize = 14.sp)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = WhereWasIMuted
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = WhereWasIWhite,
                    unfocusedContainerColor = WhereWasIWhite,
                    focusedBorderColor = WhereWasIBlue,
                    unfocusedBorderColor = WhereWasISage,
                    focusedTextColor = WhereWasIInk,
                    unfocusedTextColor = WhereWasIInk
                ),
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = { viewModel.toggleMostrarFiltros(true) },
                modifier = Modifier
                    .background(
                        if (filtros.totalFiltrosActivos > 0) WhereWasIBlue else WhereWasIWhite,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "Filtrar",
                    tint = if (filtros.totalFiltrosActivos > 0) WhereWasIWhite else WhereWasIInk
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        //Contenido de notitas muejeje
        if (uiState.listaNotas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 24.dp),
            ) {
                EmptyStateCard(
                    icon = Icons.Outlined.Edit,
                    title = if (hayFiltrosOBusqueda) {
                        "Sin resultados"
                    } else {
                        "Tus notas están vacías"
                    },
                    description = if (hayFiltrosOBusqueda) {
                        "No encontramos ningúna nota que coincida con tus criterios."
                    } else {
                        "¡Añade tu primera nota si algo te ha llamado la atención leyendo!"
                    },
                    buttonText = if (hayFiltrosOBusqueda) {
                        "Limpiar filtros"
                    } else {
                        "Añadir nota"
                    },
                    onButtonClick = {
                        if (hayFiltrosOBusqueda) {
                            viewModel.onBusquedaChanged("")
                            viewModel.restablecerFiltros()
                        } else {
                        //Enviar al escritor de notas
                        }
                    }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(
                    items = uiState.listaNotas,
                    key = { item -> item.nota.id }
                ) { item ->
                    NotaCard(
                        notaConLibro = item,
                        onTickClick = { viewModel.incrementarLecturas(item) },
                        onFavoritoClick = { viewModel.alternarFavorito(item) },
                        onMoreClick = { onNotaClick(item.nota.id) }
                    )
                }
            }
        }
        if (uiState.mostrarBottomSheetFiltros) {
            FiltrosNotasBottomSheet(
                sheetState = sheetState,
                filtrosActuales = uiState.filtrosState,
                totalNotasFiltradas = uiState.listaNotas.size,
                onDismissRequest = { viewModel.toggleMostrarFiltros(false) },
                onAplicarFiltros = { nuevosFiltros ->
                    viewModel.aplicarFiltros(nuevosFiltros)
                },
                onRestablecerFiltros = {
                    viewModel.restablecerFiltros()
                }
            )
        }
    }
}
