package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.ambilLaporan
import id.ac.itera.laporkampus.data.ambilRiwayat
import id.ac.itera.laporkampus.data.ambilRiwayat800
import id.ac.itera.laporkampus.data.muatDetail
import id.ac.itera.laporkampus.model.ringkas
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis

fun main() = runBlocking {
    // 1. Berurutan (delay 1000 + 1500)
    val waktuBerurutan = measureTimeMillis {
        val laporan = ambilLaporan(1)
        val riwayat = ambilRiwayat(1)
        println("Berurutan: ${laporan.ringkas()} | riwayat=${riwayat.size}")
    }
    println("Waktu berurutan (1000 + 1500 ms): $waktuBerurutan ms\n")

    // 2. Bersamaan / paralel pakai async + await (delay 1000 || 1500)
    val waktuBersamaan = measureTimeMillis {
        val detail = muatDetail(1)
        println("Bersamaan: ${detail.laporan.ringkas()} | riwayat=${detail.riwayat.size}")
    }
    println("Waktu bersamaan (async/await): $waktuBersamaan ms\n")

    // 3. Contoh jebakan async {}.await() satu baris (delay 1000 + 800)
    val waktuSatuBaris = measureTimeMillis {
        val laporan = async { ambilLaporan(1) }.await()
        val riwayat = async { ambilRiwayat800(1) }.await()
        println("Satu baris: ${laporan.ringkas()} | riwayat=${riwayat.size}")
    }
    println("Waktu async {}.await() satu baris (1000 + 800 ms): $waktuSatuBaris ms")
}