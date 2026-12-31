package com.example.data.repository

import com.example.data.local.BelanjaPakanEntity
import com.example.data.local.EvsaFarmDao
import com.example.data.local.EvsaFarmDatabase
import com.example.data.local.KandangEntity
import com.example.data.local.PembelianAsetEntity
import com.example.data.local.PenjualanTelurEntity
import com.example.data.local.ProduksiDenganKandang
import com.example.data.local.ProduksiHarianEntity
import com.example.data.local.RingkasanHarian
import kotlinx.coroutines.flow.Flow

class FarmRepository(private val dao: EvsaFarmDao) {
    val allKandang: Flow<List<KandangEntity>> = dao.observeAllKandang()
    val allProduksi: Flow<List<ProduksiDenganKandang>> = dao.observeAllProduksi()
    val allPenjualan: Flow<List<PenjualanTelurEntity>> = dao.observeAllPenjualan()
    val allBelanja: Flow<List<BelanjaPakanEntity>> = dao.observeAllBelanja()
    val allPembelianAset: Flow<List<PembelianAsetEntity>> = dao.observeAllPembelianAset()
    val produksiRowCount: Flow<Int> = dao.observeProduksiCount()
    val kandangRowCount: Flow<Int> = dao.observeKandangCount()
    val penjualanRowCount: Flow<Int> = dao.observePenjualanCount()
    val belanjaRowCount: Flow<Int> = dao.observeBelanjaCount()
    val pembelianAsetRowCount: Flow<Int> = dao.observePembelianAsetCount()

    fun produksiByDate(tanggal: String): Flow<List<ProduksiDenganKandang>> =
        dao.observeProduksiByDate(tanggal)

    fun penjualanByDate(tanggal: String): Flow<List<PenjualanTelurEntity>> =
        dao.observePenjualanByDate(tanggal)

    fun belanjaByDate(tanggal: String): Flow<List<BelanjaPakanEntity>> =
        dao.observeBelanjaByDate(tanggal)

    fun ringkasanHarian(kandangId: Int?): Flow<List<RingkasanHarian>> =
        dao.observeRingkasanHarian(kandangId)

    suspend fun ensureSeeded() {
        if (dao.getKandangCount() == 0) {
            dao.insertKandangIgnore(EvsaFarmDatabase.INITIAL_KANDANG_SEED)
        }
    }

    suspend fun isKandangNomorTaken(nomor: String, excludeId: Int = -1): Boolean =
        dao.countKandangByNomor(nomor.trim(), excludeId) > 0

    suspend fun addKandang(nomor: String, jumlahAyam: Int, catatan: String): Int =
        dao.insertNewKandang(nomor, jumlahAyam, catatan)

