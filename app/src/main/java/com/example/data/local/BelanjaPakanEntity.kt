package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class JenisBelanjaPakan(
    val kode: String,
    val label: String,
    val defaultSatuan: String,
    val kategori: String,
) {
    PUR_GT(
        kode = "PUR_GT",
        label = "Pur GT",
        defaultSatuan = "kg",
        kategori = "Pakan jadi",
    ),
    JAGUNG_GILING(
        kode = "JAGUNG_GILING",
        label = "Jagung Giling",
        defaultSatuan = "kg",
        kategori = "Sumber energi",
    ),
    DEDAK(
        kode = "DEDAK",
        label = "Dedak",
        defaultSatuan = "kg",
        kategori = "Campuran pakan",
    ),
    TEPUNG_IKAN(
        kode = "TEPUNG_IKAN",
        label = "Tepung Ikan",
        defaultSatuan = "kg",
        kategori = "Sumber protein",
    ),
    KALSIUM(
        kode = "KALSIUM",
        label = "Kalsium",
        defaultSatuan = "kg",
        kategori = "Penguat cangkang",
    ),
    VITAMIN(
        kode = "VITAMIN",
        label = "Vitamin",
        defaultSatuan = "sachet",
        kategori = "Suplemen ayam",
    );

    companion object {
        fun fromKode(kode: String): JenisBelanjaPakan =
            entries.find { it.kode == kode } ?: PUR_GT
    }
}

val SATUAN_BELANJA_OPTIONS = listOf("kg", "gram", "karung", "botol", "sachet", "pcs")

@Entity(
    tableName = "belanja_pakan",
    indices = [
        Index(value = ["tanggal"]),
    ],
)
data class BelanjaPakanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tanggal: String, // ISO YYYY-MM-DD
    @ColumnInfo(name = "jenis_kode") val jenisKode: String,
    @ColumnInfo(name = "jenis_label") val jenisLabel: String,
    val jumlah: Double,
    val satuan: String,
    @ColumnInfo(name = "harga_per_kg") val hargaPerKg: Int = 0,
    @ColumnInfo(name = "total_harga") val totalHarga: Int,
    val toko: String = "",
    val catatan: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
) {
    fun formatJumlah(): String {
        val isWhole = jumlah == jumlah.toLong().toDouble()
        val qtyStr = if (isWhole) {
            jumlah.toLong().toString()
        } else {
            String.format(java.util.Locale.forLanguageTag("id-ID"), "%.2f", jumlah)
                .trimEnd('0')
                .trimEnd(',')
        }
        return "$qtyStr $satuan"
    }
}
