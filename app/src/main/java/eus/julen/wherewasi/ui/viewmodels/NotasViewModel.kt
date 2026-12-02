package eus.julen.wherewasi.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eus.julen.wherewasi.data.local.relation.NotaConLibro
import eus.julen.wherewasi.data.repository.NotaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotasUiState(
    val busquedaQuery: String = "",
    val filtrosState: FiltrosNotasState = FiltrosNotasState(),
    val mostrarBottomSheetFiltros: Boolean = false,
    val listaNotas: List<NotaConLibro> = emptyList(),
    val notaAleatoria: NotaConLibro? = null
)

class NotasViewModel(
    private val notaRepository: NotaRepository
) : ViewModel() {

    private val _busquedaQuery = MutableStateFlow("")
    private val _filtrosState = MutableStateFlow(FiltrosNotasState())
    private val _mostrarBottomSheetFiltros = MutableStateFlow(false)

    val uiState: StateFlow<NotasUiState> = combine(
        notaRepository.obtenerTodasConLibro(), // Adaptado a tu NotaRepository
        _busquedaQuery,
        _filtrosState,
        _mostrarBottomSheetFiltros
    ) { notas, query, filtros, mostrarFiltros ->
        val notasFiltradas = notas.filter { item ->
            // 1. Buscador
            val coincideBusqueda = query.isBlank() ||
                    item.nota.contenido.contains(query, ignoreCase = true) ||
                    item.libro.titulo.contains(query, ignoreCase = true) ||
                    (item.libro.autor?.contains(query, ignoreCase = true) == true)

            // 2. Tipo de Nota
            val coincideTipo = filtros.tiposSeleccionados.isEmpty() ||
                    filtros.tiposSeleccionados.any {
                        it.name.equals(item.nota.tipo, ignoreCase = true) ||
                                it.label.equals(item.nota.tipo, ignoreCase = true)
                    }

            // 3. Libro
            val coincideLibro = filtros.libroIdSeleccionado == null ||
                    item.libro.id == filtros.libroIdSeleccionado

            // 4. Capítulo
            val coincideCapitulo = filtros.capituloSeleccionado == null ||
                    item.nota.capitulo?.toString() == filtros.capituloSeleccionado

            // 5. Veces leída
            val coincideVecesLeida = when (filtros.vecesLeidaSeleccionada) {
                VecesLeidaOption.NUNCA -> item.nota.lecturasCount == 0
                VecesLeidaOption.UNA_O_MAS -> item.nota.lecturasCount >= 1
                VecesLeidaOption.TRES_O_MAS -> item.nota.lecturasCount >= 3
                null -> true
            }

            // 6. Solo Favoritas
            val coincideFavorito = !filtros.soloFavoritas || item.nota.favorito

            coincideBusqueda && coincideTipo && coincideLibro && coincideCapitulo && coincideVecesLeida && coincideFavorito
        }.sortedWith { a, b ->
            when (filtros.ordenSeleccionado) {
                OrdenNotasOption.MAS_RECIENTES -> b.nota.creadoEn.compareTo(a.nota.creadoEn)
                OrdenNotasOption.MAS_ANTIGUAS -> a.nota.creadoEn.compareTo(b.nota.creadoEn)
                OrdenNotasOption.MAS_LEIDAS -> b.nota.lecturasCount.compareTo(a.nota.lecturasCount)
                OrdenNotasOption.MENOS_LEIDAS -> a.nota.lecturasCount.compareTo(b.nota.lecturasCount)
                OrdenNotasOption.LIBRO_Y_CAPITULO -> {
                    val compLibro = a.libro.titulo.compareTo(b.libro.titulo, ignoreCase = true)
                    if (compLibro != 0) compLibro else (a.nota.capitulo ?: 0).compareTo(b.nota.capitulo ?: 0)
                }
            }
        }

        NotasUiState(
            busquedaQuery = query,
            filtrosState = filtros,
            mostrarBottomSheetFiltros = mostrarFiltros,
            listaNotas = notasFiltradas
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NotasUiState()
    )

    fun onBusquedaChanged(query: String) {
        _busquedaQuery.value = query
    }

    fun toggleMostrarFiltros(mostrar: Boolean) {
        _mostrarBottomSheetFiltros.value = mostrar
    }

    fun aplicarFiltros(nuevosFiltros: FiltrosNotasState) {
        _filtrosState.value = nuevosFiltros
    }

    fun restablecerFiltros() {
        _filtrosState.value = FiltrosNotasState()
    }

    fun onFavoritasClick() {
        val actual = _filtrosState.value
        _filtrosState.value = actual.copy(soloFavoritas = !actual.soloFavoritas)
    }

    fun alternarFavorito(notaConLibro: NotaConLibro) {
        viewModelScope.launch {
            val notaActualizada = notaConLibro.nota.copy(
                favorito = !notaConLibro.nota.favorito
            )
            notaRepository.actualizarNota(notaActualizada) // Adaptado a tu NotaRepository
        }
    }

    fun incrementarLecturas(notaConLibro: NotaConLibro) {
        viewModelScope.launch {
            val notaActualizada = notaConLibro.nota.copy(
                lecturasCount = notaConLibro.nota.lecturasCount + 1
            )
            notaRepository.actualizarNota(notaActualizada) // Adaptado a tu NotaRepository
        }
    }

    fun obtenerNotaAleatoria(): NotaConLibro? {
        val listaActual = uiState.value.listaNotas
        return if (listaActual.isNotEmpty()) listaActual.random() else null
    }
}