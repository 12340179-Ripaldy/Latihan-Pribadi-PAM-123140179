package id.ac.itera.laporkampus

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import id.ac.itera.laporkampus.data.DriverFactory

fun main() = application {
    val driverFactory = DriverFactory()
    val kunciGemini = System.getenv("GEMINI_API_KEY").orEmpty()
    Window(
        onCloseRequest = ::exitApplication,
        title = "LaporKampus",
    ) {
        App(
            driverFactory = driverFactory,
            kunciGemini = kunciGemini,
        )
    }
}