package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "produksi_harian",
    foreignKeys = [
        ForeignKey(
            entity = KandangEntity::class,
            parentColumns = ["id"],
            childColumns = ["kandang_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["kandang_id"]),
        Index(value = ["tanggal"]),
    ],
)
data class ProduksiHarianEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "kandang_id") val kandangId: Int,
    val tanggal: String, // ISO YYYY-MM-DD
    val sesi: String, // "Pagi", "Sore", or "Harian"
    @ColumnInfo(name = "telur_utuh") val telurUtuh: Int,
    @ColumnInfo(name = "telur_retak") val telurRetak: Int,
    @ColumnInfo(name = "pakan_gram") val pakanGram: Int,
    @ColumnInfo(name = "ayam_mati") val ayamMati: Int = 0,
    @ColumnInfo(name = "ayam_sakit") val ayamSakit: Int = 0,
    @ColumnInfo(name = "populasi_dikurangi") val populasiDikurangi: Boolean = false,
    val catatan: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
) {
    val totalTelur: Int
        get() = telurUtuh + telurRetak
}

data class ProduksiDenganKandang(
    val id: Long,
    @ColumnInfo(name = "kandang_id") val kandangId: Int,
    @ColumnInfo(name = "nomor_kandang") val nomorKandang: String,
    val tanggal: String,
    val sesi: String,
    @ColumnInfo(name = "telur_utuh") val telurUtuh: Int,
    @ColumnInfo(name = "telur_retak") val telurRetak: Int,
    @ColumnInfo(name = "pakan_gram") val pakanGram: Int,
    @ColumnInfo(name = "ayam_mati") val ayamMati: Int,
    @ColumnInfo(name = "ayam_sakit") val ayamSakit: Int,
    @ColumnInfo(name = "populasi_dikurangi") val populasiDikurangi: Boolean,
    val catatan: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
) {
    val totalTelur: Int
        get() = telurUtuh + telurRetak
}

data class RingkasanHarian(
    val tanggal: String,
    @ColumnInfo(name = "total_utuh") val totalUtuh: Int,
    @ColumnInfo(name = "total_retak") val totalRetak: Int,
    @ColumnInfo(name = "total_pakan") val totalPakan: Int,
    @ColumnInfo(name = "total_mati") val totalMati: Int,
) {
    val totalTelur: Int
        get() = totalUtuh + totalRetak
}
