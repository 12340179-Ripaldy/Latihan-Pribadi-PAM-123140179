package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.ai.AsistenLaporan
import id.ac.itera.laporkampus.ai.AsistenPalsu
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AsistenViewModel(
    private val asisten: AsistenLaporan = AsistenPalsu(),
) : ViewModel() {

    private val _ui = MutableStateFlow<AsistenUiState>(AsistenUiState.Kosong)
    val ui: StateFlow<AsistenUiState> = _ui.asStateFlow()

    fun minta(deskripsi: String) {
        if (deskripsi.isBlank()) return
        viewModelScope.launch {
            _ui.value = AsistenUiState.Memuat
            _ui.value = asisten.sarankan(deskripsi).fold(
                onSuccess = { AsistenUiState.Saran(it) },
                onFailure = { AsistenUiState.Gagal("Saran AI belum bisa dibuat. Form tetap dapat diisi manual.") },
            )
        }
    }

    fun abaikan() {
        _ui.value = AsistenUiState.Kosong
    }
}
