package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class HewanListResponse(
    val success: Boolean,
    val message: String? = null,
    val data: List<HewanDto> = emptyList()
)

data class HewanDetailResponse(
    val success: Boolean,
    val message: String? = null,
    val data: HewanDto? = null
)

data class DeleteHewanResponse(
    val success: Boolean,
    val message: String? = null
)
