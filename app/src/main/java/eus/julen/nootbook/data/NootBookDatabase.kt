package eus.julen.nootbook.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import eus.julen.nootbook.data.local.dao.LibroDao
import eus.julen.nootbook.data.local.dao.NotaDao
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.entity.Nota
import eus.julen.nootbook.data.repository.LibroRepository
import eus.julen.nootbook.data.repository.NotaRepository

@Database(
    entities = [Libro::class, Nota::class],
    version = 1,
    exportSchema = false
)
abstract class NootBookDatabase : RoomDatabase() {

    abstract fun libroDao(): LibroDao
    abstract fun notaDao(): NotaDao
    //poner en un futuro perfilDao
    companion object {
        @Volatile
        private var INSTANCE: NootBookDatabase? = null

        fun getDatabase(context: Context): NootBookDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NootBookDatabase::class.java,
                    "nootbook_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()

                INSTANCE = instance
                instance
            }
        }

        fun getLibroRepository(context: Context): LibroRepository {
            val database = getDatabase(context)
            return LibroRepository(database.libroDao())
        }

        fun getNotaRepository(context: Context): NotaRepository {
            val database = getDatabase(context)
            return NotaRepository(database.notaDao())
        }
    }
}