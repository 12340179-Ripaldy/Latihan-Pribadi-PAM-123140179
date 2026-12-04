package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class SumberUji : Sumber<Laporan> {
    val terkirim: MutableList<Laporan> = mutableListOf()
    var gagal: Boolean = false

    override suspend fun semua(): List<Laporan> {
        if (gagal) error("internet kampus mati")
        return terkirim.toList()
    }

    override suspend fun ambil(id: Int): Laporan =
        terkirim.first { it.id == id }

    override fun pantau(id: Int): Flow<Laporan> =
        flowOf(terkirim.first { it.id == id })

    override suspend fun kirim(baru: Laporan): Laporan {
        if (gagal) error("internet kampus mati")
        val hasil = baru.copy(id = terkirim.size + 1)
        terkirim += hasil
        return hasil
    }
}
