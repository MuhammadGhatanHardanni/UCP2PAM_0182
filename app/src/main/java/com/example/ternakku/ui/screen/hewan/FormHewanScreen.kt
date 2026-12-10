package com.example.ternakku.ui.screen.hewan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.ternakku.viewmodel.HewanUiState
import java.time.Instant
import java.time.LocalDate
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

    val jenisOptions = listOf("Sapi", "Kambing", "Domba", "Kerbau", "Ayam", "Bebek", "Kelinci")
    val isAlreadySold = isEditMode &&
        uiState.selectedHewan?.id == hewanId &&
        uiState.selectedHewan.status.equals("terjual", ignoreCase = true)
    val dateInteractionSource = remember { MutableInteractionSource() }

    LaunchedEffect(dateInteractionSource, uiState.isSubmitting) {
        dateInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release && !uiState.isSubmitting) {
                showDatePicker = true
            }
        }
    }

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
        val today = remember { LocalDate.now() }
        val minDate = remember(today) { today.minusYears(15) }
        val minDateMillis = remember(minDate) {
            minDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val maxDateMillis = remember(today) {
            today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(
            yearRange = minDate.year..today.year,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis in minDateMillis..maxDateMillis
                }

                override fun isSelectableYear(year: Int): Boolean {
                    return year in minDate.year..today.year
                }
            }
        )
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

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Ternak" else "Tambah Ternak",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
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
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            if (!uiState.errorMessage.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            OutlinedTextField(
                value = nama,
                onValueChange = {
                    nama = it
                    if (uiState.errorMessage != null) onClearMessages()
                },
                label = { Text("Nama Hewan") },
                singleLine = true,
                enabled = !uiState.isSubmitting,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = jenis,
                onValueChange = {
                    jenis = it
                    if (uiState.errorMessage != null) onClearMessages()
                },
                label = { Text("Jenis Hewan") },
                placeholder = { Text("Contoh: Sapi, Kambing, Ayam") },
                singleLine = true,
                enabled = !uiState.isSubmitting,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                jenisOptions.forEach { option ->
                    val isSelected = jenis.trim().equals(option, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            jenis = option
                            if (uiState.errorMessage != null) onClearMessages()
                        },
                        label = { Text(option) },
                        enabled = !uiState.isSubmitting,
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val parsedHargaLong = harga.trim().toLongOrNull()
            OutlinedTextField(
                value = harga,
                onValueChange = { input ->
                    harga = input.filter { it.isDigit() }.take(10)
                    if (uiState.errorMessage != null) onClearMessages()
                },
                label = { Text("Harga (Rp)") },
                supportingText = {
                    when {
                        parsedHargaLong != null && parsedHargaLong > 2_000_000_000L -> {
                            Text(
                                text = "Maksimal Rp 2.000.000.000",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        parsedHargaLong != null && parsedHargaLong > 0L -> {
                            Text(
                                text = formatRupiah(parsedHargaLong.toInt()),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        else -> {
                            Text("Masukkan angka bulat tanpa titik/koma")
                        }
                    }
                },
                singleLine = true,
                enabled = !uiState.isSubmitting,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = {},
                readOnly = true,
                interactionSource = dateInteractionSource,
                label = { Text("Tanggal Lahir (Opsional)") },
                placeholder = { Text("Pilih tanggal lahir") },
                trailingIcon = {
                    Row {
                        if (tanggalLahir.isNotEmpty()) {
                            IconButton(
                                onClick = { tanggalLahir = "" },
                                enabled = !uiState.isSubmitting
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Kosongkan")
                            }
                        }
                        IconButton(
                            onClick = { showDatePicker = true },
                            enabled = !uiState.isSubmitting
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "Pilih tanggal",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                singleLine = true,
                enabled = !uiState.isSubmitting,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Status Ketersediaan",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusOptionTile(
                    label = "Tersedia",
                    selected = status == "tersedia",
                    enabled = !uiState.isSubmitting && !isAlreadySold,
                    activeBg = StatusAvailableBg,
                    activeContent = StatusAvailableText,
                    onClick = { status = "tersedia" },
                    modifier = Modifier.weight(1f)
                )
                StatusOptionTile(
                    label = "Terjual",
                    selected = status == "terjual",
                    enabled = !uiState.isSubmitting,
                    activeBg = StatusSoldBg,
                    activeContent = StatusSoldText,
                    onClick = { status = "terjual" },
                    modifier = Modifier.weight(1f)
                )
            }

            if (isAlreadySold) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Hewan yang sudah terjual tidak dapat diubah kembali menjadi tersedia.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (hewanId != null) {
                        onSubmitUpdate(hewanId, nama, jenis, tanggalLahir, harga, status)
                    } else {
                        onSubmitCreate(nama, jenis, tanggalLahir, harga, status)
                    }
                },
                enabled = !uiState.isSubmitting,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = if (isEditMode) "Simpan Perubahan" else "Simpan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatusOptionTile(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    activeBg: Color,
    activeContent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentAlpha = if (enabled) 1f else 0.45f
    Surface(
        modifier = modifier.clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = when {
            selected -> activeBg
            !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            else -> MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) {
                activeContent
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = if (enabled) 0.55f else 0.3f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = (if (selected) activeContent else MaterialTheme.colorScheme.onSurfaceVariant)
                    .copy(alpha = contentAlpha),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = (if (selected) activeContent else MaterialTheme.colorScheme.onSurfaceVariant)
                    .copy(alpha = contentAlpha)
            )
        }
    }
}
