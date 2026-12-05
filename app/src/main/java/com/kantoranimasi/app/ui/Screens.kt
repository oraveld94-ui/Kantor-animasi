package com.kantoranimasi.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.kantoranimasi.app.data.AgentTask
import com.kantoranimasi.app.data.Division
import com.kantoranimasi.app.data.DivisionStatus
import com.kantoranimasi.app.data.SAMPLE_FOLLOWERS
import com.kantoranimasi.app.data.SAVINGS_DEADLINE_DAY
import com.kantoranimasi.app.data.SAVINGS_DEADLINE_MONTH
import com.kantoranimasi.app.data.SAVINGS_DEADLINE_YEAR
import com.kantoranimasi.app.data.SAVINGS_TARGET
import com.kantoranimasi.app.data.StudioStore
import com.kantoranimasi.app.data.agentTasks
import com.kantoranimasi.app.data.divisionName
import com.kantoranimasi.app.data.divisions
import com.kantoranimasi.app.data.episodes
import com.kantoranimasi.app.data.lockedStandards
import com.kantoranimasi.app.data.postingSchedule
import com.kantoranimasi.app.data.reports
import com.kantoranimasi.app.data.sampleWeeklyViews
import java.text.NumberFormat
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlinx.coroutines.launch

fun formatRupiah(amount: Long): String {
    val nf = NumberFormat.getNumberInstance(Locale("in", "ID"))
    return "Rp" + nf.format(amount)
}

fun divisionIcon(iconKey: String): ImageVector = when (iconKey) {
    "naskah" -> Icons.Filled.Description
    "desain" -> Icons.Filled.Palette
    "suara" -> Icons.Filled.Mic
    "animasi" -> Icons.Filled.Movie
    "musik" -> Icons.Filled.MusicNote
    "editing" -> Icons.Filled.ContentCut
    "posting" -> Icons.Filled.Send
    "analitik" -> Icons.Filled.BarChart
    "keuangan" -> Icons.Filled.AccountBalanceWallet
    "subscribe" -> Icons.Filled.Group
    else -> Icons.Filled.Work
}

@Composable
fun StatusChip(text: String) {
    val container = when (text) {
        "Bekerja", "Dikerjakan" -> MaterialTheme.colorScheme.primaryContainer
        "Selesai", "Disetujui" -> MaterialTheme.colorScheme.tertiaryContainer
        "Menunggu" -> MaterialTheme.colorScheme.secondaryContainer
        "Revisi" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    AssistChip(onClick = {}, label = { Text(text) }, colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(containerColor = container))
}

@Composable
fun ScreenColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) { content() }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium)
}

/* ---------------- Beranda ---------------- */

@Composable
fun HomeScreen(store: StudioStore, navController: NavController) {
    ScreenColumn {
        Text("Selamat datang, Yang Mulia", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Pusat komando Studio Multi-Agent — Kantor Animasi. Divisi bekerja, Paduka tinggal membaca laporan dan menyetujui.",
            style = MaterialTheme.typography.bodyMedium
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Sedang diproduksi", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Dua Kurir, Satu Tujuan — naskah dalam pengerjaan oleh Divisi Naskah.")
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { navController.navigate("tugas") }) { Text("Lihat Tugas Agen") }
                    OutlinedButton(onClick = { navController.navigate("episode") }) { Text("Lihat Episode") }
                }
            }
        }

        Button(
            onClick = { navController.navigate("kantor") },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Lihat Kantor Lantai 2") }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { navController.navigate("posting") }) { Text("Jadwal Posting") }
            OutlinedButton(onClick = { navController.navigate("analitik") }) { Text("Analitik Penonton") }
        }

        SectionTitle("Divisi (10 agen)")
        divisions.forEach { division ->
            DivisionCard(division) {
                when (division.id) {
                    "posting" -> navController.navigate("posting")
                    "keuangan" -> navController.navigate("keuangan")
                    "analitik", "subscribe" -> navController.navigate("analitik")
                    "naskah" -> navController.navigate("tugas")
                    else -> navController.navigate("episode")
                }
            }
        }
    }
}

