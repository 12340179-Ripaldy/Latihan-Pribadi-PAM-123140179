package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberLaporanMemori
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.data.pesanUntuk
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DaftarViewModel(
    private val sumber: Sumber<Laporan> = SumberLaporanMemori(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<DaftarUiState>(DaftarUiState.Memuat)
    val uiState: StateFlow<DaftarUiState> = _uiState.asStateFlow()

    private var pesanOfflineTerakhir: String? = null
    private var cacheTerakhir: List<Laporan> = emptyList()

    init {
        if (sumber is SumberLaporanOffline) {
            viewModelScope.launch {
                sumber.pantauSemua().collect { daftar ->
                    cacheTerakhir = daftar
                    if (daftar.isNotEmpty()) {
                        _uiState.value = DaftarUiState.Berhasil(daftar, pesanOfflineTerakhir)
                    } else if (_uiState.value !is DaftarUiState.Memuat && _uiState.value !is DaftarUiState.Gagal) {
                        _uiState.value = DaftarUiState.Kosong
                    }
                }
            }
        }
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            if (sumber is SumberLaporanOffline) {
                if (cacheTerakhir.isEmpty()) {
                    _uiState.value = DaftarUiState.Memuat
                }
                try {
                    sumber.segarkan()
                    pesanOfflineTerakhir = null
                    val terkini = sumber.semua()
                    cacheTerakhir = terkini
                    _uiState.value = if (terkini.isEmpty()) {
                        DaftarUiState.Kosong
                    } else {
                        DaftarUiState.Berhasil(terkini, null)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    val pesan = pesanUntuk(e)
                    pesanOfflineTerakhir = pesan
                    val cache = sumber.semua()
                    cacheTerakhir = cache
                    _uiState.value = if (cache.isNotEmpty()) {
                        DaftarUiState.Berhasil(cache, pesan)
                    } else {
                        DaftarUiState.Gagal(pesan)
                    }
                }
            } else {
                _uiState.value = DaftarUiState.Memuat
                _uiState.value = try {
                    val hasil = sumber.semua()
                    if (hasil.isEmpty()) DaftarUiState.Kosong
                    else DaftarUiState.Berhasil(hasil)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    DaftarUiState.Gagal(pesanUntuk(e))
                }
            }
        }
    }
}
