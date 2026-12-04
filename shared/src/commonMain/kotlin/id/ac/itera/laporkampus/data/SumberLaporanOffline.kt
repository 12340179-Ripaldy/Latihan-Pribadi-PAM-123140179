package id.ac.itera.laporkampus.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.db.LaporanEntity
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull

class SumberLaporanOffline(
    private val ambilDariServer: suspend () -> List<LaporanDto>,
    private val kirimKeServer: suspend (LaporanBaruDto) -> LaporanDto,
    private val db: LaporKampusDb,
) : Sumber<Laporan> {

    constructor(api: LaporanApi, db: LaporKampusDb) : this(
        ambilDariServer = { api.semua() },
        kirimKeServer = { api.kirim(it) },
        db = db,
    )

    fun pantauSemua(): Flow<List<Laporan>> =
        db.laporanQueries.semua()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { daftar -> daftar.map { it.keLaporan() } }

    suspend fun segarkan() {
        val dariServer = ambilDariServer()
        db.transaction {
            db.laporanQueries.hapusSemua()
            dariServer.forEach { dto ->
                db.laporanQueries.simpan(
                    id = dto.id.toLong(),
                    judul = dto.judul,
                    lokasi = dto.lokasi,
                    status = dto.status,
                    petugas = dto.petugas,
                )
            }
        }
    }

    override suspend fun semua(): List<Laporan> =
        db.laporanQueries.semua().executeAsList().map { it.keLaporan() }

    override suspend fun ambil(id: Int): Laporan =
        db.laporanQueries.byId(id.toLong()).executeAsOne().keLaporan()

    override fun pantau(id: Int): Flow<Laporan> =
        db.laporanQueries.byId(id.toLong())
            .asFlow()
            .mapToOneOrNull(Dispatchers.Default)
            .mapNotNull { it?.keLaporan() }

    override suspend fun kirim(baru: Laporan): Laporan {
        val tersimpan = kirimKeServer(
            LaporanBaruDto(
                judul = baru.judul,
                lokasi = baru.lokasi,
                deskripsi = baru.deskripsi,
            )
        )
        db.laporanQueries.simpan(
            id = tersimpan.id.toLong(),
            judul = tersimpan.judul,
            lokasi = tersimpan.lokasi,
            status = tersimpan.status,
            petugas = tersimpan.petugas,
        )
        return tersimpan.keLaporan()
    }
}

fun LaporanEntity.keLaporan(): Laporan = Laporan(
    id = id.toInt(),
    judul = judul,
    lokasi = lokasi,
    deskripsi = "",
    urlFoto = null,
    status = when (status) {
        "Diproses" -> StatusLaporan.Diproses(petugas.orEmpty())
        "Selesai" -> StatusLaporan.Selesai(petugas.orEmpty())
        else -> StatusLaporan.Baru
    },
)
