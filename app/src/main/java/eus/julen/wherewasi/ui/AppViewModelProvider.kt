package eus.julen.wherewasi.ui.viewmodels

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import eus.julen.wherewasi.WhereWasIApplication
import eus.julen.wherewasi.data.WhereWasIDatabase

object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {

        // HomeViewModel
        initializer {
            HomeViewModel(
                libroRepository = WhereWasIDatabase.getLibroRepository(whereWasIApplication()),
                notaRepository = WhereWasIDatabase.getNotaRepository(whereWasIApplication())
            )
        }

        // BibliotecaViewModel
        initializer {
            BibliotecaViewModel(
                libroRepository = WhereWasIDatabase.getLibroRepository(whereWasIApplication())
            )
        }

        // NotasViewModel
        initializer {
            NotasViewModel(
                notaRepository = WhereWasIDatabase.getNotaRepository(whereWasIApplication())
            )
        }

        // AddEditLibroViewModel
        initializer {
            AddEditLibroViewModel(
                savedStateHandle = createSavedStateHandle(),
                libroRepository = WhereWasIDatabase.getLibroRepository(whereWasIApplication())
            )
        }

        // AddEditNotaViewModel
        initializer {
            AddEditNotaViewModel(
                savedStateHandle = createSavedStateHandle(),
                notaRepository = WhereWasIDatabase.getNotaRepository(whereWasIApplication()),
                libroRepository = WhereWasIDatabase.getLibroRepository(whereWasIApplication())
            )
        }

        // FichaLibroViewModel
        initializer {
            FichaLibroViewModel(
                savedStateHandle = createSavedStateHandle(),
                libroRepository = WhereWasIDatabase.getLibroRepository(whereWasIApplication()),
                notaRepository = WhereWasIDatabase.getNotaRepository(whereWasIApplication())
            )
        }
    }
}

fun CreationExtras.whereWasIApplication(): WhereWasIApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WhereWasIApplication)