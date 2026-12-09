package com.example.ternakku.ui.screen.hewan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.theme.StatusAvailableBg
import com.example.ternakku.ui.theme.StatusAvailableText
import com.example.ternakku.ui.theme.StatusSoldBg
import com.example.ternakku.ui.theme.StatusSoldText
import com.example.ternakku.ui.theme.TealPrimary
import com.example.ternakku.ui.theme.TealPrimaryDarker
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
                            tanggalLahir = selectedDate.toString()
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
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Gradient Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(TealPrimaryDarker, TealPrimary)
                        )
                    )
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 20.dp, top = 8.dp, bottom = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        onClearMessages()
                        onNavigateBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = if (isEditMode) "Edit Data Ternak" else "Tambah Ternak Baru",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Lengkapi informasi katalog hewan di bawah ini",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (!uiState.errorMessage.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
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

                // Section 1: Identitas Hewan
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Identitas Hewan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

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
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = jenis,
                            onValueChange = {
                                jenis = it
                                if (uiState.errorMessage != null) onClearMessages()
                            },
                            label = { Text("Jenis Hewan *") },
                            placeholder = { Text("Sapi / Kambing / Domba") },
                            leadingIcon = { Icon(Icons.Rounded.Category, contentDescription = null) },
                            singleLine = true,
                            enabled = !uiState.isSubmitting,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            jenisSuggestions.forEach { suggestion ->
                                SuggestionChip(
                                    onClick = { jenis = suggestion },
                                    label = { Text(suggestion) },
                                    shape = RoundedCornerShape(50)
                                )
                            }
                        }
                    }
                }

                // Section 2: Harga & Tanggal Lahir
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Harga & Tanggal Lahir",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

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
                                    Text(
                                        text = "Pratinjau: ${formatRupiah(parsedHargaPreview)}",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium
                                    )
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
                            shape = RoundedCornerShape(14.dp),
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
                                        contentDescription = "Pilih tanggal",
                                        tint = MaterialTheme.colorScheme.primary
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
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Section 3: Status Ketersediaan (Selectable Cards)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Status Ketersediaan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatusOptionTile(
                                label = "Tersedia",
                                selected = status == "tersedia",
                                activeBg = StatusAvailableBg,
                                activeContent = StatusAvailableText,
                                onClick = { if (!uiState.isSubmitting) status = "tersedia" },
                                modifier = Modifier.weight(1f)
                            )
                            StatusOptionTile(
                                label = "Terjual",
                                selected = status == "terjual",
                                activeBg = StatusSoldBg,
                                activeContent = StatusSoldText,
                                onClick = { if (!uiState.isSubmitting) status = "terjual" },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (hewanId != null) {
                            onSubmitUpdate(hewanId, nama, jenis, tanggalLahir, harga, status)
                        } else {
                            onSubmitCreate(nama, jenis, tanggalLahir, harga, status)
                        }
                    },
                    enabled = !uiState.isSubmitting,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = if (isEditMode) "Simpan Perubahan" else "Simpan Data Ternak",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun StatusOptionTile(
    label: String,
    selected: Boolean,
    activeBg: Color,
    activeContent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) activeBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) activeContent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) activeContent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) activeContent else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
