package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class PaketPenjualanTelur(
    val kode: String,
    val label: String,
    val shortLabel: String,
    val hargaSatuan: Int,
    val detailText: String,
) {
    ECER_3(
        kode = "ECER_3",
        label = "Eceran (3 butir)",
        shortLabel = "3 butir",
        hargaSatuan = 5_000,
        detailText = "Per 3 butir",
    ),
    QUARTER_KG(
        kode = "QUARTER_KG",
        label = "¼ kg",
        shortLabel = "¼ kg",
        hargaSatuan = 7_000,
        detailText = "250 gram",
    ),
    HALF_KG(
        kode = "HALF_KG",
        label = "½ kg",
        shortLabel = "½ kg",
        hargaSatuan = 13_000,
        detailText = "500 gram",
    ),
    ONE_KG(
        kode = "ONE_KG",
        label = "1 kg",
        shortLabel = "1 kg",
        hargaSatuan = 25_000,
        detailText = "1.000 gram",
    );

    companion object {
        fun fromKode(kode: String): PaketPenjualanTelur =
            entries.find { it.kode == kode } ?: ECER_3
    }
}

@Entity(
    tableName = "penjualan_telur",
    indices = [
        Index(value = ["tanggal"]),
    ],
)
data class PenjualanTelurEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tanggal: String, // ISO YYYY-MM-DD
    @ColumnInfo(name = "paket_kode") val paketKode: String,
    @ColumnInfo(name = "paket_label") val paketLabel: String,
    @ColumnInfo(name = "jumlah_paket") val jumlahPaket: Int,
    @ColumnInfo(name = "harga_satuan") val hargaSatuan: Int,
    @ColumnInfo(name = "total_harga") val totalHarga: Int,
    @ColumnInfo(name = "nama_pembeli") val namaPembeli: String = "",
    val catatan: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
)
