package com.kantoranimasi.app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.kantoranimasi.app.data.Division
import com.kantoranimasi.app.data.DivisionStatus
import com.kantoranimasi.app.data.StudioStore
import com.kantoranimasi.app.data.agentTasks
import com.kantoranimasi.app.data.divisions
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/* ============================================================================
 * Layar "Kantor Lantai 2" — denah kantor ala game The Sims.
 *
 * Denah digambar di Canvas dengan ruang virtual 1000 x 1200, lalu diskalakan
 * ke ukuran layar. 10 meja (satu per divisi) tersusun 2 baris x 5 kolom.
 * Tiap meja: kursi, agen chibi waifu, monitor, keyboard, mug, dan titik
 * status. Agen bergoyang halus (mengetik) dan berkedip lewat satu
 * infiniteTransition bersama — murah, tanpa dependensi baru.
 *
 * GAYA KARAKTER (perintah Produser): anime CHIBI perempuan, wajah waifu —
 * kepala besar (±60% tinggi karakter), mata BESAR ekspresif dengan
 * highlight putih, alis halus, hidung mungil hampir tak terlihat, mulut
 * kecil tersenyum manis, pipi merona. Kesepuluh wajah HARUS berbeda:
 * tiap agen punya kombinasi sendiri dari bentuk/warna mata, model/warna
 * rambut, aksesori, bentuk alis, senyum, dan intensitas blush.
 * ============================================================================ */

/** Ukuran ruang virtual denah (diskalakan ke layar). */
private const val VW = 1000f
private const val VH = 1200f
private const val DESK_W = 150f
private const val DESK_H = 84f

/** Penolong koordinat: ubah koordinat virtual -> piksel layar. */
private class PlanPen(val scale: Float, val offX: Float, val offY: Float) {
    fun x(v: Float): Float = offX + v * scale
    fun y(v: Float): Float = offY + v * scale
    fun s(v: Float): Float = v * scale
}

private enum class HairStyle { TWIN_TAIL, BOB, LONG, BUN, PONYTAIL, PIXIE, BRAIDS, CURLY, HIME, SIDE_BUN }
private enum class EyeShape { ROUND, ALMOND }
private enum class BrowStyle { ARCHED, STRAIGHT, CURVED }
private enum class SmileStyle { ARC, OPEN, CAT }
private enum class Accessory { RIBBON, HAIRCLIP, HEADBAND, GLASSES, BOW, STAR_CLIP, FLOWER, ROUND_GLASSES, AHOGE, NONE }

/** Rupa satu agen chibi — tiap divisi punya kombinasi yang berbeda. */
private data class AgentLook(
    val agentName: String,
    val shortLabel: String,
    val hairStyle: HairStyle,
    val hairColor: Color,
    val eyeShape: EyeShape,
    val eyeColor: Color,
    val skinColor: Color,
    val outfitColor: Color,
    val accessory: Accessory,
    val browStyle: BrowStyle,
    val smileStyle: SmileStyle,
    val blushAlpha: Float,
    /** Deskripsi pembeda wajah, ditampilkan di detail divisi. */
    val desc: String
)

/**
 * Pembeda tiap agen (divisi -> ciri wajah). Dilihat sekilas saja tiap agen
 * sudah kelihatan orang yang berbeda:
 * - Naskah/Nara: twin-tail pink, mata cokelat BULAT besar, pita merah, blush kuat
 * - Desain/Dina: bob ungu, mata ungu SIPIT manis, jepit rambut, senyum kucing
 * - Suara/Sora: rambut hitam panjang, mata biru BULAT besar, bando biru, blush tipis
 * - Animasi/Mira: sanggul cokelat, mata hijau SIPIT, kacamata, senyum terbuka
 * - Musik/Lala: ponytail pirang, mata cokelat SIPIT, pita biru, blush kuat
 * - Editing/Kira: pixie perak, mata biru BULAT besar, jepit bintang, blush tipis
 * - Posting/Rani: kepang cokelat, mata hijau BULAT besar, jepit bunga, senyum terbuka
 * - Analitik/Tara: rambut ikal cokelat tua, mata ungu BULAT besar, kacamata bulat
 * - Keuangan/Sari: hime merah, mata cokelat SIPIT, ahoge, blush tipis
 * - Subscribe/Yuna: sanggul samping teal, mata biru SIPIT, tanpa aksesori, senyum kucing
 */
