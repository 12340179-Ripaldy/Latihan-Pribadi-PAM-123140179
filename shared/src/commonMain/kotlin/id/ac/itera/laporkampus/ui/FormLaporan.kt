package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FormLaporan() {
    var judul by rememberSaveable { mutableStateOf("") }
    val gayaDua = remember { mutableStateOf("") }
    val (gayaTiga, setGayaTiga) = remember { mutableStateOf("") }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextField(
            value = judul,
            onValueChange = { judul = it },
            label = { Text("Judul (rememberSaveable + by)") }
        )
        Text("${judul.length} dari 40 karakter")

        TextField(
            value = gayaDua.value,
            onValueChange = { gayaDua.value = it },
            label = { Text("Gaya 2 (.value)") }
        )

        TextField(
            value = gayaTiga,
            onValueChange = { setGayaTiga(it) },
            label = { Text("Gaya 3 (destructuring)") }
        )
    }
}