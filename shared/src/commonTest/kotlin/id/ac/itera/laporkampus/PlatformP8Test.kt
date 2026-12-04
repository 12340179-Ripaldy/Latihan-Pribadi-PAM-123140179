package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.platform.Koordinat
import id.ac.itera.laporkampus.platform.PemberitahuPalsu
import id.ac.itera.laporkampus.platform.gedungTerdekat
import kotlin.test.Test
import kotlin.test.assertEquals

class PlatformP8Test {

    @Test
    fun gedungTerdekatDenganEmpatGedungMemilihTerdekat() {
        val gedungItera = mapOf(
            "GKU 1" to Koordinat(-5.3582, 105.3148),
            "GKU 2" to Koordinat(-5.3596, 105.3132),
            "Gedung E" to Koordinat(-5.3605, 105.3155),
            "Perpustakaan" to Koordinat(-5.3578, 105.3152),
        )
        val posisiPengguna = Koordinat(-5.3579, 105.3151)

        val hasil = gedungTerdekat(posisiPengguna, gedungItera)
        assertEquals("Perpustakaan", hasil)
    }

    @Test
    fun pemberitahuPalsuMenyimpanSemuaPesanKeMutableList() {
        val palsu = PemberitahuPalsu()

        palsu.tampilkan("Laporan #7", "Diproses oleh Pak Joko")
        palsu.tampilkan("Laporan #8", "Selesai diperbaiki")

        assertEquals(2, palsu.pesanTerkirim.size)
        assertEquals("Laporan #7: Diproses oleh Pak Joko", palsu.pesanTerkirim[0])
        assertEquals("Laporan #8: Selesai diperbaiki", palsu.pesanTerkirim[1])
    }
}