private val agentLooks: Map<String, AgentLook> = mapOf(
    "naskah" to AgentLook(
        agentName = "Nara", shortLabel = "Naskah",
        hairStyle = HairStyle.TWIN_TAIL, hairColor = Color(0xFFF06292),
        eyeShape = EyeShape.ROUND, eyeColor = Color(0xFF5D4037),
        skinColor = Color(0xFFFFE0BD), outfitColor = Color(0xFFEF5350),
        accessory = Accessory.RIBBON, browStyle = BrowStyle.ARCHED,
        smileStyle = SmileStyle.ARC, blushAlpha = 0.75f,
        desc = "Rambut pink twin-tail • mata cokelat bulat besar • pita merah • blush kuat"
    ),
    "desain" to AgentLook(
        agentName = "Dina", shortLabel = "Desain",
        hairStyle = HairStyle.BOB, hairColor = Color(0xFF7E57C2),
        eyeShape = EyeShape.ALMOND, eyeColor = Color(0xFF6A1B9A),
        skinColor = Color(0xFFFFCC9E), outfitColor = Color(0xFFAB47BC),
        accessory = Accessory.HAIRCLIP, browStyle = BrowStyle.STRAIGHT,
        smileStyle = SmileStyle.CAT, blushAlpha = 0.55f,
        desc = "Bob ungu • mata ungu sipit manis • jepit rambut • senyum kucing"
    ),
    "suara" to AgentLook(
        agentName = "Sora", shortLabel = "Suara",
        hairStyle = HairStyle.LONG, hairColor = Color(0xFF212121),
        eyeShape = EyeShape.ROUND, eyeColor = Color(0xFF1565C0),
        skinColor = Color(0xFFFFE8CC), outfitColor = Color(0xFF5C6BC0),
        accessory = Accessory.HEADBAND, browStyle = BrowStyle.CURVED,
        smileStyle = SmileStyle.ARC, blushAlpha = 0.35f,
        desc = "Rambut hitam panjang • mata biru bulat besar • bando biru • blush tipis"
    ),
    "animasi" to AgentLook(
        agentName = "Mira", shortLabel = "Animasi",
        hairStyle = HairStyle.BUN, hairColor = Color(0xFF6D4C41),
        eyeShape = EyeShape.ALMOND, eyeColor = Color(0xFF2E7D32),
        skinColor = Color(0xFFFFE0BD), outfitColor = Color(0xFF26A69A),
        accessory = Accessory.GLASSES, browStyle = BrowStyle.STRAIGHT,
        smileStyle = SmileStyle.OPEN, blushAlpha = 0.55f,
        desc = "Sanggul cokelat • mata hijau sipit • kacamata • senyum terbuka"
    ),
    "musik" to AgentLook(
        agentName = "Lala", shortLabel = "Musik",
        hairStyle = HairStyle.PONYTAIL, hairColor = Color(0xFFFFB300),
        eyeShape = EyeShape.ALMOND, eyeColor = Color(0xFF5D4037),
        skinColor = Color(0xFFFFCC9E), outfitColor = Color(0xFFFFCA28),
        accessory = Accessory.BOW, browStyle = BrowStyle.ARCHED,
        smileStyle = SmileStyle.CAT, blushAlpha = 0.75f,
        desc = "Ponytail pirang • mata cokelat sipit • pita biru • blush kuat"
    ),
    "editing" to AgentLook(
        agentName = "Kira", shortLabel = "Editing",
        hairStyle = HairStyle.PIXIE, hairColor = Color(0xFF90A4AE),
        eyeShape = EyeShape.ROUND, eyeColor = Color(0xFF1565C0),
        skinColor = Color(0xFFFFE8CC), outfitColor = Color(0xFF8D6E63),
        accessory = Accessory.STAR_CLIP, browStyle = BrowStyle.CURVED,
        smileStyle = SmileStyle.ARC, blushAlpha = 0.35f,
        desc = "Pixie perak • mata biru bulat besar • jepit bintang • blush tipis"
    ),
    "posting" to AgentLook(
        agentName = "Rani", shortLabel = "Posting",
        hairStyle = HairStyle.BRAIDS, hairColor = Color(0xFF8D6E63),
        eyeShape = EyeShape.ROUND, eyeColor = Color(0xFF2E7D32),
        skinColor = Color(0xFFFFE0BD), outfitColor = Color(0xFFEC407A),
        accessory = Accessory.FLOWER, browStyle = BrowStyle.ARCHED,
        smileStyle = SmileStyle.OPEN, blushAlpha = 0.75f,
        desc = "Kepang cokelat • mata hijau bulat besar • jepit bunga • senyum terbuka"
    ),
    "analitik" to AgentLook(
        agentName = "Tara", shortLabel = "Analitik",
        hairStyle = HairStyle.CURLY, hairColor = Color(0xFF4E342E),
        eyeShape = EyeShape.ROUND, eyeColor = Color(0xFF6A1B9A),
        skinColor = Color(0xFFF7C08A), outfitColor = Color(0xFF42A5F5),
        accessory = Accessory.ROUND_GLASSES, browStyle = BrowStyle.CURVED,
        smileStyle = SmileStyle.ARC, blushAlpha = 0.55f,
        desc = "Rambut ikal cokelat tua • mata ungu bulat besar • kacamata bulat • blush sedang"
    ),
    "keuangan" to AgentLook(
        agentName = "Sari", shortLabel = "Keuangan",
        hairStyle = HairStyle.HIME, hairColor = Color(0xFFC62828),
        eyeShape = EyeShape.ALMOND, eyeColor = Color(0xFF5D4037),
        skinColor = Color(0xFFFFE0BD), outfitColor = Color(0xFF66BB6A),
        accessory = Accessory.AHOGE, browStyle = BrowStyle.STRAIGHT,
        smileStyle = SmileStyle.ARC, blushAlpha = 0.35f,
        desc = "Hime merah • mata cokelat sipit • ahoge • blush tipis"
    ),
    "subscribe" to AgentLook(
        agentName = "Yuna", shortLabel = "Subscribe",
        hairStyle = HairStyle.SIDE_BUN, hairColor = Color(0xFF26A69A),
        eyeShape = EyeShape.ALMOND, eyeColor = Color(0xFF1565C0),
        skinColor = Color(0xFFFFCC9E), outfitColor = Color(0xFFFF7043),
        accessory = Accessory.NONE, browStyle = BrowStyle.CURVED,
        smileStyle = SmileStyle.CAT, blushAlpha = 0.55f,
        desc = "Sanggul samping teal • mata biru sipit • tanpa aksesori • senyum kucing"
    )
)