    suspend fun updateKandang(kandang: KandangEntity) {
        dao.updateKandang(kandang.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteKandang(kandang: KandangEntity) {
        dao.deleteKandang(kandang)
    }

    suspend fun adjustKandangPopulation(kandangId: Int, delta: Int) {
        dao.adjustJumlahAyam(kandangId, delta)
    }

    suspend fun saveProduksi(entry: ProduksiHarianEntity) {
        if (entry.id == 0L) {
            dao.insertProduksiAndAdjustPopulation(entry)
        } else {
            val oldEntry = dao.getProduksiById(entry.id)
            if (oldEntry != null) {
                dao.updateProduksiAndAdjustPopulation(oldEntry, entry)
            } else {
                dao.insertProduksiAndAdjustPopulation(entry.copy(id = 0L))
            }
        }
    }

    suspend fun deleteProduksi(id: Long, restorePopulation: Boolean = true) {
        val entry = dao.getProduksiById(id) ?: return
        dao.deleteProduksiAndRestorePopulation(entry, restorePopulation)
    }

    suspend fun savePenjualan(entry: PenjualanTelurEntity) {
        if (entry.id == 0L) {
            dao.insertPenjualan(entry)
        } else {
            dao.updatePenjualan(entry)
        }
    }

    suspend fun deletePenjualan(entry: PenjualanTelurEntity) {
        dao.deletePenjualan(entry)
    }

    suspend fun saveBelanja(entry: BelanjaPakanEntity) {
        if (entry.id == 0L) {
            dao.insertBelanja(entry)
        } else {
            dao.updateBelanja(entry)
        }
    }

    suspend fun deleteBelanja(entry: BelanjaPakanEntity) {
        dao.deleteBelanja(entry)
    }

    suspend fun savePembelianAset(entry: PembelianAsetEntity) {
        if (entry.id == 0L) {
            dao.insertPembelianAset(entry)
        } else {
            dao.updatePembelianAset(entry)
        }
    }

    suspend fun deletePembelianAset(entry: PembelianAsetEntity) {
        dao.deletePembelianAset(entry)
    }

    fun buildCsvExport(
        records: List<ProduksiDenganKandang>,
        sales: List<PenjualanTelurEntity>,
        purchases: List<BelanjaPakanEntity>,
        assetPurchases: List<PembelianAsetEntity>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("=== PRODUKSI HARIAN ===")
        sb.appendLine("ID,Tanggal,Kandang,Sesi,Telur Utuh,Telur Retak,Total Telur,Pakan (gram),Ayam Mati,Ayam Sakit,Catatan")
        records.forEach { row ->
            val cleanNote = row.catatan.replace("\"", "\"\"").replace("\n", " ")
            sb.appendLine(
                "${row.id},${row.tanggal},Kandang ${row.nomorKandang},${row.sesi}," +
                    "${row.telurUtuh},${row.telurRetak},${row.totalTelur},${row.pakanGram}," +
                    "${row.ayamMati},${row.ayamSakit},\"$cleanNote\""
            )
        }
        sb.appendLine()
        sb.appendLine("=== PENJUALAN TELUR ===")
        sb.appendLine("ID,Tanggal,Paket,Jumlah Paket,Harga Satuan (Rp),Total Harga (Rp),Pembeli,Catatan")
        sales.forEach { s ->
            val cleanBuyer = s.namaPembeli.replace("\"", "\"\"").replace("\n", " ")
            val cleanNote = s.catatan.replace("\"", "\"\"").replace("\n", " ")
            sb.appendLine(
                "${s.id},${s.tanggal},\"${s.paketLabel}\",${s.jumlahPaket}," +
                    "${s.hargaSatuan},${s.totalHarga},\"$cleanBuyer\",\"$cleanNote\""
            )
        }
        sb.appendLine()
        sb.appendLine("=== BELANJA PAKAN ===")
        sb.appendLine("ID,Tanggal,Jenis,Jumlah,Satuan,Harga per kg/Satuan (Rp),Total Harga (Rp),Toko,Catatan")
        purchases.forEach { b ->
            val cleanStore = b.toko.replace("\"", "\"\"").replace("\n", " ")
            val cleanNote = b.catatan.replace("\"", "\"\"").replace("\n", " ")
            sb.appendLine(
                "${b.id},${b.tanggal},\"${b.jenisLabel}\",${b.jumlah},${b.satuan}," +
                    "${b.hargaPerKg},${b.totalHarga},\"$cleanStore\",\"$cleanNote\""
            )
        }
        sb.appendLine()
        sb.appendLine("=== PEMBELIAN AYAM & KANDANG ===")
        sb.appendLine("ID,Tanggal,Kategori,Nama Item,Jumlah,Harga Satuan (Rp),Total Harga (Rp),Penjual,Catatan")
        assetPurchases.forEach { a ->
            val cleanName = a.namaItem.replace("\"", "\"\"").replace("\n", " ")
            val cleanSeller = a.penjual.replace("\"", "\"\"").replace("\n", " ")
            val cleanNote = a.catatan.replace("\"", "\"\"").replace("\n", " ")
            sb.appendLine(
                "${a.id},${a.tanggal},${a.kategori},\"$cleanName\",${a.jumlah}," +
                    "${a.hargaSatuan},${a.totalHarga},\"$cleanSeller\",\"$cleanNote\""
            )
        }
        return sb.toString().trimEnd()
    }
}
