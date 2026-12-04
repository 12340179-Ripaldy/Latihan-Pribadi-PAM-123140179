package id.ac.itera.laporkampus.platform

import androidx.compose.runtime.Composable
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

@Composable
actual fun rememberAmbilFoto(hasil: (ByteArray?) -> Unit): () -> Unit = {
    val dialog = FileDialog(null as Frame?, "Pilih Foto Bukti", FileDialog.LOAD)
    dialog.isVisible = true
    val berkas = if (dialog.directory != null && dialog.file != null) {
        File(dialog.directory, dialog.file)
    } else {
        null
    }
    hasil(berkas?.takeIf { it.exists() }?.readBytes())
}
