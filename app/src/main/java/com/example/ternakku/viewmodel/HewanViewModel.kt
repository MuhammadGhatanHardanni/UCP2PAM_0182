package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.ApiResult
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeParseException

enum class StatusFilter(val label: String) {
    SEMUA("Semua"),
    TERSEDIA("Tersedia"),
    TERJUAL("Terjual")
}

data class HewanUiState(
    val allHewan: List<HewanDto> = emptyList(),
    val searchQuery: String = "",
    val statusFilter: StatusFilter = StatusFilter.SEMUA,
    val selectedHewan: HewanDto? = null,
    val isLoadingList: Boolean = false,
    val isLoadingDetail: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val actionCompleted: Boolean = false,
    val sessionExpired: Boolean = false
) {
    val filteredHewan: List<HewanDto>
        get() {
            val query = searchQuery.trim().lowercase()
            return allHewan.filter { hewan ->
                val matchStatus = when (statusFilter) {
                    StatusFilter.SEMUA -> true
                    StatusFilter.TERSEDIA -> hewan.status.equals("tersedia", ignoreCase = true)
                    StatusFilter.TERJUAL -> hewan.status.equals("terjual", ignoreCase = true)
                }
                val matchQuery = query.isEmpty() ||
                    hewan.nama.lowercase().contains(query) ||
                    hewan.jenis.lowercase().contains(query) ||
                    hewan.status.lowercase().contains(query)
                matchStatus && matchQuery
            }
        }

    val totalCount: Int get() = allHewan.size
    val tersediaCount: Int get() = allHewan.count { it.status.equals("tersedia", ignoreCase = true) }
    val terjualCount: Int get() = allHewan.count { it.status.equals("terjual", ignoreCase = true) }
}

class HewanViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    fun loadAllHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingList = true, errorMessage = null) }
            when (val result = hewanRepository.getAllHewan()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoadingList = false,
                            allHewan = result.data
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingList = false,
                            errorMessage = result.message,
                            sessionExpired = result.isUnauthorized
                        )
                    }
                }
            }
        }
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDetail = true, errorMessage = null) }
            when (val result = hewanRepository.getHewanById(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoadingDetail = false,
                            selectedHewan = result.data
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingDetail = false,
                            errorMessage = result.message,
                            sessionExpired = result.isUnauthorized
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onStatusFilterChange(filter: StatusFilter) {
        _uiState.update { it.copy(statusFilter = filter) }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val request = validateAndBuildRequest(nama, jenis, tanggalLahir, hargaText, status) ?: return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null, actionCompleted = false)
            }
            when (val result = hewanRepository.createHewan(request)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "Data hewan berhasil ditambahkan.",
                            actionCompleted = true
                        )
                    }
                    loadAllHewan()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message,
                            sessionExpired = result.isUnauthorized
                        )
                    }
                }
            }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val existingHewan = _uiState.value.selectedHewan?.takeIf { it.id == id }
            ?: _uiState.value.allHewan.find { it.id == id }
        val isAlreadySold = existingHewan?.status.equals("terjual", ignoreCase = true)
        if (isAlreadySold && status.trim().equals("tersedia", ignoreCase = true)) {
            _uiState.update {
                it.copy(errorMessage = "Hewan yang sudah terjual tidak dapat diubah kembali menjadi tersedia.")
            }
            return
        }

        val request = validateAndBuildRequest(nama, jenis, tanggalLahir, hargaText, status) ?: return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null, actionCompleted = false)
            }
            when (val result = hewanRepository.updateHewan(id, request)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedHewan = result.data,
                            successMessage = "Data hewan berhasil diperbarui.",
                            actionCompleted = true
                        )
                    }
                    loadAllHewan()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message,
                            sessionExpired = result.isUnauthorized
                        )
                    }
                }
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null, actionCompleted = false)
            }
            when (val result = hewanRepository.deleteHewan(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedHewan = null,
                            successMessage = result.data,
                            actionCompleted = true
                        )
                    }
                    loadAllHewan()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message,
                            sessionExpired = result.isUnauthorized
                        )
                    }
                }
            }
        }
    }

    private fun validateAndBuildRequest(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ): HewanRequest? {
        val cleanNama = nama.trim()
        val cleanJenis = jenis.trim()
        val cleanTanggal = tanggalLahir.trim()
        val cleanHarga = hargaText.trim().replace(".", "").replace(",", "")
        val parsedHargaLong = cleanHarga.toLongOrNull()
        val cleanStatus = status.trim().lowercase()
        val parsedDate = if (cleanTanggal.isNotEmpty()) parseIsoDate(cleanTanggal) else null
        val today = LocalDate.now()
        val minBirthDate = today.minusYears(MAX_AGE_YEARS)

        val error = when {
            cleanNama.isBlank() -> "Nama hewan wajib diisi."
            cleanNama.length < 2 -> "Nama hewan minimal 2 karakter."
            !LETTERS_AND_SPACES_REGEX.matches(cleanNama) ->
                "Nama hewan hanya boleh berisi huruf dan spasi."
            cleanJenis.isBlank() -> "Jenis hewan wajib diisi."
            cleanJenis.length < 2 -> "Jenis hewan minimal 2 karakter."
            !LETTERS_AND_SPACES_REGEX.matches(cleanJenis) ->
                "Jenis hewan hanya boleh berisi huruf dan spasi."
            parsedHargaLong == null || parsedHargaLong <= 0L -> "Harga harus berupa angka lebih dari 0."
            parsedHargaLong > MAX_HARGA -> "Harga maksimal Rp 2.000.000.000."
            cleanTanggal.isNotEmpty() && parsedDate == null ->
                "Format tanggal lahir harus YYYY-MM-DD (contoh: 2024-05-10)."
            parsedDate != null && parsedDate.isAfter(today) ->
                "Tanggal lahir tidak boleh melebihi hari ini."
            parsedDate != null && parsedDate.isBefore(minBirthDate) ->
                "Tanggal lahir maksimal 15 tahun ke belakang."
            cleanStatus != "tersedia" && cleanStatus != "terjual" ->
                "Status harus 'tersedia' atau 'terjual'."
            else -> null
        }

        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return null
        }

        return HewanRequest(
            nama = cleanNama,
            jenis = cleanJenis,
            tanggalLahir = cleanTanggal.ifEmpty { null },
            harga = parsedHargaLong!!.toInt(),
            status = cleanStatus
        )
    }

    private fun parseIsoDate(dateText: String): LocalDate? {
        return try {
            LocalDate.parse(dateText)
        } catch (_: DateTimeParseException) {
            null
        }
    }

    companion object {
        private const val MAX_HARGA = 2_000_000_000L
        private const val MAX_AGE_YEARS = 15L
        private val LETTERS_AND_SPACES_REGEX = Regex("^[a-zA-Z\\s]+$")
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun consumeActionCompleted() {
        _uiState.update { it.copy(actionCompleted = false) }
    }

    fun consumeSessionExpired() {
        _uiState.update { it.copy(sessionExpired = false) }
    }

    fun clearSelectedHewan() {
        _uiState.update { it.copy(selectedHewan = null) }
    }

    fun resetState() {
        _uiState.value = HewanUiState()
    }
}
