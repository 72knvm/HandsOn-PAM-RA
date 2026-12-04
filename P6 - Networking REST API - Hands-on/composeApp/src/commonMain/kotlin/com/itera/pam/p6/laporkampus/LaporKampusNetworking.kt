package com.itera.pam.p6.laporkampus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.io.IOException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

fun artiStatus(kode: Int): String = when (kode) {
    in 200..299 -> "Berhasil ($kode)"
    in 300..399 -> "Dialihkan / Redirect ($kode)"
    in 400..499 -> "Permintaan klien bermasalah ($kode)"
    in 500..599 -> "Server sedang bermasalah ($kode)"
    else -> "Kode tidak dikenal ($kode)"
}

fun buatClient(): HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 10_000
    }
    expectSuccess = true
}

@Serializable
data class LaporanDto(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val deskripsi: String,
    val status: String
)

@Serializable
data class LaporanBaruDto(
    val judul: String,
    val lokasi: String,
    val deskripsi: String
)

enum class StatusLaporan {
    Baru,
    Diproses,
    Selesai
}

data class Laporan(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val deskripsi: String,
    val status: StatusLaporan
)

fun LaporanDto.keLaporan(): Laporan {
    val statusParsed = when (status.lowercase()) {
        "diproses" -> StatusLaporan.Diproses
        "selesai" -> StatusLaporan.Selesai
        else -> StatusLaporan.Baru
    }
    return Laporan(
        id = id,
        judul = judul,
        lokasi = lokasi,
        deskripsi = deskripsi,
        status = statusParsed
    )
}

fun pesanUntuk(e: Throwable): String = when (e) {
    is HttpRequestTimeoutException -> "Waktu koneksi habis. Coba lagi."
    is ClientRequestException -> when (e.response.status.value) {
        404 -> "Laporan tidak ditemukan."
        else -> "Permintaan tidak valid (${e.response.status.value})."
    }
    is ServerResponseException -> "Server sedang bermasalah. Coba sebentar lagi."
    is IOException -> "Gagal terhubung ke internet. Periksa koneksi Anda."
    else -> e.message ?: "Terjadi kesalahan."
}

class LaporanApi(
    private val client: HttpClient = buatClient(),
    private val baseUrl: String = "https://laporkampus.example.com/api"
) {
    suspend fun ambilSemua(): List<LaporanDto> =
        client.get("$baseUrl/laporan").body()

    suspend fun ambilSatu(id: Int): LaporanDto =
        client.get("$baseUrl/laporan/$id").body()

    suspend fun kirim(baru: LaporanBaruDto): LaporanDto =
        client.post("$baseUrl/laporan") {
            contentType(ContentType.Application.Json)
            setBody(baru)
        }.body()
}

class SumberLaporanJaringan(
    private val api: LaporanApi = LaporanApi()
) {
    suspend fun ambilSemua(): List<Laporan> =
        api.ambilSemua().map { it.keLaporan() }

    suspend fun ambilDetail(id: Int): Laporan =
        api.ambilSatu(id).keLaporan()

    suspend fun kirim(judul: String, lokasi: String, deskripsi: String): String {
        return try {
            api.kirim(LaporanBaruDto(judul, lokasi, deskripsi))
            "Laporan terkirim"
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            pesanUntuk(e)
        }
    }
}

sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data object Kosong : DaftarUiState
    data class Berhasil(val daftar: List<Laporan>) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
}

@Composable
fun LayarDaftarJaringan(sumber: SumberLaporanJaringan = remember { SumberLaporanJaringan() }) {
    var state by remember { mutableStateOf<DaftarUiState>(DaftarUiState.Memuat) }
    val scope = rememberCoroutineScope()

    suspend fun muat() {
        state = DaftarUiState.Memuat
        state = try {
            val hasil = sumber.ambilSemua()
            if (hasil.isEmpty()) DaftarUiState.Kosong else DaftarUiState.Berhasil(hasil)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            DaftarUiState.Gagal(pesanUntuk(e))
        }
    }

    LaunchedEffect(Unit) { muat() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (val s = state) {
            DaftarUiState.Memuat -> CircularProgressIndicator()
            DaftarUiState.Kosong -> Text("Belum ada laporan.")
            is DaftarUiState.Gagal -> {
                Text(s.pesan)
                Button(onClick = { scope.launch { muat() } }) { Text("Coba lagi") }
            }
            is DaftarUiState.Berhasil -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(s.daftar, key = { it.id }) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(item.judul)
                                Text("${item.lokasi} • ${item.status}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FormKirimLaporan(
    sumber: SumberLaporanJaringan,
    onKembali: () -> Unit
) {
    var judul by remember { mutableStateOf("") }
    var lokasi by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var pesan by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = judul, onValueChange = { judul = it }, label = { Text("Judul") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = lokasi, onValueChange = { lokasi = it }, label = { Text("Lokasi") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = { Text("Deskripsi") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                scope.launch {
                    val hasil = sumber.kirim(judul, lokasi, deskripsi)
                    pesan = hasil
                    if (hasil == "Laporan terkirim") {
                        onKembali()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kirim")
        }
        pesan?.let { Text(it) }
    }
}
