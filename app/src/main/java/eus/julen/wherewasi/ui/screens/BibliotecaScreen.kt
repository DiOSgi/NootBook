package eus.julen.wherewasi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import eus.julen.wherewasi.data.local.entity.Libro
import eus.julen.wherewasi.ui.components.EmptyStateCard
import eus.julen.wherewasi.ui.components.FiltroBibliotecaBottomSheet
import eus.julen.wherewasi.ui.theme.EstadoAbandonado
import eus.julen.wherewasi.ui.theme.EstadoAbandonadoBg
import eus.julen.wherewasi.ui.theme.EstadoLeyendo
import eus.julen.wherewasi.ui.theme.EstadoLeyendoBg
import eus.julen.wherewasi.ui.theme.EstadoPausa
import eus.julen.wherewasi.ui.theme.EstadoPausaBg
import eus.julen.wherewasi.ui.theme.EstadoPendiente
import eus.julen.wherewasi.ui.theme.EstadoPendienteBg
import eus.julen.wherewasi.ui.theme.EstadoTerminado
import eus.julen.wherewasi.ui.theme.EstadoTerminadoBg
import eus.julen.wherewasi.ui.theme.TagCita
import eus.julen.wherewasi.ui.theme.TagPensamiento
import eus.julen.wherewasi.ui.theme.TagPregunta
import eus.julen.wherewasi.ui.theme.TagResumen
import eus.julen.wherewasi.ui.theme.WhereWasIBlue
import eus.julen.wherewasi.ui.theme.WhereWasIFavorito
import eus.julen.wherewasi.ui.theme.WhereWasIInk
import eus.julen.wherewasi.ui.theme.WhereWasIMuted
import eus.julen.wherewasi.ui.theme.WhereWasIPaper
import eus.julen.wherewasi.ui.theme.WhereWasISage
import eus.julen.wherewasi.ui.theme.WhereWasIWhite
import eus.julen.wherewasi.ui.viewmodels.AppViewModelProvider
import eus.julen.wherewasi.ui.viewmodels.BibliotecaViewModel
import eus.julen.wherewasi.ui.viewmodels.EstadoOption
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibliotecaScreen(
    modifier: Modifier = Modifier,
    viewModel: BibliotecaViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onLibroClick: (Int) -> Unit = {},
    onAddLibroClick: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filtros = uiState.filtrosState
    val sheetState = rememberModalBottomSheetState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WhereWasIPaper)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // 1. Buscador con botón de ajuste
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = filtros.busquedaQuery,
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

        // 2. Barra de Chips y Botón Corazón
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón Favoritos
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (filtros.soloFavoritos) WhereWasIFavorito else WhereWasIWhite)
                    .clickable {
                        viewModel.aplicarFiltros(filtros.copy(soloFavoritos = !filtros.soloFavoritos))
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (filtros.soloFavoritos) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favoritos",
                    tint = if (filtros.soloFavoritos) WhereWasIWhite else WhereWasIMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Chip "Todos"
            val esTodos = filtros.estadosSeleccionados.isEmpty()
            FilterChip(
                selected = esTodos,
                onClick = {
                    viewModel.aplicarFiltros(filtros.copy(estadosSeleccionados = emptySet()))
                },
                label = { Text(text = "Todos", fontSize = 13.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = WhereWasIWhite,
                    labelColor = WhereWasIMuted,
                    selectedContainerColor = WhereWasIBlue,
                    selectedLabelColor = WhereWasIWhite
                )
            )

            // Chips de Estado (Selección Única)
            EstadoOption.entries.forEach { estado ->
                val isSelected = filtros.estadosSeleccionados.size == 1 && filtros.estadosSeleccionados.contains(estado)
                val (colorEstado, colorBg) = getEstadoOptionColors(estado)

                FilterChip(
                    selected = isSelected,
                    onClick = {
                        val nuevoEstadoSet = if (isSelected) emptySet() else setOf(estado)
                        viewModel.aplicarFiltros(filtros.copy(estadosSeleccionados = nuevoEstadoSet))
                    },
                    label = {
                        Text(
                            text = estado.state,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = WhereWasIWhite,
                        labelColor = WhereWasIMuted,
                        selectedContainerColor = colorEstado,
                        selectedLabelColor = WhereWasIWhite
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Grid Principal de Libros (3 Columnas)
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Banner de Selección Aleatoria (Solo si el filtro es 'Pendientes')
            val soloPendientes = filtros.estadosSeleccionados.size == 1 &&
                    filtros.estadosSeleccionados.any {
                        it == EstadoOption.PENDIENTE || it.name.equals("PENDIENTE", ignoreCase = true)
                    }

            if (soloPendientes && uiState.listaLibros.isNotEmpty()) {
                item(span = { GridItemSpan(3) }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val libroAleatorio = uiState.listaLibros.randomOrNull()
                                libroAleatorio?.let { onLibroClick(it.id) }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = WhereWasIBlue)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Casino,
                                contentDescription = null,
                                tint = WhereWasIWhite,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = "Elegir libro aleatoriamente",
                                    color = WhereWasIWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Deja que la app decida qué leer",
                                    color = WhereWasISage,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.listaLibros.isEmpty()) {
                item(span = { GridItemSpan(3) }) {
                    Spacer(modifier = Modifier.height(24.dp))

                    val hayFiltrosOFirmaBuscador = filtros.busquedaQuery.isNotBlank() || filtros.totalFiltrosActivos > 0

                    EmptyStateCard(
                        icon = Icons.Outlined.AutoStories,
                        title = if (hayFiltrosOFirmaBuscador) {
                            "Sin resultados"
                        } else {
                            "Tu biblioteca está vacía"
                        },
                        description = if (hayFiltrosOFirmaBuscador) {
                            "No encontramos ningún libro que coincida con tus criterios."
                        } else {
                            "¡Añade tu primer libro para empezar a gestionar tus lecturas!"
                        },
                        buttonText = if (hayFiltrosOFirmaBuscador) {
                            "Limpiar filtros"
                        } else {
                            "Añadir libro"
                        },
                        onButtonClick = {
                            if (hayFiltrosOFirmaBuscador) {
                                viewModel.restablecerFiltros()
                            } else {
                                onAddLibroClick()
                            }
                        }
                    )
                }
            } else {
                items(
                    items = uiState.listaLibros,
                    key = { libro -> libro.id }
                ) { libro ->
                    LibroGridItem(
                        libro = libro,
                        onClick = { onLibroClick(libro.id) }
                    )
                }
            }
        }
    }
    if (uiState.mostrarBottomSheetFiltros) {
        FiltroBibliotecaBottomSheet(
            sheetState = sheetState,
            filtrosActuales = filtros,
            totalLibrosFiltrados = uiState.listaLibros.size,
            onDismissRequest = { viewModel.toggleMostrarFiltros(false) },
            onAplicarFiltros = { nuevosFiltros -> viewModel.aplicarFiltros(nuevosFiltros) },
            onRestablecerFiltros = { viewModel.restablecerFiltros() }
        )
    }
}

@Composable
fun LibroGridItem(
    libro: Libro,
    onClick: () -> Unit
) {
    val colorPortada = when (libro.estado.uppercase()) {
        "LEYENDO" -> EstadoLeyendo
        "PAUSA" -> EstadoPausa
        "TERMINADO" -> EstadoTerminado
        "ABANDONADO" -> EstadoAbandonado
        "PENDIENTE" -> EstadoPendiente
        else -> when (libro.id % 4) {
            0 -> TagPensamiento
            1 -> TagCita
            2 -> TagResumen
            else -> TagPregunta
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.70f)
                .clip(RoundedCornerShape(8.dp))
                .background(colorPortada)
        ) {
            // Si el libro tiene portada seleccionada, la renderizamos
            if (!libro.portadaUri.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(
                            libro.portadaUri?.let { path ->
                                if (path.startsWith("content://")) android.net.Uri.parse(path) else File(
                                    path
                                )
                            }
                        )
                        .crossfade(true)
                        .build(),
                    contentDescription = libro.titulo,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(1f)
                        .clip(RoundedCornerShape(6.dp))
                )
            } else {
                // Fallback sin portada: Mostrar título sobre fondo de color del estado
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                ) {
                    Text(
                        text = libro.titulo,
                        color = WhereWasIWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.align(Alignment.BottomStart)
                    )
                }
            }

            // Insignia de estado (visible en ambos casos, arriba a la derecha)
            val (iconoEstado, colorEstado) = when (libro.estado.uppercase()) {
                "LEYENDO" -> Icons.Default.PlayArrow to EstadoLeyendo
                "TERMINADO" -> Icons.Default.Check to EstadoTerminado
                "PAUSA" -> Icons.Default.Pause to EstadoPausa
                "ABANDONADO" -> Icons.Default.OutlinedFlag to EstadoAbandonado
                else -> Icons.Default.Schedule to EstadoPendiente
            }

            Box(
                modifier = Modifier
                    .padding(6.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(colorEstado)
                    .align(Alignment.TopEnd),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconoEstado,
                    contentDescription = null,
                    tint = WhereWasIWhite,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = libro.titulo,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = WhereWasIInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = libro.autor ?: "Autor desconocido",
            style = MaterialTheme.typography.labelSmall,
            color = WhereWasIMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun getEstadoOptionColors(estado: EstadoOption): Pair<Color, Color> {
    return when (estado) {
        EstadoOption.LEYENDO -> EstadoLeyendo to EstadoLeyendoBg
        EstadoOption.PENDIENTE -> EstadoPendiente to EstadoPendienteBg
        EstadoOption.TERMINADO -> EstadoTerminado to EstadoTerminadoBg
        EstadoOption.PAUSA -> EstadoPausa to EstadoPausaBg
        EstadoOption.ABANDONADO -> EstadoAbandonado to EstadoAbandonadoBg
    }
}