private fun statusColor(status: DivisionStatus): Color = when (status) {
    DivisionStatus.BEKERJA -> Color(0xFF43A047)
    DivisionStatus.SIAGA -> Color(0xFFFB8C00)
    DivisionStatus.SELESAI -> Color(0xFF1E88E5)
}

private fun statusText(status: DivisionStatus): String = when (status) {
    DivisionStatus.BEKERJA -> "Bekerja"
    DivisionStatus.SIAGA -> "Siaga"
    DivisionStatus.SELESAI -> "Selesai"
}

/** Posisi meja ke-i (2 baris x 5 kolom). */
private fun deskX(col: Int): Float = 70f + col * 180f
private fun deskY(row: Int): Float = 190f + row * 280f

/* ---------------- Layar utama ---------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KantorScreen(store: StudioStore, navController: NavController) {
    var selected by remember { mutableStateOf<Division?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val textMeasurer = rememberTextMeasurer()
    val statuses by store.taskStatuses.collectAsState(initial = emptyMap())

    // Satu jam global 0..1 (4 detik per putaran) — tiap agen mengambil fasenya
    // sendiri dari jam ini, jadi animasinya murah: satu transition untuk 10 agen.
    val transition = rememberInfiniteTransition(label = "kantor-waktu")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waktu"
    )

    ScreenColumn {
        Text("Kantor Lantai 2", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Denah studio dilihat dari atas, ala game The Sims. Para agen chibi sedang bekerja di mejanya — ketuk salah satu meja untuk melihat detail divisi.",
            style = MaterialTheme.typography.bodyMedium
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(Color(0xFF43A047), "Bekerja")
            LegendItem(Color(0xFFFB8C00), "Siaga")
            LegendItem(Color(0xFF1E88E5), "Selesai")
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(VW / VH)
                    .padding(8.dp)
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(Unit) {
                        detectTapGestures { tap ->
                            if (canvasSize == IntSize.Zero) return@detectTapGestures
                            val scale = minOf(canvasSize.width / VW, canvasSize.height / VH)
                            val offX = (canvasSize.width - VW * scale) / 2f
                            val offY = (canvasSize.height - VH * scale) / 2f
                            val vx = (tap.x - offX) / scale
                            val vy = (tap.y - offY) / scale
                            divisions.forEachIndexed { index, division ->
                                val dx = deskX(index % 5)
                                val dy = deskY(index / 5)
                                if (vx in (dx - 8f)..(dx + DESK_W + 8f) &&
                                    vy in (dy - 108f)..(dy + DESK_H + 14f)
                                ) {
                                    selected = division
                                    return@detectTapGestures
                                }
                            }
                        }
                    }
            ) {
                val scale = minOf(size.width / VW, size.height / VH)
                val pen = PlanPen(
                    scale,
                    (size.width - VW * scale) / 2f,
                    (size.height - VH * scale) / 2f
                )
                drawRoom(pen)
                drawLounge(pen)
                divisions.forEachIndexed { index, division ->
                    val look = agentLooks[division.id] ?: agentLooks.values.first()
                    val dx = deskX(index % 5)
                    val dy = deskY(index / 5)
                    // Goyang mengetik (fase beda tiap agen) + kedip (jendela singkat).
                    val bobPhase = (time + index * 0.137f) % 1f
                    val bobY = sin(bobPhase * 2f * PI.toFloat()) * 3f
                    val blinkPhase = (time + index * 0.211f + 0.5f) % 1f
                    val blinkAmount = ((blinkPhase - 0.92f) / 0.08f).coerceIn(0f, 1f)
                    val eyeScale = 1f - 0.85f * sin(blinkAmount * PI.toFloat())
                    drawDesk(pen, dx, dy, division.status, look, bobY, eyeScale)
                }
                // Label nama divisi di bawah tiap meja (ukuran layar asli).
                divisions.forEachIndexed { index, division ->
                    val look = agentLooks[division.id] ?: agentLooks.values.first()
                    val cx = deskX(index % 5) + DESK_W / 2f
                    val labelY = deskY(index / 5) + DESK_H + 10f
                    val layout = textMeasurer.measure(
                        text = look.shortLabel,
                        style = TextStyle(color = Color(0xFF4E342E), fontSize = 11.sp)
                    )
                    drawText(
                        layout,
                        topLeft = Offset(
                            pen.x(cx) - layout.size.width / 2f,
                            pen.y(labelY)
                        )
                    )
                }
            }
        }

        Text(
            "Ketuk salah satu meja untuk membuka detail divisi dan tugasnya.",
            style = MaterialTheme.typography.bodySmall
        )
    }

    val division = selected
    if (division != null) {
        val look = agentLooks[division.id] ?: agentLooks.values.first()
        ModalBottomSheet(onDismissRequest = { selected = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Agen ${look.agentName} — Divisi ${division.name}",
                    style = MaterialTheme.typography.titleMedium
                )
                StatusChip(statusText(division.status))
                Text(look.desc, style = MaterialTheme.typography.bodySmall)
                Text("Tugas berjalan", style = MaterialTheme.typography.titleSmall)
                Text(division.currentTask, style = MaterialTheme.typography.bodyMedium)
                val tasks = agentTasks.filter { it.divisionId == division.id }
                if (tasks.isNotEmpty()) {
                    Text("Antrean tugas", style = MaterialTheme.typography.titleSmall)
                    tasks.forEach { task ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                task.title,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            StatusChip(statuses[task.id] ?: task.defaultStatus)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        selected = null
                        navController.navigate("tugas")
                    }) { Text("Buka Daftar Tugas") }
                    OutlinedButton(onClick = { selected = null }) { Text("Tutup") }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

/* ---------------- Denah ruangan ---------------- */

