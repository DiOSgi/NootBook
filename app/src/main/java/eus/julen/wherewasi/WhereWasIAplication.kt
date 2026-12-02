package eus.julen.wherewasi

import android.app.Application
import eus.julen.wherewasi.data.WhereWasIDatabase
import eus.julen.wherewasi.data.repository.LibroRepository
import eus.julen.wherewasi.data.repository.NotaRepository

class WhereWasIApplication : Application() {

    // Instancia única de la base de datos
    private val database by lazy { WhereWasIDatabase.getDatabase(this) }

    // Repositorios accesibles desde cualquier parte de la app
    val libroRepository by lazy { LibroRepository(database.libroDao()) }
    val notaRepository by lazy { NotaRepository(database.notaDao()) }
}