package com.example.ternakku.ui.screen.hewan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.viewmodel.HewanUiState
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormHewanScreen(
    hewanId: Int?,
    uiState: HewanUiState,
    onLoadDetail: (Int) -> Unit,
    onSubmitCreate: (nama: String, jenis: String, tanggalLahir: String, harga: String, status: String) -> Unit,
    onSubmitUpdate: (id: Int, nama: String, jenis: String, tanggalLahir: String, harga: String, status: String) -> Unit,
    onActionCompleted: () -> Unit,
    onNavigateBack: () -> Unit,
    onClearMessages: () -> Unit
) {
    val isEditMode = hewanId != null

    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var harga by rememberSaveable { mutableStateOf("") }
    var tanggalLahir by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("tersedia") }
    var hasPrefilled by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val jenisSuggestions = listOf("Sapi", "Kambing", "Domba", "Kerbau", "Ayam")

    LaunchedEffect(hewanId) {
        if (hewanId != null && uiState.selectedHewan?.id != hewanId) {
            onLoadDetail(hewanId)
        }
    }

    LaunchedEffect(uiState.selectedHewan, hewanId) {
        val current = uiState.selectedHewan
        if (isEditMode && !hasPrefilled && current != null && current.id == hewanId) {
            nama = current.nama
            jenis = current.jenis
            harga = current.harga.toString()
            tanggalLahir = current.tanggalLahir.orEmpty()
            status = current.status.lowercase()
            hasPrefilled = true
        }
    }

    LaunchedEffect(uiState.actionCompleted) {
        if (uiState.actionCompleted) {
            onActionCompleted()
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            tanggalLahir = selectedDate.toString() // YYYY-MM-DD
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Data Ternak" else "Tambah Ternak Baru") },
                navigationIcon = {
                    IconButton(onClick = {
                        onClearMessages()
                        onNavigateBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!uiState.errorMessage.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = uiState.errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = nama,
                        onValueChange = {
                            nama = it
                            if (uiState.errorMessage != null) onClearMessages()
                        },
                        label = { Text("Nama Hewan *") },
                        placeholder = { Text("Contoh: Sapi Limosin Jantan") },
                        leadingIcon = { Icon(Icons.Rounded.Pets, contentDescription = null) },
                        singleLine = true,
                        enabled = !uiState.isSubmitting,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = jenis,
                            onValueChange = {
                                jenis = it
                                if (uiState.errorMessage != null) onClearMessages()
                            },
                            label = { Text("Jenis Hewan *") },
                            placeholder = { Text("Contoh: Sapi / Kambing / Domba") },
                            leadingIcon = { Icon(Icons.Rounded.Category, contentDescription = null) },
                            singleLine = true,
                            enabled = !uiState.isSubmitting,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            jenisSuggestions.forEach { suggestion ->
                                SuggestionChip(
                                    onClick = { jenis = suggestion },
                                    label = { Text(suggestion) }
                                )
                            }
                        }
                    }

                    val parsedHargaPreview = harga.trim().toIntOrNull()
                    OutlinedTextField(
                        value = harga,
                        onValueChange = { input ->
                            harga = input.filter { it.isDigit() }
                            if (uiState.errorMessage != null) onClearMessages()
                        },
                        label = { Text("Harga (Rp) *") },
                        placeholder = { Text("Contoh: 25000000") },
                        supportingText = {
                            if (parsedHargaPreview != null && parsedHargaPreview > 0) {
                                Text("Pratinjau: ${formatRupiah(parsedHargaPreview)}")
                            } else {
                                Text("Masukkan angka bulat tanpa titik/koma")
                            }
                        },
                        leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null) },
                        singleLine = true,
                        enabled = !uiState.isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = tanggalLahir,
                        onValueChange = {
                            tanggalLahir = it
                            if (uiState.errorMessage != null) onClearMessages()
                        },
                        label = { Text("Tanggal Lahir (Opsional)") },
                        placeholder = { Text("YYYY-MM-DD (mis. 2024-05-10)") },
                        leadingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = "Pilih tanggal"
                                )
                            }
                        },
                        trailingIcon = {
                            if (tanggalLahir.isNotEmpty()) {
                                IconButton(onClick = { tanggalLahir = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Kosongkan tanggal")
                                }
                            }
                        },
                        supportingText = { Text("Ketuk ikon kalender untuk memilih tanggal") },
                        singleLine = true,
                        enabled = !uiState.isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Pilihan Status (ENUM: tersedia / terjual)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Status Ketersediaan",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = status == "tersedia",
                                onClick = { status = "tersedia" },
                                label = { Text("Tersedia") },
                                enabled = !uiState.isSubmitting
                            )
                            FilterChip(
                                selected = status == "terjual",
                                onClick = { status = "terjual" },
                                label = { Text("Terjual") },
                                enabled = !uiState.isSubmitting
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = {
                            if (hewanId != null) {
                                onSubmitUpdate(hewanId, nama, jenis, tanggalLahir, harga, status)
                            } else {
                                onSubmitCreate(nama, jenis, tanggalLahir, harga, status)
                            }
                        },
                        enabled = !uiState.isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = if (isEditMode) "Simpan Perubahan" else "Simpan Ternak",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
