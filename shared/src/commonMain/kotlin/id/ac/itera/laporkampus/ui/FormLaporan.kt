package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FormLaporan() {
    var judul by rememberSaveable { mutableStateOf("") }
    var lokasi by rememberSaveable { mutableStateOf("") }
    var deskripsi by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        KolomTeks(label = "Judul", value = judul, onValueChange = { judul = it })
        KolomTeks(label = "Lokasi", value = lokasi, onValueChange = { lokasi = it })
        KolomTeks(label = "Deskripsi", value = deskripsi, onValueChange = { deskripsi = it })

        OutlinedButton(
            onClick = {
                judul = ""
                lokasi = ""
                deskripsi = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kosongkan")
        }

        Text("Pratinjau: $judul di $lokasi ($deskripsi)")
    }
}