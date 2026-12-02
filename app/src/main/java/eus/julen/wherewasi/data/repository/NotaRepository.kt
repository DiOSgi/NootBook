package eus.julen.wherewasi.data.repository

import eus.julen.wherewasi.data.local.dao.NotaDao
import eus.julen.wherewasi.data.local.entity.Nota
import eus.julen.wherewasi.data.local.relation.NotaConLibro
import kotlinx.coroutines.flow.Flow

class NotaRepository(
    private val notaDao: NotaDao
) {

    fun obtenerTodasConLibro(): Flow<List<NotaConLibro>> {
        return notaDao.obtenerTodasConLibro()
    }

    fun obtenerPorLibro(libroId: Int): Flow<List<Nota>> {
        return notaDao.obtenerPorLibro(libroId)
    }

    fun obtenerTodas(): Flow<List<Nota>> {
        return notaDao.obtenerTodas()
    }

    suspend fun obtenerPorId(id: Int): Nota? {
        return notaDao.obtenerPorId(id)
    }

    suspend fun insertarNota(nota: Nota): Long {
        return notaDao.insertar(nota)
    }

    suspend fun actualizarNota(nota: Nota) {
        notaDao.actualizar(nota)
    }

    suspend fun eliminarNota(nota: Nota) {
        notaDao.eliminar(nota)
    }
}