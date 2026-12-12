package com.globale.sim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Sky = Color(0xFF168BDB)
private val Pale = Color(0xFFEAF6FF)
private val Ink = Color(0xFF16324A)
private val Muted = Color(0xFF647789)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GlobalEsimApp() }
    }
}

data class Plan(val country: String, val region: String, val data: String, val validity: String, val price: String, val flag: String)

private val plans = listOf(
    Plan("Indonesia", "Lokal", "3 GB", "7 hari", "Rp25.000", "🇮🇩"),
    Plan("Singapore", "Asia", "5 GB", "15 hari", "Rp49.000", "🇸🇬"),
    Plan("Japan", "Asia", "10 GB", "30 hari", "Rp89.000", "🇯🇵"),
    Plan("Malaysia", "Asia", "5 GB", "15 hari", "Rp45.000", "🇲🇾"),
    Plan("Global", "Multi-negara", "5 GB", "30 hari", "Rp149.000", "🌍")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalEsimApp() {
    var tab by remember { mutableStateOf("Beranda") }
    var selectedPlan by remember { mutableStateOf<Plan?>(null) }
    var showInfo by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Sky, onPrimary = Color.White, secondary = Color(0xFF55B6F2),
            background = Color(0xFFF7FBFF), surface = Color.White, onSurface = Ink
        )
    ) {
        Scaffold(
            containerColor = Color(0xFFF7FBFF),
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("GLOBAL eSIM", fontWeight = FontWeight.ExtraBold, color = Sky, fontSize = 20.sp)
                            Text("Stay connected, wherever you go.", color = Muted, fontSize = 11.sp)
                        }
                    },
                    actions = {
                        IconButton(onClick = { showInfo = true }) {
                            Icon(Icons.Default.Info, contentDescription = "Informasi", tint = Sky)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Beranda", "Paket", "Diagnostik", "Akun").forEach { item ->
                        val icon = when(item) {
                            "Beranda" -> Icons.Default.Home
                            "Paket" -> Icons.Default.Public
                            "Diagnostik" -> Icons.Default.NetworkCheck
                            else -> Icons.Default.Person
                        }
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Icon(icon, contentDescription = item) },
                            label = { Text(item, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            when (tab) {
                "Beranda" -> HomeScreen(Modifier.padding(padding), onBrowse = { tab = "Paket" }, onDiagnostics = { tab = "Diagnostik" })
                "Paket" -> PlansScreen(Modifier.padding(padding), onSelect = { selectedPlan = it })
                "Diagnostik" -> DiagnosticsScreen(Modifier.padding(padding))
                else -> AccountScreen(Modifier.padding(padding))
            }
        }

        selectedPlan?.let { plan ->
            AlertDialog(
                onDismissRequest = { selectedPlan = null },
                title = { Text("${plan.flag} ${plan.country}") },
                text = {
                    Text("${plan.data} • ${plan.validity}\nHarga contoh: ${plan.price}\n\nPemesanan belum aktif. Paket ini hanya data demo sampai provider eSIM resmi dihubungkan.")
                },
                confirmButton = { TextButton(onClick = { selectedPlan = null }) { Text("Mengerti") } },
                dismissButton = { TextButton(onClick = { selectedPlan = null }) { Text("Tutup") } }
            )
        }
        if (showInfo) {
            AlertDialog(
                onDismissRequest = { showInfo = false },
                title = { Text("Tentang GLOBAL eSIM") },
                text = { Text("Versi prototipe 0.1.0. Katalog dan diagnostik saat ini bersifat demo. Aplikasi belum menerbitkan profil eSIM atau menyediakan layanan data seluler.") },
                confirmButton = { TextButton(onClick = { showInfo = false }) { Text("OK") } }
            )
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier, onBrowse: () -> Unit, onDiagnostics: () -> Unit) {
    LazyColumn(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(Sky, RoundedCornerShape(24.dp)).padding(22.dp)) {
                Text("INTERNET TANPA BATAS NEGARA", color = Color.White.copy(alpha = .85f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text("Your connection.\nYour journey.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 32.sp)
                Spacer(Modifier.height(10.dp))
                Text("Jelajahi pilihan paket data untuk perjalananmu.", color = Color.White)
                Spacer(Modifier.height(18.dp))
                Button(onClick = onBrowse, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Sky)) {
                    Text("Jelajahi paket", fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ArrowForward, null, Modifier.padding(start = 8.dp))
                }
            }
        }
        item { SectionTitle("Ringkasan koneksi") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryCard("Status eSIM", "Belum terhubung", Icons.Default.SimCard, Modifier.weight(1f))
                SummaryCard("Kuota", "—", Icons.Default.DataUsage, Modifier.weight(1f))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Pale), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.NetworkCheck, null, tint = Sky, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Periksa perangkat", fontWeight = FontWeight.Bold, color = Ink)
                        Text("Lihat panduan pemeriksaan koneksi seluler.", color = Muted, fontSize = 12.sp)
                    }
                    TextButton(onClick = onDiagnostics) { Text("Periksa") }
                }
            }
        }
        item { Text("Paket pilihan", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink) }
        items(plans.take(3)) { PlanRow(it, onClick = onBrowse) }
        item { Text("Harga dan paket pada versi ini hanya contoh, bukan penawaran yang dapat dibeli.", color = Muted, fontSize = 11.sp) }
    }
}

