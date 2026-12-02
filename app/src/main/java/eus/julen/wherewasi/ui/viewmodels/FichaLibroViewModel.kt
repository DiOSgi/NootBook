package eus.julen.wherewasi.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eus.julen.wherewasi.data.local.entity.Libro
import eus.julen.wherewasi.data.local.relation.NotaConLibro
import eus.julen.wherewasi.data.repository.LibroRepository
import eus.julen.wherewasi.data.repository.NotaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class FichaLibroUiState(
    val libro: Libro? = null,
    val notas: List<NotaConLibro> = emptyList(),
    val isLoading: Boolean = true
)

class FichaLibroViewModel(
    savedStateHandle: SavedStateHandle,
    private val libroRepository: LibroRepository,
    private val notaRepository: NotaRepository
) : ViewModel() {

    private val libroId: Int = checkNotNull(savedStateHandle["libroId"])

    val uiState: StateFlow<FichaLibroUiState> = combine(
        libroRepository.obtenerTodos(),
        notaRepository.obtenerTodasConLibro()
    ) { libros, todasLasNotas ->
        val libroActual = libros.find { it.id == libroId }
        val notasDelLibro = todasLasNotas.filter { it.libro.id == libroId }
        FichaLibroUiState(
            libro = libroActual,
            notas = notasDelLibro,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = FichaLibroUiState()
    )

    fun alternarFavoritoLibro() {
        val libro = uiState.value.libro ?: return
        viewModelScope.launch {
            libroRepository.actualizarLibro(
                libro.copy(favorito = !libro.favorito)
            )
        }
    }

    /**
     * Recibe estrellas de 0.5f a 5.0f (o null para quitar valoración)
     * y las almacena como Int (1..10) en Libro.valoracion.
     */
    fun actualizarValoracion(estrellas: Float?) {
        val libro = uiState.value.libro ?: return
        val valorEntero = if (estrellas == null || estrellas <= 0f) {
            null
        } else {
            (estrellas * 2f).roundToInt().coerceIn(1, 10)
        }
        viewModelScope.launch {
            libroRepository.actualizarLibro(
                libro.copy(valoracion = valorEntero)
            )
        }
    }

    fun guardarResena(nuevaResena: String) {
        val libro = uiState.value.libro ?: return
        viewModelScope.launch {
            libroRepository.actualizarLibro(
                libro.copy(resena = nuevaResena.trim().ifEmpty { null })
            )
        }
    }

    fun borrarLibro(onDeleted: () -> Unit) {
        val libro = uiState.value.libro ?: return
        viewModelScope.launch {
            libroRepository.eliminarLibro(libro)
            onDeleted()
        }
    }

    fun incrementarLecturasNota(item: NotaConLibro) {
        viewModelScope.launch {
            notaRepository.actualizarNota(
                item.nota.copy(lecturasCount = item.nota.lecturasCount + 1)
            )
        }
    }

    fun alternarFavoritoNota(item: NotaConLibro) {
        viewModelScope.launch {
            notaRepository.actualizarNota(
                item.nota.copy(favorito = !item.nota.favorito)
            )
        }
    }
}