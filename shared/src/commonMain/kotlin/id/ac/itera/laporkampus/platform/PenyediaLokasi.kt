package id.ac.itera.laporkampus.platform

import kotlin.math.pow

data class Koordinat(val lat: Double, val lon: Double)

interface PenyediaLokasi {
    suspend fun sekarang(): Koordinat?
}

fun gedungTerdekat(
    posisi: Koordinat,
    gedung: Map<String, Koordinat>,
): String? = gedung.minByOrNull { (_, g) ->
    (g.lat - posisi.lat).pow(2) + (g.lon - posisi.lon).pow(2)
}?.key
