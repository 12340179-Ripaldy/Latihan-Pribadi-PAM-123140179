package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.SumberLaporanPalsu
import id.ac.itera.laporkampus.model.label
import id.ac.itera.laporkampus.model.ringkas
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis

fun main() = runBlocking {
    // 1. Panggil aliran.collect {} dua kali berturut-turut
    val aliran = SumberLaporanPalsu.pantauStatus(7)
    val totalWaktu = measureTimeMillis {
        println("=== Collect ke-1 ===")
        aliran.collect { println("Collect 1: ${it.label()}") }

        println("=== Collect ke-2 ===")
        aliran.collect { println("Collect 2: ${it.label()}") }
    }
    println("Total waktu 2x collect: $totalWaktu ms\n")

    // 2. Urutan map dulu baru filter (sudah diperbaiki agar cocok dengan String)
    println("=== Operator map lalu filter ===")
    aliran
        .map { it.label() }
        .filter { it != "Baru" }
        .collect { println("Terfilter: $it") }

    // 3. Uji SumberLaporanPalsu.pantau dengan copy(status = ...)
    println("\n=== Pantau Laporan Lengkap ===")
    SumberLaporanPalsu.pantau(7).collect { laporan ->
        println(laporan.ringkas())
    }
}