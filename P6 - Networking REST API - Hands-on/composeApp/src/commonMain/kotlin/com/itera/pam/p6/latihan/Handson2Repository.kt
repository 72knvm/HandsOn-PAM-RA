package com.itera.pam.p6.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.io.IOException

// Hands-on 2: Repository Pattern & Loading State (menggunakan sealed interface + pesanUntuk)

class UserRepository {
    suspend fun getUsers(): List<RemoteUser> = fetchUsers()
}

sealed interface UiState {
    data object Loading : UiState
    data class Success(val users: List<RemoteUser>) : UiState
    data class Error(val message: String) : UiState
}

fun pesanUntuk(e: Throwable): String = when (e) {
    is HttpRequestTimeoutException -> "Koneksi timeout. Periksa jaringan Anda."
    is ClientRequestException -> when (e.response.status.value) {
        404 -> "Data tidak ditemukan (404)."
        else -> "Permintaan gagal (${e.response.status.value})."
    }
    is ServerResponseException -> "Server sedang bermasalah (${e.response.status.value})."
    is IOException -> "Tidak dapat terhubung ke internet. Periksa koneksi Anda."
    else -> e.message ?: "Terjadi kesalahan yang tidak terduga."
}

class UserListStateHolder(
    private val repository: UserRepository = UserRepository()
) {
    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state.asStateFlow()

    suspend fun load() {
        _state.value = UiState.Loading
        try {
            val users = repository.getUsers()
            _state.value = UiState.Success(users)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _state.value = UiState.Error(pesanUntuk(e))
        }
    }
}

@Composable
fun Handson2Screen() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Hands-on 2: Repository Pattern & Loading State")
        Text("UserListStateHolder.load() dengan sealed interface UiState dan pesanUntuk() sudah lengkap.")
    }
}
