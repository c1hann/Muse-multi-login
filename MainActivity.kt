package com.han.musemulti

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = AccountStore(applicationContext)
        setContent {
            MaterialTheme {
                AccountListScreen(
                    store = store,
                    onOpen = { account ->
                        startActivity(
                            Intent(this, MuseWebActivity::class.java).apply {
                                putExtra(MuseWebActivity.EXTRA_ACCOUNT_ID, account.id)
                                putExtra(MuseWebActivity.EXTRA_ACCOUNT_NAME, account.name)
                            }
                        )
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountListScreen(store: AccountStore, onOpen: (MuseAccount) -> Unit) {
    val accounts by store.accounts.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var newName by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Muse Multi Login") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) { Text("+") }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text("Pilih akun Muse yang mau dibuka. Tiap akun login terpisah.")
            Spacer(Modifier.height(16.dp))
            if (accounts.isEmpty()) {
                Text("Belum ada akun. Ketuk + buat nambah akun pertama lu.")
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(accounts) { account ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(account.name, style = MaterialTheme.typography.titleMedium)
                                Text("Ketuk Buka buat login / lanjut sesi akun ini")
                            }
                            Row {
                                Button(onClick = { onOpen(account) }) { Text("Buka") }
                                Spacer(Modifier.width(8.dp))
                                OutlinedButton(onClick = {
                                    scope.launch { store.remove(account) }
                                }) { Text("Hapus") }
                            }
                        }
                    }
                }
            }
        }
        if (showAdd) {
            AlertDialog(
                onDismissRequest = { showAdd = false },
                title = { Text("Tambah akun Muse") },
                text = {
                    Column {
                        Text("Kasih nama buat akun ini, misal: Muse Pribadi, Muse Kerja.")
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text("Nama akun") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        enabled = newName.isNotBlank(),
                        onClick = {
                            scope.launch {
                                store.add(newName)
                                newName = ""
                                showAdd = false
                            }
                        }
                    ) { Text("Tambah") }
                },
                dismissButton = {
                    TextButton(onClick = { showAdd = false }) { Text("Batal") }
                }
            )
        }
    }
}
