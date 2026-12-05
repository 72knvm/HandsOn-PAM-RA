package com.itera.pam.p11

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p11.di.appModule
import com.itera.pam.p11.laporkampus.FormLaporanScreen
import com.itera.pam.p11.laporkampus.dataModule
import com.itera.pam.p11.laporkampus.uiModule
import com.itera.pam.p11.latihan.Handson1Screen
import com.itera.pam.p11.latihan.Handson2Screen
import com.itera.pam.p11.latihan.Handson3Screen
import org.koin.compose.KoinApplication

private enum class Screen(val label: String) {
    Menu("Menu"),
    Latihan1("Latihan 1 - Unit Test Counter"),
    Latihan2("Latihan 2 - Fake ClockProvider"),
    Latihan3("Latihan 3 - Koin DI Module"),
    LaporKampus("Demo LaporKampus - Koin DI & Form"),
}

@Composable
fun App() {
    KoinApplication(application = {
        modules(appModule, dataModule, uiModule)
    }) {
        MaterialTheme {
            var screen by remember { mutableStateOf(Screen.Menu) }

            Surface(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (screen != Screen.Menu) {
                        Button(onClick = { screen = Screen.Menu }) { Text("< Kembali ke Menu") }
                    }
                    when (screen) {
                        Screen.Menu -> {
                            Text("Hands-on Pertemuan 10")
                            Text("Testing dan Dependency Injection")
                            Screen.entries.filter { it != Screen.Menu }.forEach { s ->
                                Button(onClick = { screen = s }) { Text(s.label) }
                            }
                        }

                        Screen.Latihan1 -> Handson1Screen()
                        Screen.Latihan2 -> Handson2Screen()
                        Screen.Latihan3 -> Handson3Screen()
                        Screen.LaporKampus -> FormLaporanScreen()
                    }
                }
            }
        }
    }
}
