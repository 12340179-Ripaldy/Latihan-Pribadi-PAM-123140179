package id.ac.itera.laporkampus.handson

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.data.buatClient
import id.ac.itera.laporkampus.data.pesanUntuk
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class RemoteUserP6(
    val id: Int,
    val name: String,
    val email: String,
)

class UserRepositoryP6(
    private val client: HttpClient = buatClient(),
) {
    suspend fun getUsers(): List<RemoteUserP6> =
        client.get("https://jsonplaceholder.typicode.com/users").body()
}

sealed interface HandsonUiState {
    data object Loading : HandsonUiState
    data class Success(val users: List<RemoteUserP6>) : HandsonUiState
    data class Error(val message: String) : HandsonUiState
}

class UserListStateHolderP6(
    private val repository: UserRepositoryP6 = UserRepositoryP6(),
) {
    private val _state = MutableStateFlow<HandsonUiState>(HandsonUiState.Loading)
    val state: StateFlow<HandsonUiState> = _state.asStateFlow()

    suspend fun load() {
        _state.value = HandsonUiState.Loading
        _state.value = try {
            HandsonUiState.Success(repository.getUsers())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            HandsonUiState.Error(pesanUntuk(e))
        }
    }
}

@Composable
fun HandsonP6Screen() {
    val holder = remember { UserListStateHolderP6() }
    val state by holder.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { holder.load() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Daftar Pengguna (Tantangan sealed interface)", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        when (val s = state) {
            HandsonUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is HandsonUiState.Success -> {
                LazyColumn {
                    items(s.users, key = { it.id }) { user ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(user.name, style = MaterialTheme.typography.titleMedium)
                                Text(user.email, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                            }
                        }
                    }
                }
            }
            is HandsonUiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { scope.launch { holder.load() } }) {
                        Text("Coba Lagi")
                    }
                }
            }
        }
    }
}
