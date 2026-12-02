package eus.julen.wherewasi.ui.screens

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import eus.julen.wherewasi.data.local.entity.Libro
import eus.julen.wherewasi.ui.components.NotaCard
import eus.julen.wherewasi.ui.theme.EstadoAbandonado
import eus.julen.wherewasi.ui.theme.EstadoLeyendo
import eus.julen.wherewasi.ui.theme.EstadoPausa
import eus.julen.wherewasi.ui.theme.EstadoPendiente
import eus.julen.wherewasi.ui.theme.EstadoTerminado
import eus.julen.wherewasi.ui.theme.WhereWasIBlue
import eus.julen.wherewasi.ui.theme.WhereWasIInk
import eus.julen.wherewasi.ui.theme.WhereWasIMuted
import eus.julen.wherewasi.ui.theme.WhereWasIPaper
import eus.julen.wherewasi.ui.theme.WhereWasISage
import eus.julen.wherewasi.ui.theme.WhereWasIWhite
import eus.julen.wherewasi.ui.viewmodels.AppViewModelProvider
import eus.julen.wherewasi.ui.viewmodels.FichaLibroViewModel
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

private val GoldStar = Color(0xFFB38628)
private val GoldBadgeBg = Color(0xFFECE0B8)
private val EmptyStar = Color(0xFFDDD6C8)
private val DangerRed = Color(0xFFC04A3E)
private val FavoritoHeart = Color(0xFF7B4B3A)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FichaLibroScreen(
    modifier: Modifier = Modifier,
    viewModel: FichaLibroViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onBackClick: () -> Unit = {},
    onEditarLibroClick: (Int) -> Unit = {},
    onAddNotaLibroClick: (Int) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val libro = uiState.libro

    var menuExpanded by remember { mutableStateOf(false) }
    var mostrarDialogoBorrar by remember { mutableStateOf(false) }
    var mostrarSelectorValoracion by remember { mutableStateOf(false) }
    var mostrarEditorResena by remember { mutableStateOf(false) }
    var sinopsisExpandida by remember { mutableStateOf(false) }

    if (uiState.isLoading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(WhereWasIPaper),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = WhereWasIBlue)
        }
        return
    }

    if (libro == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(WhereWasIPaper),
            contentAlignment = Alignment.Center
        ) {
            Text("No se ha encontrado el libro", color = WhereWasIMuted)
        }
        return
    }

    val esTerminado = libro.estado.equals("TERMINADO", ignoreCase = true)
    val estrellasActuales = libro.valoracion?.let { it / 2f }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WhereWasIPaper)
    ) {
        // --- BARRA SUPERIOR ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = WhereWasIInk
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.alternarFavoritoLibro() }) {
                    Icon(
                        imageVector = if (libro.favorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (libro.favorito) FavoritoHeart else WhereWasIMuted
                    )
                }

                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = "Más opciones",
                            tint = WhereWasIInk
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = WhereWasIWhite,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Editar", color = WhereWasIInk, fontWeight = FontWeight.Medium) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = null,
                                    tint = WhereWasIInk,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onEditarLibroClick(libro.id)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Borrar", color = DangerRed, fontWeight = FontWeight.Medium) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = null,
                                    tint = DangerRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                mostrarDialogoBorrar = true
                            }
                        )
                    }
                }
            }
        }

        // --- CONTENIDO DESPLAZABLE ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. CABECERA DEL LIBRO (Portada + Título + Chips + Valoración)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                PortadaConEstado(libro = libro)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = libro.titulo,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        lineHeight = 25.sp,
                        color = WhereWasIInk
                    )

                    libro.autor?.takeIf { it.isNotBlank() }?.let { autor ->
                        Text(
                            text = autor,
                            fontSize = 14.sp,
                            color = WhereWasIMuted
                        )
                    }

                    // Píldoras de metadatos (Género, Idioma, Páginas)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        libro.genero?.takeIf { it.isNotBlank() }?.let { genero ->
                            MetadataPill(texto = genero)
                        }
                        libro.idioma?.takeIf { it.isNotBlank() }?.let { idioma ->
                            MetadataPill(texto = idioma)
                        }
                        val totalPags = libro.totalPaginas ?: libro.paginas ?: 0
                        if (totalPags > 0) {
                            val pagsFormateadas = NumberFormat.getIntegerInstance(Locale("es", "ES")).format(totalPags)
                            MetadataPill(texto = "$pagsFormateadas págs.")
                        }
                    }

                    // Píldora de valoración (visible en libros terminados o si ya tiene valoración)
                    if (esTerminado || estrellasActuales != null) {
                        RatingBadgePill(
                            estrellas = estrellasActuales,
                            onClick = { mostrarSelectorValoracion = true }
                        )
                    }
                }
            }

            // 2. BARRA DE PROGRESO
            val (textoProgreso, porcentaje, ratio) = calcularDetalleProgreso(libro)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = textoProgreso,
                        fontSize = 13.sp,
                        color = WhereWasIMuted
                    )
                    Text(
                        text = "$porcentaje%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = WhereWasIInk
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(WhereWasIWhite)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(WhereWasIBlue)
                    )
                }
            }

            // 3. TARJETA DE SINOPSIS
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = WhereWasIWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SINOPSIS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = WhereWasIMuted
                    )

                    val sinopsisTexto = libro.sinopsis?.takeIf { it.isNotBlank() }
                        ?: "Este libro aún no tiene sinopsis."

                    Text(
                        text = sinopsisTexto,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = if (libro.sinopsis.isNullOrBlank()) WhereWasIMuted else WhereWasIInk,
                        maxLines = if (sinopsisExpandida) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!libro.sinopsis.isNullOrBlank() && libro.sinopsis.length > 130) {
                        Text(
                            text = if (sinopsisExpandida) "Leer menos" else "Leer más",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = WhereWasIBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { sinopsisExpandida = !sinopsisExpandida }
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }

            // 4. SECCIÓN DE RESEÑA (Solo si el libro está TERMINADO)
            if (esTerminado) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "RESEÑA",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = WhereWasIMuted,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { mostrarEditorResena = true },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = WhereWasIWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                    ) {
                        Text(
                            text = libro.resena?.takeIf { it.isNotBlank() } ?: "Escribir una reseña",
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = if (libro.resena.isNullOrBlank()) WhereWasIMuted else WhereWasIInk,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                    }
                }
            }

            // 5. TARJETA DE FECHAS (3 columnas si Terminado, 2 columnas si Leyendo/En curso)
            FechasResumenCard(libro = libro)

            // 6. NOTAS DE ESTE LIBRO
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "NOTAS DE ESTE LIBRO",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = WhereWasIMuted,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                DashedEscribirNotaCard(
                    onClick = { onAddNotaLibroClick(libro.id) }
                )

                uiState.notas.forEach { notaItem ->
                    NotaCard(
                        notaConLibro = notaItem,
                        onTickClick = { viewModel.incrementarLecturasNota(notaItem) },
                        onFavoritoClick = { viewModel.alternarFavoritoNota(notaItem) }
                    )
                }
            }
        }
    }

    // --- BOTTOM SHEET: SELECTOR DE VALORACIÓN (MEDIAS ESTRELLAS) ---
    if (mostrarSelectorValoracion) {
        ValoracionBottomSheet(
            valoracionInicial = estrellasActuales,
            onDismiss = { mostrarSelectorValoracion = false },
            onValoracionChanged = { nuevaNota ->
                viewModel.actualizarValoracion(nuevaNota)
            },
            onQuitarValoracion = {
                viewModel.actualizarValoracion(null)
                mostrarSelectorValoracion = false
            }
        )
    }

    // --- DIÁLOGO PARA ESCRIBIR / EDITAR RESEÑA ---
    if (mostrarEditorResena) {
        var textoResena by remember(libro.resena) { mutableStateOf(libro.resena ?: "") }
        AlertDialog(
            onDismissRequest = { mostrarEditorResena = false },
            containerColor = WhereWasIWhite,
            title = {
                Text(
                    text = "Tu reseña",
                    fontWeight = FontWeight.Bold,
                    color = WhereWasIInk
                )
            },
            text = {
                OutlinedTextField(
                    value = textoResena,
                    onValueChange = { textoResena = it },
                    placeholder = { Text("¿Qué te ha parecido este libro?") },
                    minLines = 4,
                    maxLines = 8,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WhereWasIBlue,
                        unfocusedBorderColor = WhereWasIMuted.copy(alpha = 0.4f),
                        focusedContainerColor = WhereWasIPaper.copy(alpha = 0.4f),
                        unfocusedContainerColor = WhereWasIPaper.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.guardarResena(textoResena)
                        mostrarEditorResena = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhereWasIBlue)
                ) {
                    Text("Guardar", color = WhereWasIWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarEditorResena = false }) {
                    Text("Cancelar", color = WhereWasIMuted)
                }
            }
        )
    }

    // --- DIÁLOGO DE CONFIRMACIÓN DE BORRADO ---
    if (mostrarDialogoBorrar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoBorrar = false },
            containerColor = WhereWasIWhite,
            title = {
                Text(
                    text = "Borrar libro",
                    fontWeight = FontWeight.Bold,
                    color = WhereWasIInk
                )
            },
            text = {
                Text(
                    text = "¿Seguro que quieres eliminar \"${libro.titulo}\" y todas sus notas? Esta acción no se puede deshacer.",
                    color = WhereWasIInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoBorrar = false
                        viewModel.borrarLibro(onDeleted = onBackClick)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Borrar", color = WhereWasIWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoBorrar = false }) {
                    Text("Cancelar", color = WhereWasIMuted)
                }
            }
        )
    }
}

