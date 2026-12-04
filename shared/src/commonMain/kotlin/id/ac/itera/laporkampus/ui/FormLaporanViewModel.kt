package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberLaporanMemori
import id.ac.itera.laporkampus.data.pesanUntuk
import id.ac.itera.laporkampus.db.DrafQueries
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class FormLaporanViewModel(
    private val sumber: Sumber<Laporan> = SumberLaporanMemori(),
    private val drafQueries: DrafQueries? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState: StateFlow<FormLaporanUiState> = _uiState.asStateFlow()

    init {
        if (drafQueries != null) {
            val drafLama = drafQueries.ambilDraf().executeAsOneOrNull()
            if (drafLama != null && (drafLama.judul.isNotBlank() || drafLama.lokasi.isNotBlank())) {
                _uiState.update {
                    it.copy(
                        judul = drafLama.judul,
                        lokasi = drafLama.lokasi,
                        adaDraf = true,
                    )
                }
            }
            viewModelScope.launch {
                _uiState
                    .map { it.judul to it.lokasi }
                    .distinctUntilChanged()
                    .drop(1)
                    .debounce(500)
                    .collect { (judul, lokasi) ->
                        if (judul.isNotBlank() || lokasi.isNotBlank()) {
                            drafQueries.simpanDraf(judul, lokasi)
                            _uiState.update { it.copy(adaDraf = true) }
                        } else {
                            drafQueries.hapusDraf()
                            _uiState.update { it.copy(adaDraf = false) }
                        }
                    }
            }
        }
    }

    fun ubahJudul(teks: String) {
        _uiState.update { it.copy(judul = teks.take(40), pesan = null) }
    }

    fun ubahLokasi(teks: String) {
        _uiState.update { it.copy(lokasi = teks, pesan = null) }
    }

    fun ubahDeskripsi(teks: String) {
        _uiState.update { it.copy(deskripsi = teks, pesan = null) }
    }

    fun terapkanSaran(judulSaran: String, lokasiSaran: String, deskripsiAsli: String) {
        _uiState.update {
            it.copy(
                judul = judulSaran.take(40),
                lokasi = lokasiSaran,
                deskripsi = deskripsiAsli,
                pesan = null,
            )
        }
    }

    fun hapusDraf() {
        drafQueries?.hapusDraf()
        _uiState.value = FormLaporanUiState()
    }

    fun kirim(onSelesai: () -> Unit = {}) {
        val s = _uiState.value
        if (!s.bisaKirim) return

        viewModelScope.launch {
            _uiState.value = s.copy(sedangMengirim = true, pesan = null)
            _uiState.value = try {
                sumber.kirim(
                    Laporan(
                        id = 0,
                        judul = s.judul.trim(),
                        lokasi = s.lokasi.trim(),
                        deskripsi = s.deskripsi.trim(),
                    )
                )
                drafQueries?.hapusDraf()
                onSelesai()
                FormLaporanUiState(pesan = "Laporan terkirim", adaDraf = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                s.copy(sedangMengirim = false, pesan = pesanUntuk(e))
            }
        }
    }
}
