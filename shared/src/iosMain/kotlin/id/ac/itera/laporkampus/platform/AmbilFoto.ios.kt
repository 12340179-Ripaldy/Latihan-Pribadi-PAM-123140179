package id.ac.itera.laporkampus.platform

import androidx.compose.runtime.Composable

@Composable
actual fun rememberAmbilFoto(hasil: (ByteArray?) -> Unit): () -> Unit = {
    hasil(null)
}
