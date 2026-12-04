package id.ac.itera.laporkampus.handson

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.toRoute
import androidx.savedstate.read
import kotlinx.serialization.Serializable

private data class ItemLatihan(val id: Int, val nama: String)

private val daftarItemLatihan = listOf(
    ItemLatihan(1, "Buku Kotlin"),
    ItemLatihan(2, "Laptop"),
    ItemLatihan(3, "Headphone"),
)

@Composable
fun Handson1Screen() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { Handson1HomeScreen(navController) }
        composable("detail") { Handson1DetailScreen(navController) }
    }
}

@Composable
private fun Handson1HomeScreen(navController: NavHostController) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Home Screen")
        Button(onClick = { navController.navigate("detail") }) {
            Text("Buka Detail")
        }
    }
}

@Composable
private fun Handson1DetailScreen(navController: NavHostController) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Detail Screen")
        Button(onClick = { navController.popBackStack() }) {
            Text("< Kembali")
        }
    }
}

@Composable
fun Handson2Screen() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Daftar Item")
                daftarItemLatihan.forEach { item ->
                    Button(onClick = { navController.navigate("detail/${item.id}") }) {
                        Text(item.nama)
                    }
                }
            }
        }
        composable(
            route = "detail/{itemId}",
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.read { getInt("itemId") } ?: -1
            DetailItemLatihan(navController, itemId)
        }
    }
}

@Serializable
data object RuteHandson2Home

@Serializable
data class RuteHandson2Detail(val itemId: Int)

@Composable
fun Handson2TypedRouteScreen() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = RuteHandson2Home) {
        composable<RuteHandson2Home> {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Daftar Item (Rute Bertipe)")
                daftarItemLatihan.forEach { item ->
                    Button(onClick = { navController.navigate(RuteHandson2Detail(item.id)) }) {
                        Text(item.nama)
                    }
                }
            }
        }
        composable<RuteHandson2Detail> { backStackEntry ->
            val rute = backStackEntry.toRoute<RuteHandson2Detail>()
            DetailItemLatihan(navController, rute.itemId)
        }
    }
}

@Composable
private fun DetailItemLatihan(navController: NavHostController, itemId: Int) {
    val item = daftarItemLatihan.find { it.id == itemId }
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Detail Item")
        Text("ID: $itemId")
        Text("Nama: ${item?.nama ?: "(tidak ditemukan)"}")
        Button(onClick = { navController.popBackStack() }) {
            Text("< Kembali")
        }
    }
}

private data class TabLatihan(val route: String, val label: String)

private val daftarTabLatihan = listOf(
    TabLatihan("home", "Home"),
    TabLatihan("search", "Search"),
    TabLatihan("profil", "Profil"),
)

@Composable
fun Handson3Screen() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                daftarTabLatihan.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {},
                        label = { Text(tab.label) },
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") { Text("Halaman Home") }
            composable("search") { Text("Halaman Search") }
            composable("profil") { Text("Halaman Profil") }
        }
    }
}
