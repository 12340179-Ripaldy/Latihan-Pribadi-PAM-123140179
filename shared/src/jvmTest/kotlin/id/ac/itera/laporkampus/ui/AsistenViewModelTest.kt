package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.ai.AsistenGagal
import id.ac.itera.laporkampus.ai.AsistenPalsu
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
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class AsistenViewModelTest {

    @BeforeTest
    fun mulai() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun selesai() {
        Dispatchers.resetMain()
    }

    @Test
    fun stateAwalAdalahKosong() {
        val vm = AsistenViewModel(AsistenPalsu())
        assertIs<AsistenUiState.Kosong>(vm.ui.value)
    }

    @Test
    fun mintaBerhasilMenampilkanSaran() = runTest {
        val vm = AsistenViewModel(AsistenPalsu(jedaMs = 1000L))

        vm.minta("AC di GKU 1 R201 netes terus ke meja dosen, lantainya licin")
        advanceUntilIdle()

        val state = assertIs<AsistenUiState.Saran>(vm.ui.value)
        assertEquals("AC", state.isi.kategori)
        assertEquals("GKU 1", state.isi.gedung)
        assertEquals("Tinggi", state.isi.urgensi)
    }

    @Test
    fun mintaGagalMenampilkanGagal() = runTest {
        val vm = AsistenViewModel(AsistenGagal("kuota habis"))

        vm.minta("AC di GKU 1 R201 netes ke meja")
        advanceUntilIdle()

        assertIs<AsistenUiState.Gagal>(vm.ui.value)
    }
}
