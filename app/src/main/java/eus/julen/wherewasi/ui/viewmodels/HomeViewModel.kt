package eus.julen.wherewasi.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eus.julen.wherewasi.data.local.entity.Libro
import eus.julen.wherewasi.data.local.relation.NotaConLibro
import eus.julen.wherewasi.data.repository.LibroRepository
import eus.julen.wherewasi.data.repository.NotaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val notaRepository: NotaRepository,
    private val libroRepository: LibroRepository
) : ViewModel() {

    val todosLosLibros: StateFlow<List<Libro>> = libroRepository
        .obtenerTodos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val librosLeyendoUiState: StateFlow<List<Libro>> = todosLosLibros
        .map { libros ->
            libros
                .filter { it.estado.equals("LEYENDO", ignoreCase = true) }
                .sortedByDescending { it.ultimaLectura ?: it.fechaInicio ?: it.creadoEn }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val notasUiState: StateFlow<List<NotaConLibro>> = notaRepository
        .obtenerTodasConLibro()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    fun seleccionarLibroParaLeer(
        libro: Libro,
        tipoProgreso: String = "PAGINAS"
    ) {
        viewModelScope.launch {
            val ahora = System.currentTimeMillis()
            libroRepository.actualizarLibro(
                libro.copy(
                    estado = "LEYENDO",
                    tipoProgreso = tipoProgreso,
                    fechaInicio = libro.fechaInicio ?: ahora,
                    ultimaLectura = ahora
                )
            )
        }
    }

    fun pausarLibro(libro: Libro) {
        viewModelScope.launch {
            libroRepository.actualizarLibro(
                libro.copy(estado = "PAUSA")
            )
        }
    }

    fun incrementarLecturas(item: NotaConLibro) {
        viewModelScope.launch {
            val notaActualizada = item.nota.copy(
                lecturasCount = item.nota.lecturasCount + 1
            )
            notaRepository.actualizarNota(notaActualizada)
        }
    }

    fun alternarFavorito(item: NotaConLibro) {
        viewModelScope.launch {
            val notaActualizada = item.nota.copy(
                favorito = !item.nota.favorito
            )
            notaRepository.actualizarNota(notaActualizada)
        }
    }

    fun registrarSesion(
        libro: Libro,
        nuevoProgreso: Int,
        marcarTerminado: Boolean
    ) {
        viewModelScope.launch {
            val ahora = System.currentTimeMillis()
            val esPorCapitulos = libro.tipoProgreso.equals("CAPITULOS", ignoreCase = true)

            val libroActualizado = if (esPorCapitulos) {
                val total = libro.totalCapitulos ?: 0
                val capituloFinal = when {
                    marcarTerminado && total > 0 -> total
                    total > 0 -> nuevoProgreso.coerceIn(0, total)
                    else -> nuevoProgreso.coerceAtLeast(0)
                }
                libro.copy(
                    capituloActual = capituloFinal,
                    estado = if (marcarTerminado) "TERMINADO" else "LEYENDO",
                    fechaInicio = libro.fechaInicio ?: ahora,
                    fechaFin = if (marcarTerminado) (libro.fechaFin ?: ahora) else null,
                    ultimaLectura = ahora
                )
            } else {
                val total = libro.totalPaginas ?: libro.paginas ?: 0
                val paginaFinal = when {
                    marcarTerminado && total > 0 -> total
                    total > 0 -> nuevoProgreso.coerceIn(0, total)
                    else -> nuevoProgreso.coerceAtLeast(0)
                }
                libro.copy(
                    paginaActual = paginaFinal,
                    estado = if (marcarTerminado) "TERMINADO" else "LEYENDO",
                    fechaInicio = libro.fechaInicio ?: ahora,
                    fechaFin = if (marcarTerminado) (libro.fechaFin ?: ahora) else null,
                    ultimaLectura = ahora
                )
            }

            libroRepository.actualizarLibro(libroActualizado)
        }
    }
}