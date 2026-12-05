package com.kantoranimasi.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kantor_animasi")

/** Penyimpanan lokal: saldo tabungan, keputusan laporan, dan status tugas agen. */
class StudioStore(private val context: Context) {

    companion object {
        private val BALANCE = longPreferencesKey("tabungan_balance")
        private val DECISIONS = stringPreferencesKey("report_decisions")
        private val TASK_STATUS = stringPreferencesKey("task_status")
    }

    val balance: Flow<Long> = context.dataStore.data.map { it[BALANCE] ?: 0L }

    val decisions: Flow<Map<String, String>> =
        context.dataStore.data.map { parsePairs(it[DECISIONS].orEmpty()) }

    val taskStatuses: Flow<Map<String, String>> =
        context.dataStore.data.map { parsePairs(it[TASK_STATUS].orEmpty()) }

    suspend fun addDeposit(amount: Long) {
        context.dataStore.edit { prefs ->
            prefs[BALANCE] = (prefs[BALANCE] ?: 0L) + amount
        }
    }

    suspend fun resetBalance() {
        context.dataStore.edit { prefs -> prefs[BALANCE] = 0L }
    }

    suspend fun decideReport(id: String, decision: String) {
        context.dataStore.edit { prefs ->
            val map = parsePairs(prefs[DECISIONS].orEmpty()).toMutableMap()
            map[id] = decision
            prefs[DECISIONS] = map.entries.joinToString(";") { "${it.key}=${it.value}" }
        }
    }

    suspend fun setTaskStatus(id: String, status: String) {
        context.dataStore.edit { prefs ->
            val map = parsePairs(prefs[TASK_STATUS].orEmpty()).toMutableMap()
            map[id] = status
            prefs[TASK_STATUS] = map.entries.joinToString(";") { "${it.key}=${it.value}" }
        }
    }

    private fun parsePairs(raw: String): Map<String, String> =
        raw.split(";").mapNotNull { part ->
            val kv = part.split("=", limit = 2)
            if (kv.size == 2 && kv[0].isNotBlank()) kv[0] to kv[1] else null
        }.toMap()
}