private fun DrawScope.drawRoom(pen: PlanPen) {
    // Dinding: pita di keempat sisi (gaya denah The Sims).
    drawRect(Color(0xFFD7CCC8), topLeft = Offset(pen.x(0f), pen.y(0f)), size = Size(pen.s(1000f), pen.s(70f)))
    drawRect(Color(0xFFD7CCC8), topLeft = Offset(pen.x(0f), pen.y(70f)), size = Size(pen.s(50f), pen.s(1080f)))
    drawRect(Color(0xFFD7CCC8), topLeft = Offset(pen.x(950f), pen.y(70f)), size = Size(pen.s(50f), pen.s(1080f)))
    drawRect(Color(0xFFD7CCC8), topLeft = Offset(pen.x(0f), pen.y(1150f)), size = Size(pen.s(1000f), pen.s(50f)))

    // Lantai kayu: ubin papan catur 10 x 12.
    val tile = 90f
    for (row in 0 until 12) {
        for (col in 0 until 10) {
            val color = if ((row + col) % 2 == 0) Color(0xFFE9D8A6) else Color(0xFFDCC48F)
            drawRect(
                color,
                topLeft = Offset(pen.x(50f + col * tile), pen.y(70f + row * tile)),
                size = Size(pen.s(tile), pen.s(tile))
            )
        }
    }
    // Garis tepi lantai.
    drawRect(
        Color(0xFFA1887F),
        topLeft = Offset(pen.x(50f), pen.y(70f)),
        size = Size(pen.s(900f), pen.s(1080f)),
        style = Stroke(width = pen.s(3f))
    )

    // Jendela di dinding atas.
    listOf(160f, 445f, 730f).forEach { wx ->
        drawRoundRect(
            Color(0xFFB3E5FC),
            topLeft = Offset(pen.x(wx), pen.y(13f)),
            size = Size(pen.s(110f), pen.s(44f)),
            cornerRadius = CornerRadius(pen.s(6f), pen.s(6f))
        )
        drawRoundRect(
            Color(0xFF8D6E63),
            topLeft = Offset(pen.x(wx), pen.y(13f)),
            size = Size(pen.s(110f), pen.s(44f)),
            cornerRadius = CornerRadius(pen.s(6f), pen.s(6f)),
            style = Stroke(width = pen.s(3f))
        )
        drawLine(
            Color.White,
            Offset(pen.x(wx + 55f), pen.y(13f)),
            Offset(pen.x(wx + 55f), pen.y(57f)),
            strokeWidth = pen.s(2f)
        )
        drawLine(
            Color.White,
            Offset(pen.x(wx), pen.y(35f)),
            Offset(pen.x(wx + 110f), pen.y(35f)),
            strokeWidth = pen.s(2f)
        )
        drawRect(
            Color(0xFFBCAAA4),
            topLeft = Offset(pen.x(wx - 8f), pen.y(57f)),
            size = Size(pen.s(126f), pen.s(8f))
        )
    }

    // Pintu di dinding kiri (turun ke Lantai 1).
    drawRect(
        Color(0xFF8D6E63),
        topLeft = Offset(pen.x(10f), pen.y(560f)),
        size = Size(pen.s(30f), pen.s(96f))
    )
    drawCircle(Color(0xFFFFD54F), center = Offset(pen.x(34f), pen.y(608f)), radius = pen.s(3.5f))
}

private fun DrawScope.drawLounge(pen: PlanPen) {
    // Karpet ruang santai.
    drawRoundRect(
        Color(0xFFF8BBD0),
        topLeft = Offset(pen.x(250f), pen.y(640f)),
        size = Size(pen.s(500f), pen.s(210f)),
        cornerRadius = CornerRadius(pen.s(24f), pen.s(24f))
    )
    drawRoundRect(
        Color(0xFFF06292),
        topLeft = Offset(pen.x(262f), pen.y(652f)),
        size = Size(pen.s(476f), pen.s(186f)),
        cornerRadius = CornerRadius(pen.s(18f), pen.s(18f)),
        style = Stroke(width = pen.s(2f))
    )
    // Sofa + bantal.
    drawRoundRect(
        Color(0xFF00897B),
        topLeft = Offset(pen.x(300f), pen.y(665f)),
        size = Size(pen.s(400f), pen.s(64f)),
        cornerRadius = CornerRadius(pen.s(18f), pen.s(18f))
    )
    drawRoundRect(
        Color(0xFF26A69A),
        topLeft = Offset(pen.x(315f), pen.y(678f)),
        size = Size(pen.s(180f), pen.s(40f)),
        cornerRadius = CornerRadius(pen.s(10f), pen.s(10f))
    )
    drawRoundRect(
        Color(0xFF26A69A),
        topLeft = Offset(pen.x(505f), pen.y(678f)),
        size = Size(pen.s(180f), pen.s(40f)),
        cornerRadius = CornerRadius(pen.s(10f), pen.s(10f))
    )
    // Meja kopi + buku + cangkir.
    drawRoundRect(
        Color(0xFFA67C52),
        topLeft = Offset(pen.x(420f), pen.y(758f)),
        size = Size(pen.s(160f), pen.s(48f)),
        cornerRadius = CornerRadius(pen.s(10f), pen.s(10f))
    )
    drawRect(
        Color(0xFFEF5350),
        topLeft = Offset(pen.x(445f), pen.y(772f)),
        size = Size(pen.s(40f), pen.s(20f))
    )
    drawCircle(Color.White, center = Offset(pen.x(560f), pen.y(782f)), radius = pen.s(8f))
    // Tanaman hias di dua sudut bawah.
    drawPlant(pen, 110f, 960f)
    drawPlant(pen, 890f, 960f)
}

