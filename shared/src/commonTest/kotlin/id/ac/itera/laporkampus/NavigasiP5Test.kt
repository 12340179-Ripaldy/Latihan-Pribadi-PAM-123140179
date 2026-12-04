package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.handson.RuteHandson2Detail
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.nav.RuteDetail
import id.ac.itera.laporkampus.nav.TAB_UTAMA
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class NavigasiP5Test {

    @Test
    fun ruteBertipeBisaDiserialisasiDanDideserialisasi() {
        val teks = Json.encodeToString(RuteDetail(7))
        assertEquals(RuteDetail(7), Json.decodeFromString<RuteDetail>(teks))

        val teksHandson = Json.encodeToString(RuteHandson2Detail(2))
        assertEquals(RuteHandson2Detail(2), Json.decodeFromString<RuteHandson2Detail>(teksHandson))
        assertEquals(3, TAB_UTAMA.size)
    }

    @Test
    fun pantauLaporanMengikutiPerubahanStatusDanIdTidakAdaNull() = runBlocking {
        assertNull(PenyimpananLaporan.pantau(999).first())
        PenyimpananLaporan.ubahStatus(1, StatusLaporan.Diproses("Pak Joko"))
        val terbaru = PenyimpananLaporan.pantau(1).first()
        assertNotNull(terbaru)
        assertEquals(StatusLaporan.Diproses("Pak Joko"), terbaru.status)
    }
}