@Composable
fun PlansScreen(modifier: Modifier = Modifier, onSelect: (Plan) -> Unit) {
    LazyColumn(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Paket internet", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text("Contoh katalog untuk rancangan aplikasi.", color = Muted)
        }
        items(plans) { plan ->
            Card(onClick = { onSelect(plan) }, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(plan.flag, fontSize = 28.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(plan.country, fontWeight = FontWeight.Bold, color = Ink)
                        Text("${plan.data} • ${plan.validity} • ${plan.region}", color = Muted, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(plan.price, fontWeight = FontWeight.Bold, color = Sky)
                        Text("Contoh", color = Muted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun DiagnosticsScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Network Diagnostics", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text("Panduan pemeriksaan. Aplikasi ini belum membaca status jaringan secara langsung.", color = Muted)
        }
        item { DiagnosticItem("Profil eSIM", "Periksa di Pengaturan → Jaringan seluler", "Belum diperiksa") }
        item { DiagnosticItem("Registrasi operator", "Pastikan eSIM terhubung ke jaringan yang didukung", "Belum diperiksa") }
        item { DiagnosticItem("Data seluler", "Pilih eSIM sebagai jalur data dan matikan Wi-Fi untuk pengujian", "Belum diperiksa") }
        item { DiagnosticItem("Pemakaian kuota", "Bandingkan dengan data pemakaian dari provider", "Menunggu API provider") }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Pale)) {
                Text("Catatan: ikon sinyal atau 4G/5G saja tidak membuktikan internet berfungsi. Pengujian nyata memerlukan profil uji aktif dari provider eSIM.", Modifier.padding(16.dp), color = Ink, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun AccountScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Akun", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(18.dp)) {
                Icon(Icons.Default.AccountCircle, null, tint = Sky, modifier = Modifier.size(42.dp))
                Spacer(Modifier.height(8.dp))
                Text("Mode pratinjau", fontWeight = FontWeight.Bold)
                Text("Login, pembayaran, dan profil pengguna belum diaktifkan.", color = Muted, fontSize = 13.sp)
            }
        }
        Text("GLOBAL eSIM • v0.1.0", color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
}

@Composable
fun SummaryCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(15.dp)) {
            Icon(icon, null, tint = Sky)
            Spacer(Modifier.height(10.dp))
            Text(title, color = Muted, fontSize = 11.sp)
            Text(value, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun PlanRow(plan: Plan, onClick: () -> Unit) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(plan.flag, fontSize = 24.sp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(plan.country, fontWeight = FontWeight.Bold, color = Ink)
                Text("${plan.data} • ${plan.validity}", fontSize = 12.sp, color = Muted)
            }
            Text(plan.price, color = Sky, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
fun DiagnosticItem(title: String, detail: String, status: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Ink)
                Text(status, color = Sky, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(5.dp))
            Text(detail, color = Muted, fontSize = 12.sp)
        }
    }
}
