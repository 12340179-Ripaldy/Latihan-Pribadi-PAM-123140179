package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class DetailViewModel(
    private val id: Int,
    sumber: Flow<Laporan?> = PenyimpananLaporan.pantau(id),
) : ViewModel() {

    val uiState: StateFlow<DetailUiState> = sumber
        .map { laporan ->
            if (laporan != null) DetailUiState.Berhasil(laporan)
            else DetailUiState.TidakDitemukan
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState.Memuat,
        )

    fun ubahStatus(statusBaru: StatusLaporan) {
        PenyimpananLaporan.ubahStatus(id, statusBaru)
    }
}
