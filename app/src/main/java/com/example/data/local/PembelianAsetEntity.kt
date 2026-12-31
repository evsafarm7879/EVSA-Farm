package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class KategoriAset(
    val kode: String,
    val label: String,
    val satuanLabel: String,
    val placeholderNama: String,
) {
    AYAM(
        kode = "AYAM",
        label = "Pembelian Ayam",
        satuanLabel = "ekor",
        placeholderNama = "Contoh: Ayam petelur pullet",
    ),
    KANDANG(
        kode = "KANDANG",
        label = "Pembelian Kandang",
        satuanLabel = "unit",
        placeholderNama = "Contoh: Kandang baterai / bambu",
    );

    companion object {
        fun fromKode(kode: String): KategoriAset =
            entries.find { it.kode == kode } ?: AYAM
    }
}

@Entity(
    tableName = "pembelian_aset",
    indices = [
        Index(value = ["tanggal"]),
        Index(value = ["kategori"]),
    ],
)
data class PembelianAsetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tanggal: String, // ISO YYYY-MM-DD
    val kategori: String, // "AYAM" or "KANDANG"
    @ColumnInfo(name = "nama_item") val namaItem: String,
    val jumlah: Int,
    @ColumnInfo(name = "harga_satuan") val hargaSatuan: Int,
    @ColumnInfo(name = "total_harga") val totalHarga: Int,
    val penjual: String = "",
    val catatan: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
) {
    val kategoriEnum: KategoriAset
        get() = KategoriAset.fromKode(kategori)

    fun formatJumlah(): String = "$jumlah ${kategoriEnum.satuanLabel}"
}
