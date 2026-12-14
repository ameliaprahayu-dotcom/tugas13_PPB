package com.example.tugas13_ppb

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.tugas13_ppb.network.Mahasiswa
import com.example.tugas13_ppb.ui.theme.Tugas13_PPBTheme
import com.example.tugas13_ppb.viewmodel.MahasiswaViewModel

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Tugas13_PPBTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        MahasiswaTopAppBar()
                    },
                ) { innerPadding ->
                    MahasiswaScreen(
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MahasiswaTopAppBar() {
    TopAppBar(
        title = { Text("Aplikasi Data Mahasiswa (CRUD)", fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    )
}

@Composable
fun MahasiswaScreen(
    modifier: Modifier = Modifier,
    viewModel: MahasiswaViewModel = viewModel(),
) {
    MahasiswaContent(
        modifier = modifier,
        isLoading = viewModel.isLoading,
        listMahasiswa = viewModel.listMahasiswa,
        errorMessage = viewModel.errorMessage,
        onSimpan = { mahasiswa, onSuccess ->
            viewModel.simpanMahasiswaBaru(mahasiswa, onSuccess)
        },
        onUpdate = { id, mahasiswa, onSuccess ->
            viewModel.updateMahasiswa(id, mahasiswa, onSuccess)
        },
        onHapus = { id ->
            viewModel.hapusMahasiswa(id)
        },
        onRetry = {
            viewModel.fetchMahasiswa()
        },
    )
}

@Composable
fun MahasiswaContent(
    modifier: Modifier = Modifier,
    isLoading: Boolean,
    listMahasiswa: List<Mahasiswa>,
    errorMessage: String?,
    onSimpan: (Mahasiswa, () -> Unit) -> Unit,
    onUpdate: (String, Mahasiswa, () -> Unit) -> Unit,
    onHapus: (String) -> Unit,
    onRetry: () -> Unit,
) {
    var inputNama by remember { mutableStateOf("") }
    var inputNim by remember { mutableStateOf("") }
    var inputProdi by remember { mutableStateOf("") }
    var inputSemester by remember { mutableStateOf("") }
    var selectedMahasiswaForEdit by remember { mutableStateOf<Mahasiswa?>(null) }

    fun resetForm() {
        inputNama = ""
        inputNim = ""
        inputProdi = ""
        inputSemester = ""
        selectedMahasiswaForEdit = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Form Input (Tambah / Edit Data)
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = if (selectedMahasiswaForEdit == null) "Tambah Data Mahasiswa" else "Edit Data Mahasiswa",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )

                OutlinedTextField(
                    value = inputNama,
                    onValueChange = { inputNama = it },
                    label = { Text("Nama Lengkap") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )

                OutlinedTextField(
                    value = inputNim,
                    onValueChange = { inputNim = it },
                    label = { Text("NIM") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )

                OutlinedTextField(
                    value = inputProdi,
                    onValueChange = { inputProdi = it },
                    label = { Text("Program Studi") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )

                OutlinedTextField(
                    value = inputSemester,
                    onValueChange = { inputSemester = it },
                    label = { Text("Semester") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (selectedMahasiswaForEdit != null) {
                        OutlinedButton(
                            onClick = { resetForm() },
                            modifier = Modifier.padding(end = 8.dp),
                        ) {
                            Text("Batal")
                        }
                    }

                    Button(
                        onClick = {
                            if (inputNama.isNotBlank() && inputNim.isNotBlank()) {
                                if (selectedMahasiswaForEdit == null) {
                                    val newMahasiswa = Mahasiswa(
                                        nama = inputNama,
                                        nim = inputNim,
                                        prodi = inputProdi.ifBlank { "Sistem Informasi" },
                                        semester = inputSemester.ifBlank { "1" },
                                    )
                                    onSimpan(newMahasiswa) {
                                        resetForm()
                                    }
                                } else {
                                    val updatedMahasiswa = selectedMahasiswaForEdit!!.copy(
                                        nama = inputNama,
                                        nim = inputNim,
                                        prodi = inputProdi,
                                        semester = inputSemester,
                                    )
                                    onUpdate(selectedMahasiswaForEdit!!.id, updatedMahasiswa) {
                                        resetForm()
                                    }
                                }
                            }
                        },
                    ) {
                        Text(if (selectedMahasiswaForEdit == null) "Simpan" else "Update")
                    }
                }
            }
        }

        HorizontalDivider()

        Text(
            text = "Daftar Mahasiswa",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )

        // Handling 3 UI States: Loading, Error, Success
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            when {
                isLoading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Memuat data...", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                errorMessage != null -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(48.dp),
                            )
                            Text(
                                text = "Terjadi Kesalahan",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Coba Lagi")
                            }
                        }
                    }
                }

                listMahasiswa.isEmpty() -> {
                    Text(
                        text = "Belum ada data mahasiswa.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(
                            items = listMahasiswa,
                            key = { it.id },
                        ) { item ->
                            MahasiswaItemCard(
                                item = item,
                                onEditClick = {
                                    selectedMahasiswaForEdit = item
                                    inputNama = item.nama
                                    inputNim = item.nim
                                    inputProdi = item.prodi ?: ""
                                    inputSemester = item.semester ?: ""
                                },
                                onDeleteClick = {
                                    onHapus(item.id)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MahasiswaItemCard(
    item: Mahasiswa,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Profile Image using Coil AsyncImage
            val avatarUrl = item.foto.takeIf { !it.isNullOrBlank() }
                ?: "https://api.dicebear.com/7.x/avataaars/svg?seed=${item.nim.ifBlank { item.nama }}"

            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(avatarUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "Foto ${item.nama}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = item.nama.ifBlank { "Tanpa Nama" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "NIM: ${item.nim.ifBlank { "-" }}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "${item.prodi ?: "Sistem Informasi"} | Semester ${item.semester ?: "1"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row {
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MahasiswaItemPreview() {
    Tugas13_PPBTheme {
        MahasiswaItemCard(
            item = Mahasiswa(
                id = "1",
                nama = "Budi Santoso",
                nim = "220101001",
                prodi = "Teknik Informatika",
                semester = "4",
            ),
            onEditClick = {},
            onDeleteClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MahasiswaScreenPreview() {
    Tugas13_PPBTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            MahasiswaContent(
                isLoading = false,
                listMahasiswa = listOf(
                    Mahasiswa(id = "1", nama = "Budi Santoso", nim = "220101001", prodi = "Teknik Informatika", semester = "4"),
                    Mahasiswa(id = "2", nama = "Siti Rahma", nim = "220101002", prodi = "Sistem Informasi", semester = "2"),
                ),
                errorMessage = null,
                onSimpan = { _, _ -> },
                onUpdate = { _, _, _ -> },
                onHapus = {},
                onRetry = {},
            )
        }
    }
}