@Composable
private fun PortadaConEstado(libro: Libro) {
    val (etiquetaEstado, iconoEstado, colorPill) = getEstadoVisualInfo(libro.estado)

    Box(
        modifier = Modifier
            .width(114.dp)
            .aspectRatio(0.68f)
            .clip(RoundedCornerShape(10.dp))
            .background(WhereWasIBlue)
    ) {
        val portada = libro.portadaUri
        if (!portada.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(
                        if (portada.startsWith("content://")) Uri.parse(portada) else File(portada)
                    )
                    .crossfade(true)
                    .build(),
                contentDescription = libro.titulo,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = libro.titulo,
                color = WhereWasIWhite,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            )
        }

        // Insignia de estado superpuesta arriba a la izquierda
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(CircleShape)
                .background(colorPill.copy(alpha = 0.92f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = iconoEstado,
                contentDescription = null,
                tint = WhereWasIWhite,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = etiquetaEstado,
                color = WhereWasIWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun MetadataPill(texto: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(WhereWasIWhite)
            .border(1.dp, WhereWasISage.copy(alpha = 0.6f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = texto,
            fontSize = 12.sp,
            color = WhereWasIMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RatingBadgePill(
    estrellas: Float?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(GoldBadgeBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = GoldStar,
            modifier = Modifier.size(16.dp)
        )

        if (estrellas != null) {
            val textoNota = String.format(Locale("es", "ES"), "%.1f", estrellas)
            Text(
                text = textoNota,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = WhereWasIInk
            )
            Text(
                text = "|",
                fontSize = 13.sp,
                color = WhereWasIMuted.copy(alpha = 0.6f)
            )
            Text(
                text = obtenerTextoValoracion(estrellas),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = WhereWasIInk
            )
        } else {
            Text(
                text = "Valorar libro",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = WhereWasIInk
            )
        }
    }
}

@Composable
private fun FechasResumenCard(libro: Libro) {
    val esTerminado = libro.estado.equals("TERMINADO", ignoreCase = true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WhereWasIWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        if (esTerminado) {
            val inicio = libro.fechaInicio ?: libro.creadoEn
            val fin = libro.fechaFin ?: System.currentTimeMillis()
            val diasDuracion = TimeUnit.MILLISECONDS.toDays((fin - inicio).coerceAtLeast(0L)).coerceAtLeast(1L)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(vertical = 14.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ColumnaFechaItem(
                    etiqueta = "INICIO",
                    valor = formatearFechaCorta(inicio),
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(color = WhereWasISage.copy(alpha = 0.5f))
                ColumnaFechaItem(
                    etiqueta = "FIN",
                    valor = formatearFechaCorta(fin),
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(color = WhereWasISage.copy(alpha = 0.5f))
                ColumnaFechaItem(
                    etiqueta = "DURACIÓN",
                    valor = if (diasDuracion == 1L) "1 día" else "$diasDuracion días",
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            val inicio = libro.fechaInicio ?: libro.creadoEn
            val ultima = libro.ultimaLectura ?: inicio

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(vertical = 14.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ColumnaFechaItem(
                    etiqueta = "INICIO",
                    valor = formatearFechaCorta(inicio),
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(color = WhereWasISage.copy(alpha = 0.5f))
                ColumnaFechaItem(
                    etiqueta = "ÚLTIMA SESIÓN",
                    valor = formatearFechaCorta(ultima),
                    subtitulo = formatearTiempoRelativo(ultima),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ColumnaFechaItem(
    etiqueta: String,
    valor: String,
    modifier: Modifier = Modifier,
    subtitulo: String? = null
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = etiqueta,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = WhereWasIMuted
        )
        Text(
            text = valor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = WhereWasIInk
        )
        if (subtitulo != null) {
            Text(
                text = subtitulo,
                fontSize = 11.sp,
                color = WhereWasIMuted
            )
        }
    }
}

@Composable
private fun DashedEscribirNotaCard(onClick: () -> Unit) {
    val dashColor = WhereWasIMuted.copy(alpha = 0.45f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = dashColor,
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = null,
                tint = WhereWasIBlue,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Escribir una nota",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = WhereWasIBlue
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ValoracionBottomSheet(
    valoracionInicial: Float?,
    onDismiss: () -> Unit,
    onValoracionChanged: (Float?) -> Unit,
    onQuitarValoracion: () -> Unit
) {
    var ratingActual by remember(valoracionInicial) {
        mutableFloatStateOf(valoracionInicial ?: 0f)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = WhereWasIWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "TU VALORACIÓN",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = WhereWasIMuted
            )

            Text(
                text = String.format(Locale("es", "ES"), "%.1f", ratingActual),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = WhereWasIInk
            )

            SelectorValoracionEstrellas(
                valoracion = ratingActual,
                onValoracionChange = { nueva ->
                    ratingActual = nueva
                    onValoracionChanged(if (nueva <= 0f) null else nueva)
                },
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Text(
                text = if (ratingActual > 0f) obtenerTextoValoracion(ratingActual) else "Sin valorar",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (ratingActual > 0f) GoldStar else WhereWasIMuted
            )

            Text(
                text = "Desliza el dedo o pulsa varias veces para ajustar",
                fontSize = 12.sp,
                color = WhereWasIMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            TextButton(
                onClick = {
                    ratingActual = 0f
                    onQuitarValoracion()
                }
            ) {
                Text(
                    text = "Quitar valoración",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DangerRed
                )
            }
        }
    }
}

@Composable
fun SelectorValoracionEstrellas(
    valoracion: Float,
    onValoracionChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var anchoTotalPx by remember { mutableFloatStateOf(0f) }
    val valoracionActual by rememberUpdatedState(valoracion)
    val onChangeActual by rememberUpdatedState(onValoracionChange)

    fun calcularValoracionPorArrastre(posX: Float): Float {
        if (anchoTotalPx <= 0f) return 0f
        val proporcion = (posX / anchoTotalPx).coerceIn(0f, 1f)
        return ((proporcion * 10f).roundToInt() / 2f).coerceIn(0f, 5f)
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .onSizeChanged { anchoTotalPx = it.width.toFloat() }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val nueva = calcularValoracionPorArrastre(change.position.x)
                    if (nueva != valoracionActual) {
                        onChangeActual(nueva)
                    }
                }
            }
    ) {
        for (i in 1..5) {
            val estadoEstrella = when {
                valoracionActual >= i -> 1f
                valoracionActual >= i - 0.5f -> 0.5f
                else -> 0f
            }

            Box(
                modifier = Modifier.pointerInput(i) {
                    detectTapGestures {
                        val nuevaValoracion = when (valoracionActual) {
                            i.toFloat() -> i - 0.5f        // 2.º toque: media estrella
                            i - 0.5f -> (i - 1).toFloat()  // 3.º toque: vacía esa estrella (en la 1.ª pasa a 0.0)
                            else -> i.toFloat()            // 1.º toque: estrella entera
                        }
                        onChangeActual(nuevaValoracion)
                    }
                }
            ) {
                EstrellaMediaInteractiva(llenado = estadoEstrella)
            }
        }
    }
}

@Composable
private fun EstrellaMediaInteractiva(llenado: Float) {
    Box(modifier = Modifier.size(38.dp)) {
        // 1. Base siempre visible: estrella completa en gris
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = EmptyStar,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Superposición dorada sin deformar ni encoger el icono
        when {
            llenado >= 1f -> {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = GoldStar,
                    modifier = Modifier.fillMaxSize()
                )
            }
            llenado >= 0.5f -> {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.StarHalf,
                    contentDescription = null,
                    tint = GoldStar,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

private fun obtenerTextoValoracion(estrellas: Float): String {
    return when {
        estrellas <= 0f -> "Sin valorar"
        estrellas <= 0.5f -> "Megamierdón"
        estrellas <= 1.0f -> "Mierdón"
        estrellas <= 1.5f -> "Pochete"
        estrellas <= 2.0f -> "Malillo"
        estrellas <= 2.5f -> "Meh"
        estrellas <= 3.0f -> "Bien"
        estrellas <= 3.5f -> "Bueno"
        estrellas <= 4.0f -> "Muy bueno"
        estrellas <= 4.5f -> "Lo cambia todo"
        else -> "Masterpiece"
    }
}

private fun getEstadoVisualInfo(estado: String): Triple<String, ImageVector, Color> {
    return when (estado.uppercase()) {
        "TERMINADO" -> Triple("Terminado", Icons.Default.Check, EstadoTerminado)
        "LEYENDO" -> Triple("Leyendo", Icons.Default.PlayArrow, EstadoLeyendo)
        "PAUSA" -> Triple("En Pausa", Icons.Default.Pause, EstadoPausa)
        "ABANDONADO" -> Triple("Abandonado", Icons.Default.Close, EstadoAbandonado)
        else -> Triple("Pendiente", Icons.Default.Schedule, EstadoPendiente)
    }
}

private fun calcularDetalleProgreso(libro: Libro): Triple<String, Int, Float> {
    return if (libro.tipoProgreso.equals("CAPITULOS", ignoreCase = true)) {
        val total = libro.totalCapitulos ?: 0
        val actual = libro.capituloActual
        val ratio = if (total > 0) (actual.toFloat() / total).coerceIn(0f, 1f) else 0f
        val porcentaje = (ratio * 100).toInt()
        val texto = if (total > 0) "$actual capítulos leídos de $total" else "$actual capítulos leídos"
        Triple(texto, porcentaje, ratio)
    } else {
        val total = libro.totalPaginas ?: libro.paginas ?: 0
        val actual = libro.paginaActual
        val ratio = if (total > 0) (actual.toFloat() / total).coerceIn(0f, 1f) else 0f
        val porcentaje = (ratio * 100).toInt()
        val texto = if (total > 0) "$actual páginas leídas de $total" else "$actual páginas leídas"
        Triple(texto, porcentaje, ratio)
    }
}

private fun formatearFechaCorta(millis: Long): String {
    return try {
        val sdf = SimpleDateFormat("d MMM yyyy", Locale("es", "ES"))
        sdf.format(Date(millis)).replace(".", "")
    } catch (e: Exception) {
        ""
    }
}

private fun formatearTiempoRelativo(timestampMillis: Long): String {
    val diff = System.currentTimeMillis() - timestampMillis
    val dias = TimeUnit.MILLISECONDS.toDays(diff)
    return when {
        dias <= 0L -> "hoy"
        dias == 1L -> "ayer"
        else -> "hace $dias días"
    }
}