package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        KandangEntity::class,
        ProduksiHarianEntity::class,
        PenjualanTelurEntity::class,
        BelanjaPakanEntity::class,
        PembelianAsetEntity::class,
    ],
    version = 5,
    exportSchema = false,
)
abstract class EvsaFarmDatabase : RoomDatabase() {
    abstract fun evsaFarmDao(): EvsaFarmDao

    companion object {
        const val DATABASE_NAME = "evsafarm_db.sqlite"

        // 4 kandang bernomor 1..4 dengan total 19 ekor ayam (5 + 5 + 5 + 4 = 19)
        val INITIAL_KANDANG_SEED = listOf(
            KandangEntity(id = 1, nomor = "1", jumlahAyam = 5, catatan = "Ayam petelur aktif"),
            KandangEntity(id = 2, nomor = "2", jumlahAyam = 5, catatan = "Ayam petelur aktif"),
            KandangEntity(id = 3, nomor = "3", jumlahAyam = 5, catatan = "Ayam petelur aktif"),
            KandangEntity(id = 4, nomor = "4", jumlahAyam = 4, catatan = "Ayam petelur aktif"),
        )

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `penjualan_telur` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `tanggal` TEXT NOT NULL,
                        `paket_kode` TEXT NOT NULL,
                        `paket_label` TEXT NOT NULL,
                        `jumlah_paket` INTEGER NOT NULL,
                        `harga_satuan` INTEGER NOT NULL,
                        `total_harga` INTEGER NOT NULL,
                        `nama_pembeli` TEXT NOT NULL,
                        `catatan` TEXT NOT NULL,
                        `created_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_penjualan_telur_tanggal` ON `penjualan_telur` (`tanggal`)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `belanja_pakan` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `tanggal` TEXT NOT NULL,
                        `jenis_kode` TEXT NOT NULL,
                        `jenis_label` TEXT NOT NULL,
                        `jumlah` REAL NOT NULL,
                        `satuan` TEXT NOT NULL,
                        `total_harga` INTEGER NOT NULL,
                        `toko` TEXT NOT NULL,
                        `catatan` TEXT NOT NULL,
                        `created_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_belanja_pakan_tanggal` ON `belanja_pakan` (`tanggal`)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `belanja_pakan` ADD COLUMN `harga_per_kg` INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `pembelian_aset` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `tanggal` TEXT NOT NULL,
                        `kategori` TEXT NOT NULL,
                        `nama_item` TEXT NOT NULL,
                        `jumlah` INTEGER NOT NULL,
                        `harga_satuan` INTEGER NOT NULL,
                        `total_harga` INTEGER NOT NULL,
                        `penjual` TEXT NOT NULL,
                        `catatan` TEXT NOT NULL,
                        `created_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_pembelian_aset_tanggal` ON `pembelian_aset` (`tanggal`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_pembelian_aset_kategori` ON `pembelian_aset` (`kategori`)"
                )
            }
        }

        @Volatile
        private var INSTANCE: EvsaFarmDatabase? = null

        fun getInstance(context: Context): EvsaFarmDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EvsaFarmDatabase::class.java,
                    DATABASE_NAME,
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Seed 4 numbered coops totaling 19 chickens immediately upon SQL creation
                            INITIAL_KANDANG_SEED.forEach { k ->
                                db.execSQL(
                                    """
                                    INSERT OR IGNORE INTO kandang (id, nomor, jumlah_ayam, catatan, updated_at)
                                    VALUES (?, ?, ?, ?, ?)
                                    """.trimIndent(),
                                    arrayOf<Any>(k.id, k.nomor, k.jumlahAyam, k.catatan, System.currentTimeMillis()),
                                )
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