private fun DrawScope.drawPlant(pen: PlanPen, px: Float, pyTop: Float) {
    // Daun.
    drawCircle(Color(0xFF66BB6A), center = Offset(pen.x(px - 14f), pen.y(pyTop - 18f)), radius = pen.s(14f))
    drawCircle(Color(0xFF66BB6A), center = Offset(pen.x(px + 14f), pen.y(pyTop - 18f)), radius = pen.s(14f))
    drawCircle(Color(0xFF43A047), center = Offset(pen.x(px), pen.y(pyTop - 28f)), radius = pen.s(14f))
    // Pot.
    val pot = Path().apply {
        moveTo(pen.x(px - 22f), pen.y(pyTop))
        lineTo(pen.x(px + 22f), pen.y(pyTop))
        lineTo(pen.x(px + 16f), pen.y(pyTop + 34f))
        lineTo(pen.x(px - 16f), pen.y(pyTop + 34f))
        close()
    }
    drawPath(pot, Color(0xFFA1887F))
    drawRoundRect(
        Color(0xFF8D6E63),
        topLeft = Offset(pen.x(px - 24f), pen.y(pyTop - 6f)),
        size = Size(pen.s(48f), pen.s(10f)),
        cornerRadius = CornerRadius(pen.s(4f), pen.s(4f))
    )
}

/* ---------------- Meja + agen ---------------- */

private fun DrawScope.drawDesk(
    pen: PlanPen,
    x: Float,
    y: Float,
    status: DivisionStatus,
    look: AgentLook,
    bobY: Float,
    eyeScale: Float
) {
    val cx = x + DESK_W / 2f
    // Kursi (sandaran + dudukan) — mengintip di balik agen.
    drawRoundRect(
        Color(0xFF78909C),
        topLeft = Offset(pen.x(cx - 42f), pen.y(y - 56f)),
        size = Size(pen.s(84f), pen.s(16f)),
        cornerRadius = CornerRadius(pen.s(8f), pen.s(8f))
    )
    drawRoundRect(
        Color(0xFF90A4AE),
        topLeft = Offset(pen.x(cx - 28f), pen.y(y - 18f)),
        size = Size(pen.s(56f), pen.s(16f)),
        cornerRadius = CornerRadius(pen.s(7f), pen.s(7f))
    )
    // Agen chibi duduk di balik meja.
    drawChibiAgent(pen, cx, y, look, bobY, eyeScale)
    // Meja kayu (menutupi tubuh bawah agen).
    drawRoundRect(
        Color(0xFF8D6E63),
        topLeft = Offset(pen.x(x), pen.y(y)),
        size = Size(pen.s(DESK_W), pen.s(DESK_H)),
        cornerRadius = CornerRadius(pen.s(10f), pen.s(10f))
    )
    drawRoundRect(
        Color(0xFFBC8A5F),
        topLeft = Offset(pen.x(x + 3f), pen.y(y + 3f)),
        size = Size(pen.s(DESK_W - 6f), pen.s(DESK_H - 6f)),
        cornerRadius = CornerRadius(pen.s(8f), pen.s(8f))
    )
    // Keyboard + mug.
    drawRoundRect(
        Color(0xFFECEFF1),
        topLeft = Offset(pen.x(x + 16f), pen.y(y + 56f)),
        size = Size(pen.s(58f), pen.s(14f)),
        cornerRadius = CornerRadius(pen.s(3f), pen.s(3f))
    )
    drawCircle(Color(0xFFEF5350), center = Offset(pen.x(x + 88f), pen.y(y + 62f)), radius = pen.s(6f))
    // Monitor di ujung kanan meja.
    drawRoundRect(
        Color(0xFF37474F),
        topLeft = Offset(pen.x(x + 104f), pen.y(y + 12f)),
        size = Size(pen.s(40f), pen.s(34f)),
        cornerRadius = CornerRadius(pen.s(4f), pen.s(4f))
    )
    drawRoundRect(
        Color(0xFFB3E5FC),
        topLeft = Offset(pen.x(x + 107f), pen.y(y + 15f)),
        size = Size(pen.s(34f), pen.s(28f)),
        cornerRadius = CornerRadius(pen.s(3f), pen.s(3f))
    )
    drawLine(
        Color(0xFF4FC3F7),
        Offset(pen.x(x + 110f), pen.y(y + 22f)),
        Offset(pen.x(x + 134f), pen.y(y + 22f)),
        strokeWidth = pen.s(2f)
    )
    drawLine(
        Color(0xFF4FC3F7),
        Offset(pen.x(x + 110f), pen.y(y + 29f)),
        Offset(pen.x(x + 128f), pen.y(y + 29f)),
        strokeWidth = pen.s(2f)
    )
    drawRoundRect(
        Color(0xFF37474F),
        topLeft = Offset(pen.x(x + 120f), pen.y(y + 46f)),
        size = Size(pen.s(8f), pen.s(8f)),
        cornerRadius = CornerRadius(pen.s(2f), pen.s(2f))
    )
    // Titik status di sudut kiri atas meja.
    drawCircle(Color.White, center = Offset(pen.x(x + 12f), pen.y(y + 12f)), radius = pen.s(8f))
    drawCircle(statusColor(status), center = Offset(pen.x(x + 12f), pen.y(y + 12f)), radius = pen.s(6f))
}

