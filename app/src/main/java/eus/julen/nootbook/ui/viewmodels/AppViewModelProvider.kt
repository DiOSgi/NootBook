package eus.julen.nootbook.ui.viewmodels

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import eus.julen.nootbook.NootBookApplication
import eus.julen.nootbook.data.NootBookDatabase

object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {

        // HomeViewModel
        initializer {
            HomeViewModel(
                libroRepository = NootBookDatabase.getLibroRepository(NootBookApplication()),
                notaRepository = NootBookDatabase.getNotaRepository(NootBookApplication())
            )
        }

        // BibliotecaViewModel
        initializer {
            BibliotecaViewModel(
                libroRepository = NootBookDatabase.getLibroRepository(NootBookApplication())
            )
        }

        // NotasViewModel
        initializer {
            NotasViewModel(
                notaRepository = NootBookDatabase.getNotaRepository(NootBookApplication())
            )
        }

        // AddEditLibroViewModel
        initializer {
            AddEditLibroViewModel(
                savedStateHandle = createSavedStateHandle(),
                libroRepository = NootBookDatabase.getLibroRepository(NootBookApplication())
            )
        }

        // AddEditNotaViewModel
        initializer {
            AddEditNotaViewModel(
                savedStateHandle = createSavedStateHandle(),
                notaRepository = NootBookDatabase.getNotaRepository(NootBookApplication()),
                libroRepository = NootBookDatabase.getLibroRepository(NootBookApplication())
            )
        }

        // FichaLibroViewModel
        initializer {
            FichaLibroViewModel(
                savedStateHandle = createSavedStateHandle(),
                libroRepository = NootBookDatabase.getLibroRepository(NootBookApplication()),
                notaRepository = NootBookDatabase.getNotaRepository(NootBookApplication())
            )
        }
    }
}

fun CreationExtras.NootBookApplication(): NootBookApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as NootBookApplication)