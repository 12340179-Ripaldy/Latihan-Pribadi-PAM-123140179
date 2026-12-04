package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.data.SumberUji
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class FormLaporanViewModelTest {

    private lateinit var sumber: SumberUji

    @BeforeTest
    fun mulai() {
        sumber = SumberUji()
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun selesai() {
        Dispatchers.resetMain()
    }

    @Test
    fun kirimBerhasilMengosongkanForm() = runTest {
        val vm = FormLaporanViewModel(sumber)
        vm.ubahJudul("AC mati")
        vm.ubahLokasi("GKU 1 R201")

        vm.kirim()
        advanceUntilIdle()

        assertEquals(1, sumber.terkirim.size)
        assertEquals("", vm.uiState.value.judul)
        assertEquals("Laporan terkirim", vm.uiState.value.pesan)
    }

    @Test
    fun kirimGagalMenampilkanPesanDanMenjagaInput() = runTest {
        sumber.gagal = true
        val vm = FormLaporanViewModel(sumber)
        vm.ubahJudul("Kran bocor")
        vm.ubahLokasi("GKU 2 Lt.1")

        vm.kirim()
        advanceUntilIdle()

        assertEquals(0, sumber.terkirim.size)
        assertEquals("Kran bocor", vm.uiState.value.judul)
        assertFalse(vm.uiState.value.sedangMengirim)
        assertNotNull(vm.uiState.value.pesan)
    }
}
