package eus.julen.wherewasi.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import eus.julen.wherewasi.data.local.dao.LibroDao
import eus.julen.wherewasi.data.local.dao.NotaDao
import eus.julen.wherewasi.data.local.entity.Libro
import eus.julen.wherewasi.data.local.entity.Nota
import eus.julen.wherewasi.data.repository.LibroRepository
import eus.julen.wherewasi.data.repository.NotaRepository

@Database(
    entities = [Libro::class, Nota::class],
    version = 1,
    exportSchema = false
)
abstract class WhereWasIDatabase : RoomDatabase() {

    abstract fun libroDao(): LibroDao
    abstract fun notaDao(): NotaDao
    //poner en un futuro perfilDao
    companion object {
        @Volatile
        private var INSTANCE: WhereWasIDatabase? = null

        fun getDatabase(context: Context): WhereWasIDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WhereWasIDatabase::class.java,
                    "where_was_i_database"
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