/* ---------------- Agen chibi waifu ---------------- */

/**
 * Menggambar satu agen chibi di atas meja (deskTop = tepi atas meja).
 * Tinggi total 110 unit virtual; kepala diameter 66 (= 60% tinggi).
 * bobY: goyang naik-turun halus. eyeScale: 1 = mata terbuka, ~0.15 = berkedip.
 */
private fun DrawScope.drawChibiAgent(
    pen: PlanPen,
    cx: Float,
    deskTop: Float,
    look: AgentLook,
    bobY: Float,
    eyeScale: Float
) {
    val ay = deskTop - 100f + bobY // tepi atas agen
    val hy = ay + 34f              // pusat kepala
    val hr = 33f                   // jari-jari kepala
    val hair = look.hairColor

    // --- Rambut belakang (di balik kepala) ---
    when (look.hairStyle) {
        HairStyle.LONG, HairStyle.HIME -> {
            drawRoundRect(
                hair,
                topLeft = Offset(pen.x(cx - 36f), pen.y(hy - 30f)),
                size = Size(pen.s(72f), pen.s(132f)),
                cornerRadius = CornerRadius(pen.s(26f), pen.s(26f))
            )
        }
        HairStyle.CURLY -> {
            drawCircle(hair, center = Offset(pen.x(cx), pen.y(hy + 2f)), radius = pen.s(34f))
            for (i in 0 until 8) {
                val a = i * PI / 4.0
                val px = cx + 30f * cos(a).toFloat()
                val py = hy + 2f + 30f * sin(a).toFloat()
                drawCircle(hair, center = Offset(pen.x(px), pen.y(py)), radius = pen.s(12f))
            }
        }
        else -> {
            drawCircle(hair, center = Offset(pen.x(cx), pen.y(hy + 2f)), radius = pen.s(36f))
        }
    }
    // Ekor / sanggul / kepang (di balik kepala).
    when (look.hairStyle) {
        HairStyle.TWIN_TAIL -> {
            drawCircle(hair, center = Offset(pen.x(cx - 43f), pen.y(hy + 14f)), radius = pen.s(13f))
            drawCircle(hair, center = Offset(pen.x(cx + 43f), pen.y(hy + 14f)), radius = pen.s(13f))
            drawCircle(Color(0xFFE53935), center = Offset(pen.x(cx - 33f), pen.y(hy - 2f)), radius = pen.s(4f))
            drawCircle(Color(0xFFE53935), center = Offset(pen.x(cx + 33f), pen.y(hy - 2f)), radius = pen.s(4f))
        }
        HairStyle.BRAIDS -> {
            drawRoundRect(
                hair,
                topLeft = Offset(pen.x(cx - 50f), pen.y(hy - 2f)),
                size = Size(pen.s(15f), pen.s(56f)),
                cornerRadius = CornerRadius(pen.s(7f), pen.s(7f))
            )
            drawRoundRect(
                hair,
                topLeft = Offset(pen.x(cx + 35f), pen.y(hy - 2f)),
                size = Size(pen.s(15f), pen.s(56f)),
                cornerRadius = CornerRadius(pen.s(7f), pen.s(7f))
            )
        }
        HairStyle.PONYTAIL -> {
            drawCircle(hair, center = Offset(pen.x(cx + 34f), pen.y(hy - 26f)), radius = pen.s(13f))
            drawCircle(Color(0xFFFFD54F), center = Offset(pen.x(cx + 26f), pen.y(hy - 18f)), radius = pen.s(4f))
        }
        HairStyle.BUN -> {
            drawCircle(hair, center = Offset(pen.x(cx), pen.y(hy - 42f)), radius = pen.s(14f))
        }
        HairStyle.SIDE_BUN -> {
            drawCircle(hair, center = Offset(pen.x(cx + 38f), pen.y(hy - 30f)), radius = pen.s(13f))
        }
        else -> { /* BOB, LONG, PIXIE, CURLY, HIME: tanpa ekor tambahan */ }
    }

    // --- Badan kecil (gaun) + lengan ---
    val bodyPath = Path().apply {
        moveTo(pen.x(cx - 20f), pen.y(ay + 64f))
        lineTo(pen.x(cx + 20f), pen.y(ay + 64f))
        lineTo(pen.x(cx + 27f), pen.y(ay + 108f))
        lineTo(pen.x(cx - 27f), pen.y(ay + 108f))
        close()
    }
    drawPath(bodyPath, look.outfitColor)
    val collar = Path().apply {
        moveTo(pen.x(cx - 8f), pen.y(ay + 64f))
        lineTo(pen.x(cx + 8f), pen.y(ay + 64f))
        lineTo(pen.x(cx), pen.y(ay + 73f))
        close()
    }
    drawPath(collar, Color.White)
    // Lengan mungil bertumpu di tepi meja.
    drawOval(
        look.outfitColor,
        topLeft = Offset(pen.x(cx - 30f), pen.y(ay + 78f)),
        size = Size(pen.s(13f), pen.s(24f))
    )
    drawOval(
        look.outfitColor,
        topLeft = Offset(pen.x(cx + 17f), pen.y(ay + 78f)),
        size = Size(pen.s(13f), pen.s(24f))
    )
    drawCircle(look.skinColor, center = Offset(pen.x(cx - 24f), pen.y(ay + 96f)), radius = pen.s(4.5f))
    drawCircle(look.skinColor, center = Offset(pen.x(cx + 24f), pen.y(ay + 96f)), radius = pen.s(4.5f))

    // --- Kepala ---
    drawCircle(look.skinColor, center = Offset(pen.x(cx), pen.y(hy)), radius = pen.s(hr))

    // Poni + helai samping.
    if (look.hairStyle == HairStyle.HIME) {
        // Poni lurus khas hime.
        drawRect(
            hair,
            topLeft = Offset(pen.x(cx - hr), pen.y(hy - 10f)),
            size = Size(pen.s(hr * 2f), pen.s(9f))
        )
    } else {
        // Poni setengah lingkaran di atas dahi.
        drawArc(
            hair,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(pen.x(cx - hr), pen.y(hy - hr)),
            size = Size(pen.s(hr * 2f), pen.s(hr * 2f))
        )
    }
    val strandLen = when (look.hairStyle) {
        HairStyle.BOB -> 26f
        HairStyle.TWIN_TAIL -> 24f
        HairStyle.LONG, HairStyle.HIME -> 48f
        else -> 0f
    }
    if (strandLen > 0f) {
        drawRoundRect(
            hair,
            topLeft = Offset(pen.x(cx - 31f), pen.y(hy - 4f)),
            size = Size(pen.s(9f), pen.s(strandLen)),
            cornerRadius = CornerRadius(pen.s(4f), pen.s(4f))
        )
        drawRoundRect(
            hair,
            topLeft = Offset(pen.x(cx + 22f), pen.y(hy - 4f)),
            size = Size(pen.s(9f), pen.s(strandLen)),
            cornerRadius = CornerRadius(pen.s(4f), pen.s(4f))
        )
    }

    // --- Wajah waifu ---
    // Mata BESAR ekspresif: iris warna + highlight putih + bulu mata atas.
    val eyeW = if (look.eyeShape == EyeShape.ROUND) 11f else 12.5f
    val eyeH = (if (look.eyeShape == EyeShape.ROUND) 15f else 9.5f) * eyeScale
    listOf(cx - 13f, cx + 13f).forEach { ex ->
        val ey = hy + 4f
        drawOval(
            look.eyeColor,
            topLeft = Offset(pen.x(ex - eyeW / 2f), pen.y(ey - eyeH / 2f)),
            size = Size(pen.s(eyeW), pen.s(eyeH.coerceAtLeast(1f)))
        )
        drawCircle(
            Color.White,
            center = Offset(pen.x(ex - 3f), pen.y(ey - 4f * eyeScale)),
            radius = pen.s(2.8f)
        )
        drawCircle(
            Color.White.copy(alpha = 0.8f),
            center = Offset(pen.x(ex + 3.5f), pen.y(ey + 4f)),
            radius = pen.s(1.4f)
        )
        // Bulu mata: busur di atas mata.
        drawArc(
            Color(0xFF3E2723),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(pen.x(ex - eyeW / 2f), pen.y(ey - eyeH / 2f)),
            size = Size(pen.s(eyeW), pen.s(eyeH.coerceAtLeast(1f))),
            style = Stroke(width = pen.s(2.2f), cap = StrokeCap.Round)
        )
        // Alis halus di atas mata.
        val by = hy - 15f
        val lift = when (look.browStyle) {
            BrowStyle.ARCHED -> 5f
            BrowStyle.CURVED -> 3f
            BrowStyle.STRAIGHT -> 0.5f
        }
        val brow = Path().apply {
            moveTo(pen.x(ex - 7f), pen.y(by))
            quadraticBezierTo(pen.x(ex), pen.y(by - lift), pen.x(ex + 7f), pen.y(by))
        }
        drawPath(brow, hair, style = Stroke(width = pen.s(2f), cap = StrokeCap.Round))
    }
    // Hidung mungil hampir tak terlihat.
    drawCircle(
        Color(0xFFE8A87C).copy(alpha = 0.7f),
        center = Offset(pen.x(cx), pen.y(hy + 13f)),
        radius = pen.s(1.4f)
    )
    // Mulut kecil tersenyum manis.
    when (look.smileStyle) {
        SmileStyle.ARC -> {
            drawArc(
                Color(0xFFC25E5E),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(pen.x(cx - 5f), pen.y(hy + 16f)),
                size = Size(pen.s(10f), pen.s(8f)),
                style = Stroke(width = pen.s(2f), cap = StrokeCap.Round)
            )
        }
        SmileStyle.OPEN -> {
            drawArc(
                Color(0xFFA64B4B),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(pen.x(cx - 4.5f), pen.y(hy + 16f)),
                size = Size(pen.s(9f), pen.s(7f))
            )
        }
        SmileStyle.CAT -> {
            drawArc(
                Color(0xFFC25E5E),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(pen.x(cx - 9f), pen.y(hy + 16f)),
                size = Size(pen.s(8f), pen.s(6f)),
                style = Stroke(width = pen.s(1.8f), cap = StrokeCap.Round)
            )
            drawArc(
                Color(0xFFC25E5E),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(pen.x(cx + 1f), pen.y(hy + 16f)),
                size = Size(pen.s(8f), pen.s(6f)),
                style = Stroke(width = pen.s(1.8f), cap = StrokeCap.Round)
            )
        }
    }
    // Pipi merona.
    drawOval(
        Color(0xFFFF9EBB).copy(alpha = look.blushAlpha),
        topLeft = Offset(pen.x(cx - 28f), pen.y(hy + 10f)),
        size = Size(pen.s(11f), pen.s(6.5f))
    )
    drawOval(
        Color(0xFFFF9EBB).copy(alpha = look.blushAlpha),
        topLeft = Offset(pen.x(cx + 17f), pen.y(hy + 10f)),
        size = Size(pen.s(11f), pen.s(6.5f))
    )

    // --- Aksesori ---
    when (look.accessory) {
        Accessory.RIBBON -> drawRibbon(pen, cx + 20f, hy - 30f, Color(0xFFE53935))
        Accessory.BOW -> drawRibbon(pen, cx - 28f, hy - 26f, Color(0xFFEC407A))
        Accessory.HAIRCLIP -> {
            drawRoundRect(
                Color(0xFFFFD54F),
                topLeft = Offset(pen.x(cx - 18f), pen.y(hy - 30f)),
                size = Size(pen.s(14f), pen.s(5f)),
                cornerRadius = CornerRadius(pen.s(2.5f), pen.s(2.5f))
            )
        }
        Accessory.STAR_CLIP -> {
            drawPath(starPath(pen.x(cx + 18f), pen.y(hy - 28f), pen.s(8f), pen.s(3.5f)), Color(0xFFFFD54F))
        }
        Accessory.FLOWER -> {
            for (i in 0 until 5) {
                val a = i * 2f * PI.toFloat() / 5f
                drawCircle(
                    Color(0xFFF06292),
                    center = Offset(pen.x(cx + 24f + 5f * cos(a)), pen.y(hy - 26f + 5f * sin(a))),
                    radius = pen.s(3.5f)
                )
            }
            drawCircle(Color(0xFFFFD54F), center = Offset(pen.x(cx + 24f), pen.y(hy - 26f)), radius = pen.s(2.5f))
        }
        Accessory.HEADBAND -> {
            drawArc(
                Color(0xFF5C6BC0),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(pen.x(cx - 32f), pen.y(hy - 34f)),
                size = Size(pen.s(64f), pen.s(64f)),
                style = Stroke(width = pen.s(4.5f), cap = StrokeCap.Round)
            )
        }
        Accessory.GLASSES -> drawGlasses(pen, cx, hy + 4f, 8.5f, Color(0xFF37474F), 2f)
        Accessory.ROUND_GLASSES -> drawGlasses(pen, cx, hy + 4f, 9.5f, Color(0xFF8D6E63), 1.8f)
        Accessory.AHOGE -> {
            val strand = Path().apply {
                moveTo(pen.x(cx), pen.y(hy - 33f))
                quadraticBezierTo(pen.x(cx + 3f), pen.y(hy - 48f), pen.x(cx + 11f), pen.y(hy - 52f))
            }
            drawPath(strand, hair, style = Stroke(width = pen.s(2.5f), cap = StrokeCap.Round))
        }
        Accessory.NONE -> { /* tanpa aksesori */ }
    }
}

