package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EvsaFarmDao {

    // Kandang queries
    @Query(
        """
        SELECT * FROM kandang
        ORDER BY CASE WHEN nomor GLOB '[0-9]*' THEN 0 ELSE 1 END,
                 CAST(nomor AS INTEGER) ASC,
                 nomor ASC,
                 id ASC
        """
    )
    fun observeAllKandang(): Flow<List<KandangEntity>>

    @Query("SELECT COUNT(*) FROM kandang")
    suspend fun getKandangCount(): Int

    @Query("SELECT MAX(id) FROM kandang")
    suspend fun getMaxKandangId(): Int?

    @Query("SELECT COUNT(*) FROM kandang WHERE LOWER(nomor) = LOWER(:nomor) AND id != :excludeId")
    suspend fun countKandangByNomor(nomor: String, excludeId: Int = -1): Int

    @Query("SELECT * FROM kandang WHERE id = :kandangId LIMIT 1")
    suspend fun getKandangById(kandangId: Int): KandangEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertKandangIgnore(items: List<KandangEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertKandang(kandang: KandangEntity)

    @Update
    suspend fun updateKandang(kandang: KandangEntity)

    @Delete
    suspend fun deleteKandang(kandang: KandangEntity)

    @Transaction
    suspend fun insertNewKandang(nomor: String, jumlahAyam: Int, catatan: String): Int {
        val nextId = (getMaxKandangId() ?: 0) + 1
        insertKandang(
            KandangEntity(
                id = nextId,
                nomor = nomor.trim(),
                jumlahAyam = jumlahAyam.coerceAtLeast(0),
                catatan = catatan.trim(),
                updatedAt = System.currentTimeMillis(),
            )
        )
        return nextId
    }

    @Query("UPDATE kandang SET jumlah_ayam = MAX(0, jumlah_ayam + :delta), updated_at = :updatedAt WHERE id = :kandangId")
    suspend fun adjustJumlahAyam(kandangId: Int, delta: Int, updatedAt: Long = System.currentTimeMillis())

    // Produksi Harian queries
    @Query(
        """
        SELECT p.id, p.kandang_id, k.nomor AS nomor_kandang, p.tanggal, p.sesi,
               p.telur_utuh, p.telur_retak, p.pakan_gram, p.ayam_mati, p.ayam_sakit,
               p.populasi_dikurangi, p.catatan, p.created_at
        FROM produksi_harian p
        INNER JOIN kandang k ON p.kandang_id = k.id
        ORDER BY p.tanggal DESC, p.created_at DESC
        """
    )
    fun observeAllProduksi(): Flow<List<ProduksiDenganKandang>>

    @Query(
        """
        SELECT p.id, p.kandang_id, k.nomor AS nomor_kandang, p.tanggal, p.sesi,
               p.telur_utuh, p.telur_retak, p.pakan_gram, p.ayam_mati, p.ayam_sakit,
               p.populasi_dikurangi, p.catatan, p.created_at
        FROM produksi_harian p
        INNER JOIN kandang k ON p.kandang_id = k.id
        WHERE p.tanggal = :tanggal
        ORDER BY CAST(k.nomor AS INTEGER) ASC, p.created_at DESC
        """
    )
    fun observeProduksiByDate(tanggal: String): Flow<List<ProduksiDenganKandang>>

    @Query("SELECT COUNT(*) FROM produksi_harian")
    fun observeProduksiCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM kandang")
    fun observeKandangCount(): Flow<Int>

    @Query("SELECT * FROM produksi_harian WHERE id = :id LIMIT 1")
    suspend fun getProduksiById(id: Long): ProduksiHarianEntity?

    @Query(
        """
        SELECT tanggal,
               COALESCE(SUM(telur_utuh), 0) AS total_utuh,
               COALESCE(SUM(telur_retak), 0) AS total_retak,
               COALESCE(SUM(pakan_gram), 0) AS total_pakan,
               COALESCE(SUM(ayam_mati), 0) AS total_mati
        FROM produksi_harian
        WHERE (:kandangId IS NULL OR kandang_id = :kandangId)
        GROUP BY tanggal
        ORDER BY tanggal DESC
        """
    )
    fun observeRingkasanHarian(kandangId: Int?): Flow<List<RingkasanHarian>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduksi(entry: ProduksiHarianEntity): Long

    @Update
    suspend fun updateProduksi(entry: ProduksiHarianEntity)

    @Delete
    suspend fun deleteProduksi(entry: ProduksiHarianEntity)

    @Transaction
    suspend fun insertProduksiAndAdjustPopulation(entry: ProduksiHarianEntity) {
        insertProduksi(entry)
        if (entry.populasiDikurangi && entry.ayamMati > 0) {
            adjustJumlahAyam(entry.kandangId, -entry.ayamMati)
        }
    }

    @Transaction
    suspend fun updateProduksiAndAdjustPopulation(
        oldEntry: ProduksiHarianEntity,
        newEntry: ProduksiHarianEntity,
    ) {
        // Restore old mortality if it had reduced the old coop's population
        if (oldEntry.populasiDikurangi && oldEntry.ayamMati > 0) {
            adjustJumlahAyam(oldEntry.kandangId, oldEntry.ayamMati)
        }
        // Apply new mortality if enabled for the new entry
        if (newEntry.populasiDikurangi && newEntry.ayamMati > 0) {
            adjustJumlahAyam(newEntry.kandangId, -newEntry.ayamMati)
        }
        updateProduksi(newEntry)
    }

    @Transaction
    suspend fun deleteProduksiAndRestorePopulation(
        entry: ProduksiHarianEntity,
        restorePopulation: Boolean,
    ) {
        if (restorePopulation && entry.populasiDikurangi && entry.ayamMati > 0) {
            adjustJumlahAyam(entry.kandangId, entry.ayamMati)
        }
        deleteProduksi(entry)
    }

    // Penjualan Telur queries
    @Query("SELECT * FROM penjualan_telur ORDER BY tanggal DESC, created_at DESC")
    fun observeAllPenjualan(): Flow<List<PenjualanTelurEntity>>

    @Query("SELECT * FROM penjualan_telur WHERE tanggal = :tanggal ORDER BY created_at DESC")
    fun observePenjualanByDate(tanggal: String): Flow<List<PenjualanTelurEntity>>

    @Query("SELECT COUNT(*) FROM penjualan_telur")
    fun observePenjualanCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPenjualan(entry: PenjualanTelurEntity): Long

    @Update
    suspend fun updatePenjualan(entry: PenjualanTelurEntity)

    @Delete
    suspend fun deletePenjualan(entry: PenjualanTelurEntity)

    // Belanja Pakan queries
    @Query("SELECT * FROM belanja_pakan ORDER BY tanggal DESC, created_at DESC")
    fun observeAllBelanja(): Flow<List<BelanjaPakanEntity>>

    @Query("SELECT * FROM belanja_pakan WHERE tanggal = :tanggal ORDER BY created_at DESC")
    fun observeBelanjaByDate(tanggal: String): Flow<List<BelanjaPakanEntity>>

    @Query("SELECT COUNT(*) FROM belanja_pakan")
    fun observeBelanjaCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBelanja(entry: BelanjaPakanEntity): Long

    @Update
    suspend fun updateBelanja(entry: BelanjaPakanEntity)

    @Delete
    suspend fun deleteBelanja(entry: BelanjaPakanEntity)

    // Pembelian Ayam & Kandang queries
    @Query("SELECT * FROM pembelian_aset ORDER BY tanggal DESC, created_at DESC")
    fun observeAllPembelianAset(): Flow<List<PembelianAsetEntity>>

    @Query("SELECT COUNT(*) FROM pembelian_aset")
    fun observePembelianAsetCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPembelianAset(entry: PembelianAsetEntity): Long

    @Update
    suspend fun updatePembelianAset(entry: PembelianAsetEntity)

    @Delete
    suspend fun deletePembelianAset(entry: PembelianAsetEntity)
}
