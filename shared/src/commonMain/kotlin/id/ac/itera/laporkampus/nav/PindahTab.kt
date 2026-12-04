package id.ac.itera.laporkampus.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination

data class TabUtama(
    val label: String,
    val ikon: ImageVector,
    val rute: Any,
)

val TAB_UTAMA = listOf(
    TabUtama("Beranda", Icons.Default.Home, RuteBeranda),
    TabUtama("Asisten", Icons.Default.Face, RuteAsisten),
    TabUtama("Profil", Icons.Default.Person, RuteProfil),
)

fun NavDestination?.apakahTabUtama(): Boolean =
    TAB_UTAMA.any { this?.hasRoute(it.rute::class) == true }

fun pindahTab(nav: NavController, rute: Any) {
    nav.navigate(rute) {
        popUpTo(nav.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
