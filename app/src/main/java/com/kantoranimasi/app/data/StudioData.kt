package com.kantoranimasi.app.data

/** Status kerja sebuah divisi (agen). */
enum class DivisionStatus { SIAGA, BEKERJA, SELESAI }

data class Division(
    val id: String,
    val name: String,
    val iconKey: String,
    val status: DivisionStatus,
    val currentTask: String
)

data class AgentTask(
    val id: String,
    val title: String,
    val divisionId: String,
    val defaultStatus: String, // Menunggu / Dikerjakan / Selesai
    val note: String
)

data class Report(
    val id: String,
    val divisionId: String,
    val title: String,
    val detail: String,
    val date: String
)

data class Episode(
    val id: String,
    val title: String,
    val scenesTotal: Int,
    val scenesDone: Int,
    val status: String,
    val note: String
)

data class PostingItem(
    val id: String,
    val title: String,
    val platform: String,
    val schedule: String,
    val status: String
)

/** 10 divisi studio — keadaan awal mencerminkan studio sungguhan. */
val divisions = listOf(
    Division("naskah", "Naskah", "naskah", DivisionStatus.BEKERJA, "Menulis naskah \"Dua Kurir, Satu Tujuan\""),
    Division("desain", "Desain", "desain", DivisionStatus.SIAGA, "Menunggu naskah Dua Kurir disetujui"),
    Division("suara", "Suara", "suara", DivisionStatus.SIAGA, "Menunggu naskah Dua Kurir disetujui"),
    Division("animasi", "Animasi", "animasi", DivisionStatus.SIAGA, "Menunggu naskah Dua Kurir disetujui"),
    Division("musik", "Musik & SFX", "musik", DivisionStatus.SIAGA, "Menunggu adegan Dua Kurir"),
    Division("editing", "Editing & QC", "editing", DivisionStatus.SELESAI, "Episode Bu Minah selesai diperiksa (420 frame bersih)"),
    Division("posting", "Posting", "posting", DivisionStatus.SIAGA, "Menunggu video Dua Kurir selesai"),
    Division("analitik", "Analitik Penonton", "analitik", DivisionStatus.SIAGA, "Menunggu Facebook terhubung"),
    Division("keuangan", "Keuangan", "keuangan", DivisionStatus.BEKERJA, "Memantau tabungan laptop Rp10 juta"),
    Division("subscribe", "Subscribe & Tayangan", "subscribe", DivisionStatus.SIAGA, "Menunggu episode Dua Kurir terbit")
)

/**
 * Antrean tugas agen. Tugas perdana yang menunggu: revisi naskah
 * episode "Dua Kurir, Satu Tujuan" — ditugaskan ke Divisi Naskah.
 * Revisi ini TIDAK dikerjakan Popal langsung; dikerjakan agen di aplikasi.
 */
val agentTasks = listOf(
    AgentTask(
        id = "tugas-001",
        title = "Revisi naskah episode \"Dua Kurir, Satu Tujuan\"",
        divisionId = "naskah",
        defaultStatus = "Menunggu",
        note = "Detail revisi menyusul dari Produser."
    ),
    AgentTask(
        id = "tugas-002",
        title = "Siapkan sprite tokoh Rian dan Budi (stickman hidup)",
        divisionId = "desain",
        defaultStatus = "Menunggu",
        note = "Gaya stickman yang disetujui: kepala bulat besar, ekspresi dari alis dan mata."
    ),
    AgentTask(
        id = "tugas-003",
        title = "Rekam narasi adegan 1–3 episode Dua Kurir",
        divisionId = "suara",
        defaultStatus = "Menunggu",
        note = "Intonasi Stikilat dipertahankan; mulai setelah naskah disetujui."
    ),
    AgentTask(
        id = "tugas-004",
        title = "Susun jadwal posting Reels episode Bu Minah",
        divisionId = "posting",
        defaultStatus = "Menunggu",
        note = "Aktif setelah akun Facebook Produser terhubung."
    ),
    AgentTask(
        id = "tugas-005",
        title = "Laporan mingguan grafik penonton",
        divisionId = "analitik",
        defaultStatus = "Menunggu",
        note = "Data contoh sampai Facebook terhubung."
    )
)

val reports = listOf(
    Report(
        id = "lap-001",
        divisionId = "naskah",
        title = "Naskah episode \"Dua Kurir, Satu Tujuan\" selesai",
        detail = "10 adegan, ±1.400 kata narasi. Dua kurir, dua jalan, satu tujuan — tanpa menghakimi.",
        date = "5 Des 2026"
    ),
    Report(
        id = "lap-002",
        divisionId = "editing",
        title = "Episode 1 Bu Minah selesai diproduksi",
        detail = "10 adegan, 19,6 menit, 9 bagian HP. 420 frame diperiksa, bersih dari cacat.",
        date = "4 Des 2026"
    ),
    Report(
        id = "lap-003",
        divisionId = "keuangan",
        title = "Tabungan laptop: Rp0 dari Rp10.000.000",
        detail = "Target 3 April 2027. Kebutuhan ±Rp83 ribu/hari bila menabung setiap hari.",
        date = "4 Des 2026"
    )
)

val episodes = listOf(
    Episode(
        id = "ep-01",
        title = "Buku Utang Warung Bu Minah",
        scenesTotal = 10,
        scenesDone = 10,
        status = "Selesai",
        note = "10 adegan, 19,6 menit, 9 bagian HP. Menunggu verdict Produser."
    ),
    Episode(
        id = "ep-02",
        title = "Dua Kurir, Satu Tujuan",
        scenesTotal = 10,
        scenesDone = 0,
        status = "Naskah dalam pengerjaan",
        note = "Antologi cerita kehidupan. Rian si kebut-kebutan dan Budi si hati-hati — ujungnya sama."
    )
)

val postingSchedule = listOf(
    PostingItem("post-01", "Episode Bu Minah — Bagian 1", "Facebook Reels", "Menunggu jadwal", "Draf"),
    PostingItem("post-02", "Episode Bu Minah — Bagian 2", "Facebook Reels", "Menunggu jadwal", "Draf"),
    PostingItem("post-03", "Cuplikan kolase pop-out bioskop", "Facebook", "Menunggu jadwal", "Draf"),
    PostingItem("post-04", "Episode Dua Kurir — Bagian 1", "Facebook Reels", "Setelah video selesai", "Draf")
)

/** Data contoh analitik — jelas berlabel contoh sampai Facebook terhubung. */
val sampleWeeklyViews = listOf(
    "Mgg 1" to 120,
    "Mgg 2" to 340,
    "Mgg 3" to 260,
    "Mgg 4" to 520
)
const val SAMPLE_FOLLOWERS = 87

val lockedStandards = listOf(
    "Gaya tokoh: stickman hidup — kepala bulat besar, ekspresi dari alis dan mata.",
    "Latar berganti sungguhan mengikuti perpindahan tempat cerita.",
    "Shot ±3–6 detik mengikuti frasa; tokoh terus beraksi.",
    "Kamera jauh dan diam; tokoh ±25–28% tinggi frame di shot lebar.",
    "File HP: 854×480, ≤5 MB per bagian, faststart."
)

fun divisionName(id: String): String =
    divisions.firstOrNull { it.id == id }?.name ?: id

const val SAVINGS_TARGET: Long = 10_000_000L
const val SAVINGS_DEADLINE_YEAR = 2027
const val SAVINGS_DEADLINE_MONTH = 4
const val SAVINGS_DEADLINE_DAY = 3