/** Pita kecil: dua segitiga + simpul tengah. */
private fun DrawScope.drawRibbon(pen: PlanPen, cx: Float, cy: Float, color: Color) {
    val left = Path().apply {
        moveTo(pen.x(cx), pen.y(cy))
        lineTo(pen.x(cx - 12f), pen.y(cy - 8f))
        lineTo(pen.x(cx - 12f), pen.y(cy + 8f))
        close()
    }
    val right = Path().apply {
        moveTo(pen.x(cx), pen.y(cy))
        lineTo(pen.x(cx + 12f), pen.y(cy - 8f))
        lineTo(pen.x(cx + 12f), pen.y(cy + 8f))
        close()
    }
    drawPath(left, color)
    drawPath(right, color)
    drawCircle(color, center = Offset(pen.x(cx), pen.y(cy)), radius = pen.s(3.5f))
}

/** Kacamata: dua lensa bundar + jembatan + gagang. */
private fun DrawScope.drawGlasses(
    pen: PlanPen,
    cx: Float,
    ey: Float,
    radius: Float,
    color: Color,
    stroke: Float
) {
    listOf(cx - 13f, cx + 13f).forEach { ex ->
        drawCircle(
            color,
            center = Offset(pen.x(ex), pen.y(ey)),
            radius = pen.s(radius),
            style = Stroke(width = pen.s(stroke))
        )
    }
    drawLine(
        color,
        Offset(pen.x(cx - 5f), pen.y(ey)),
        Offset(pen.x(cx + 5f), pen.y(ey)),
        strokeWidth = pen.s(stroke)
    )
    drawLine(
        color,
        Offset(pen.x(cx - 21f), pen.y(ey)),
        Offset(pen.x(cx - 28f), pen.y(ey - 2f)),
        strokeWidth = pen.s(stroke)
    )
    drawLine(
        color,
        Offset(pen.x(cx + 21f), pen.y(ey)),
        Offset(pen.x(cx + 28f), pen.y(ey - 2f)),
        strokeWidth = pen.s(stroke)
    )
}

/** Bintang 5 sudut untuk jepit bintang. */
private fun starPath(cx: Float, cy: Float, outerR: Float, innerR: Float): Path {
    val path = Path()
    for (i in 0 until 10) {
        val angle = -PI / 2.0 + i * PI / 5.0
        val r = if (i % 2 == 0) outerR else innerR
        val px = cx + (r * cos(angle)).toFloat()
        val py = cy + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    return path
}
