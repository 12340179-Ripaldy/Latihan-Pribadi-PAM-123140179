package id.ac.itera.laporkampus

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.data.LaporanDto
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.db.LaporKampusDb
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StorageP7Test {

    @Test
    fun simpanDuaKaliLaluExecuteAsList() {
        val driver = DriverFactory(JdbcSqliteDriver.IN_MEMORY).createDriver()
        try {
            val db = LaporKampusDb(driver)
            db.laporanQueries.simpan(1L, "Lampu koridor mati", "GKU 1 Lt.2", "Baru", null)
            db.laporanQueries.simpan(2L, "AC ruang kelas bocor", "Gedung E R201", "Diproses", "Pak Joko")

            val hasil = db.laporanQueries.semua().executeAsList()
            println("HASIL_EXECUTE_AS_LIST=$hasil")

            assertEquals(2, hasil.size)
            assertEquals(2L, hasil[0].id)
            assertEquals("AC ruang kelas bocor", hasil[0].judul)
            assertEquals("Pak Joko", hasil[0].petugas)
            assertEquals(1L, hasil[1].id)
            assertNull(hasil[1].petugas)
        } finally {
            driver.close()
        }
    }

    @Test
    fun sumberOfflineMenjagaCacheSaatServerGagal() = runBlocking {
        val driver = DriverFactory(JdbcSqliteDriver.IN_MEMORY).createDriver()
        try {
            val db = LaporKampusDb(driver)
            var serverAktif = true
            val dataServer = listOf(
                LaporanDto(1, "Proyektor redup", "GKU 2 R102", status = "Baru"),
                LaporanDto(2, "Keran kamar mandi rusak", "Gedung C", status = "Diproses", petugas = "Bu Sari"),
            )
            val sumber = SumberLaporanOffline(
                ambilDariServer = {
                    if (!serverAktif) throw IllegalStateException("Mode pesawat aktif")
                    dataServer
                },
                kirimKeServer = { baru -> LaporanDto(3, baru.judul, baru.lokasi, baru.deskripsi) },
                db = db,
            )

            sumber.segarkan()
            assertEquals(2, sumber.pantauSemua().first().size)

            serverAktif = false
            assertFailsWith<IllegalStateException> { sumber.segarkan() }

            val cacheTetapAda = sumber.pantauSemua().first()
            assertEquals(2, cacheTetapAda.size)
            assertEquals("Keran kamar mandi rusak", cacheTetapAda.first().judul)
        } finally {
            driver.close()
        }
    }

    @Test
    fun urutanSegarkanTerbalikMenghapusCacheSaatGagal() = runBlocking {
        val driver = DriverFactory(JdbcSqliteDriver.IN_MEMORY).createDriver()
        try {
            val db = LaporKampusDb(driver)
            db.laporanQueries.simpan(1L, "Lampu tangga padam", "Gedung D", "Baru", null)
            assertEquals(1, db.laporanQueries.semua().executeAsList().size)

            assertFailsWith<IllegalStateException> {
                db.laporanQueries.hapusSemua()
                throw IllegalStateException("Jaringan terputus setelah hapusSemua")
            }

            assertTrue(db.laporanQueries.semua().executeAsList().isEmpty())
        } finally {
            driver.close()
        }
    }

    @Test
    fun drafTersimpanDipulihkanDanDihapus() {
        val driver = DriverFactory(JdbcSqliteDriver.IN_MEMORY).createDriver()
        try {
            val db = LaporKampusDb(driver)
            db.drafQueries.simpanDraf("Pintu lab macet", "Lab Multimedia")
            val tersimpan = db.drafQueries.ambilDraf().executeAsOneOrNull()
            assertEquals("Pintu lab macet", tersimpan?.judul)
            assertEquals("Lab Multimedia", tersimpan?.lokasi)

            db.drafQueries.hapusDraf()
            assertNull(db.drafQueries.ambilDraf().executeAsOneOrNull())
        } finally {
            driver.close()
        }
    }

    @Test
    fun driverDesktopBerkasMempertahankanDataSetelahBukaUlang() {
        val berkasDb = File.createTempFile("laporkampus-p7-", ".db")
        berkasDb.delete()
        val url = "jdbc:sqlite:${berkasDb.absolutePath}"
        try {
            val driver1 = DriverFactory(url).createDriver()
            try {
                val db1 = LaporKampusDb(driver1)
                db1.laporanQueries.simpan(10L, "WiFi lambat", "Perpustakaan", "Baru", null)
                db1.drafQueries.simpanDraf("Kursi patah", "GKU 1 R305")
            } finally {
                driver1.close()
            }

            val driver2 = DriverFactory(url).createDriver()
            try {
                val db2 = LaporKampusDb(driver2)
                val laporan = db2.laporanQueries.semua().executeAsList()
                val draf = db2.drafQueries.ambilDraf().executeAsOneOrNull()
                assertEquals(1, laporan.size)
                assertEquals("WiFi lambat", laporan.first().judul)
                assertEquals("Kursi patah", draf?.judul)
            } finally {
                driver2.close()
            }
        } finally {
            berkasDb.delete()
            File("${berkasDb.absolutePath}-shm").delete()
            File("${berkasDb.absolutePath}-wal").delete()
        }
    }
}
