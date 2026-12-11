package com.han.musemulti

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

val Context.dataStore by preferencesDataStore(name = "muse_accounts")

data class MuseAccount(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

class AccountStore(private val context: Context) {
    private val key = stringPreferencesKey("accounts_json")

    // Format per baris: id \t name \t createdAt  (nama tidak boleh mengandung tab/baris baru)
    private fun encode(list: List<MuseAccount>): String =
        list.joinToString("\n") { "${it.id}\t${it.name.replace("\t", " ").replace("\n", " ")}\t${it.createdAt}" }

    private fun decode(raw: String?): List<MuseAccount> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val parts = line.split("\t")
            if (parts.size < 3) null else MuseAccount(
                id = parts[0],
                name = parts[1],
                createdAt = parts[2].toLongOrNull() ?: 0L
            )
        }
    }

    val accounts: Flow<List<MuseAccount>> = context.dataStore.data.map { prefs ->
        decode(prefs[key])
    }

    suspend fun add(name: String): MuseAccount {
        val account = MuseAccount(name = name.trim())
        context.dataStore.edit { prefs ->
            val current = decode(prefs[key])
            prefs[key] = encode(current + account)
        }
        return account
    }

    suspend fun remove(account: MuseAccount) {
        context.dataStore.edit { prefs ->
            val current = decode(prefs[key])
            prefs[key] = encode(current.filterNot { it.id == account.id })
        }
    }
}
