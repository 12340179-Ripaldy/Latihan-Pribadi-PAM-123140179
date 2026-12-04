package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapNotNull

class SumberLaporanJaringan(
    private val api: LaporanApi,
) : Sumber<Laporan> {

    override suspend fun semua(): List<Laporan> =
        api.semua().map { it.keLaporan() }

    override suspend fun ambil(id: Int): Laporan =
        api.ambil(id).keLaporan()

    override fun pantau(id: Int): Flow<Laporan> = flow {
        emit(ambil(id))
    }

    override suspend fun kirim(baru: Laporan): Laporan =
        api.kirim(
            LaporanBaruDto(
                judul = baru.judul,
                lokasi = baru.lokasi,
                deskripsi = baru.deskripsi,
            )
        ).keLaporan()
}

class SumberLaporanMemori : Sumber<Laporan> {
    override suspend fun semua(): List<Laporan> = PenyimpananLaporan.daftar.value

    override suspend fun ambil(id: Int): Laporan =
        PenyimpananLaporan.daftar.value.first { it.id == id }

    override fun pantau(id: Int): Flow<Laporan> =
        PenyimpananLaporan.pantau(id).mapNotNull { it }

    override suspend fun kirim(baru: Laporan): Laporan {
        PenyimpananLaporan.tambah(baru.judul, baru.lokasi, baru.deskripsi)
        return PenyimpananLaporan.daftar.value.first()
    }
}
