package id.ac.itera.laporkampus.ui

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun TombolFoto(onFoto: (Bitmap?) -> Unit) {
    val context = LocalContext.current
    var ditolak by remember { mutableStateOf(false) }
    var jumlahTolak by remember { mutableIntStateOf(0) }

    val kamera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        onFoto(bitmap)
    }

    val izin = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { boleh ->
        ditolak = !boleh
        if (boleh) {
            jumlahTolak = 0
            kamera.launch(null)
        } else {
            jumlahTolak += 1
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { izin.launch(Manifest.permission.CAMERA) }) {
            Text("Ambil foto bukti")
        }
        if (ditolak) {
            Text(
                text = if (jumlahTolak >= 2) {
                    "Izin kamera dimatikan. Aktifkan di Pengaturan bila perlu; tanpa foto, laporan tetap bisa dikirim."
                } else {
                    "Foto membantu petugas melihat kerusakan. Tanpa foto, laporan tetap terkirim."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
            OutlinedButton(
                onClick = {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null),
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                }
            ) {
                Text("Buka Pengaturan")
            }
        }
    }
}
