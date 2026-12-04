package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.model.Laporan

sealed interface DetailUiState {
    data object Memuat : DetailUiState
    data class Berhasil(val laporan: Laporan) : DetailUiState
    data object TidakDitemukan : DetailUiState
}