@Composable
fun DivisionCard(division: Division, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.Icon(
                divisionIcon(division.iconKey),
                contentDescription = division.name,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(division.name, style = MaterialTheme.typography.titleMedium)
                Text(division.currentTask, style = MaterialTheme.typography.bodySmall)
            }
            StatusChip(
                when (division.status) {
                    DivisionStatus.BEKERJA -> "Bekerja"
                    DivisionStatus.SIAGA -> "Siaga"
                    DivisionStatus.SELESAI -> "Selesai"
                }
            )
        }
    }
}

/* ---------------- Tugas Agen ---------------- */

@Composable
fun TasksScreen(store: StudioStore) {
    val statuses by store.taskStatuses.collectAsState(initial = emptyMap())
    val scope = rememberCoroutineScope()
    ScreenColumn {
        Text("Tugas Agen", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Antrean tugas untuk tiap divisi. Agen yang mengerjakan — Produser tinggal memantau dan menyetujui hasilnya.",
            style = MaterialTheme.typography.bodyMedium
        )
        val waiting = agentTasks.count { (statuses[it.id] ?: it.defaultStatus) == "Menunggu" }
        Text("$waiting tugas menunggu dikerjakan", style = MaterialTheme.typography.bodySmall)

        divisions.forEach { division ->
            val tasks = agentTasks.filter { it.divisionId == division.id }
            if (tasks.isNotEmpty()) {
                SectionTitle(division.name)
                tasks.forEach { task ->
                    TaskCard(task, statuses[task.id] ?: task.defaultStatus) { newStatus ->
                        scope.launch { store.setTaskStatus(task.id, newStatus) }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskCard(task: AgentTask, status: String, onStatusChange: (String) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Icon(
                    Icons.Filled.Assignment,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(task.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                StatusChip(status)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(task.note, style = MaterialTheme.typography.bodySmall)
            if (status == "Menunggu") {
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { onStatusChange("Dikerjakan") }) { Text("Mulai Kerjakan") }
            } else if (status == "Dikerjakan") {
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { onStatusChange("Selesai") }) { Text("Tandai Selesai") }
            }
        }
    }
}

/* ---------------- Episode ---------------- */

@Composable
fun EpisodesScreen() {
    ScreenColumn {
        Text("Episode", style = MaterialTheme.typography.headlineSmall)
        episodes.forEach { episode ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(episode.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        StatusChip(episode.status)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { episode.scenesDone.toFloat() / episode.scenesTotal.toFloat() },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Adegan ${episode.scenesDone}/${episode.scenesTotal}", style = MaterialTheme.typography.bodySmall)
                    Text(episode.note, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        SectionTitle("Standar produksi terkunci")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                lockedStandards.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
            }
        }
    }
}

/* ---------------- Laporan ---------------- */

@Composable
fun ReportsScreen(store: StudioStore) {
    val decisions by store.decisions.collectAsState(initial = emptyMap())
    val scope = rememberCoroutineScope()
    ScreenColumn {
        Text("Laporan", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Laporan masuk dari divisi. Paduka setujui atau minta revisi — keputusan tersimpan di HP.",
            style = MaterialTheme.typography.bodyMedium
        )
        reports.forEach { report ->
            val decision = decisions[report.id] ?: "Menunggu"
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(report.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        StatusChip(decision)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${divisionName(report.divisionId)} • ${report.date}", style = MaterialTheme.typography.bodySmall)
                    Text(report.detail, style = MaterialTheme.typography.bodyMedium)
                    if (decision == "Menunggu") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { scope.launch { store.decideReport(report.id, "Disetujui") } }) {
                                Text("Setujui")
                            }
                            OutlinedButton(onClick = { scope.launch { store.decideReport(report.id, "Revisi") } }) {
                                Text("Minta Revisi")
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ---------------- Posting ---------------- */

@Composable
fun PostingScreen() {
    ScreenColumn {
        Text("Jadwal Posting", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Penjadwalan penuh aktif setelah akun Facebook Produser terhubung. Untuk sekarang, daftar ini adalah draf yang disiapkan Divisi Posting.",
            style = MaterialTheme.typography.bodyMedium
        )
        postingSchedule.forEach { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        StatusChip(item.status)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(item.platform, style = MaterialTheme.typography.bodySmall)
                    Text("Jadwal: ${item.schedule}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

/* ---------------- Keuangan ---------------- */

@Composable
fun FinanceScreen(store: StudioStore) {
    val balance by store.balance.collectAsState(initial = 0L)
    val scope = rememberCoroutineScope()
    val deadline = LocalDate.of(SAVINGS_DEADLINE_YEAR, SAVINGS_DEADLINE_MONTH, SAVINGS_DEADLINE_DAY)
    val today = LocalDate.now()
    val daysLeft = ChronoUnit.DAYS.between(today, deadline).coerceAtLeast(1)
    val remaining = (SAVINGS_TARGET - balance).coerceAtLeast(0L)
    val perDay = remaining / daysLeft
    val progress = (balance.toFloat() / SAVINGS_TARGET.toFloat()).coerceIn(0f, 1f)

    ScreenColumn {
        Text("Keuangan", style = MaterialTheme.typography.headlineSmall)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Tabungan laptop belajar AI", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(formatRupiah(balance), style = MaterialTheme.typography.headlineMedium)
                Text("dari target ${formatRupiah(SAVINGS_TARGET)}", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                Text("Tenggat: 3 April 2027 (sisa $daysLeft hari)", style = MaterialTheme.typography.bodyMedium)
                Text("Sisa: ${formatRupiah(remaining)} — perlu ±${formatRupiah(perDay)}/hari", style = MaterialTheme.typography.bodyMedium)
            }
        }
        SectionTitle("Tambah setoran cepat")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(20_000L, 50_000L, 100_000L, 200_000L).forEach { amount ->
                OutlinedButton(onClick = { scope.launch { store.addDeposit(amount) } }) {
                    Text(formatRupiah(amount))
                }
            }
        }
        TextButton(onClick = { scope.launch { store.resetBalance() } }) {
            Text("Atur ulang saldo ke Rp0")
        }
        Text(
            "Sumber dana: penghasilan kurir ShopeeFood dan monetisasi Facebook. Divisi Keuangan mencatat dan melaporkan pemasukan di sini.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

/* ---------------- Analitik ---------------- */

@Composable
fun AnalyticsScreen() {
    ScreenColumn {
        Text("Analitik Penonton", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Grafik penonton: tayangan dan pengikut. Data di bawah ini adalah CONTOH — akan terisi data sungguhan setelah Facebook terhubung.",
            style = MaterialTheme.typography.bodyMedium
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Tayangan per minggu (contoh)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                WeeklyViewsChart(sampleWeeklyViews)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Pengikut saat ini (contoh): $SAMPLE_FOLLOWERS", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text(
            "Divisi Analitik Penonton dan Divisi Subscribe & Tayangan memantau grafik ini dan melapor tiap minggu.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun WeeklyViewsChart(data: List<Pair<String, Int>>) {
    val textMeasurer = rememberTextMeasurer()
    val barColor = MaterialTheme.colorScheme.primary
    val labelColor = MaterialTheme.colorScheme.onSurface
    Canvas(modifier = Modifier.fillMaxWidth().height(200.dp)) {
        val max = (data.maxOfOrNull { it.second } ?: 1).toFloat()
        val barWidth = size.width / (data.size * 2f)
        val gap = barWidth
        data.forEachIndexed { index, (label, value) ->
            val barHeight = (value / max) * (size.height - 48f)
            val x = gap / 2f + index * (barWidth + gap)
            val y = size.height - 32f - barHeight
            drawRoundRect(
                color = barColor,
                topLeft = androidx.compose.ui.geometry.Offset(x, y),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                cornerRadius = CornerRadius(8f, 8f)
            )
            val valueLayout = textMeasurer.measure(
                text = value.toString(),
                style = TextStyle(color = labelColor, fontSize = 12.sp)
            )
            drawText(valueLayout, topLeft = androidx.compose.ui.geometry.Offset(x + barWidth / 2f - valueLayout.size.width / 2f, y - 20f))
            val labelLayout = textMeasurer.measure(
                text = label,
                style = TextStyle(color = labelColor, fontSize = 12.sp)
            )
            drawText(labelLayout, topLeft = androidx.compose.ui.geometry.Offset(x + barWidth / 2f - labelLayout.size.width / 2f, size.height - 24f))
        }
    }
}
