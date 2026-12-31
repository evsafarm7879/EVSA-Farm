package com.example.ui.viewmodel

import com.example.data.local.BelanjaPakanEntity
import com.example.data.local.JenisBelanjaPakan
import com.example.data.local.KandangEntity
import com.example.data.local.KategoriAset
import com.example.data.local.PaketPenjualanTelur
import com.example.data.local.PembelianAsetEntity
import com.example.data.local.PenjualanTelurEntity
import com.example.data.local.ProduksiDenganKandang
import com.example.util.DateUtils

enum class FarmTab(val route: String, val label: String) {
    BERANDA("beranda", "Beranda"),
    JUAL("jual", "Jual"),
    PAKAN("belanja", "Belanja"),
    RIWAYAT("riwayat", "Riwayat"),
    KANDANG("kandang", "Kandang"),
}

enum class BelanjaSubTab(val label: String) {
    PAKAN("Pakan"),
    AYAM_KANDANG("Ayam & Kandang"),
}

enum class RiwayatCategory(val label: String) {
    SEMUA("Semua"),
    PRODUKSI("Produksi"),
    PENJUALAN("Penjualan Telur"),
    PAKAN("Pembelian Pakan"),
    AYAM("Pembelian Ayam"),
    KANDANG("Pembelian Kandang"),
}

data class DailyChartPoint(
    val tanggal: String,
    val dayLabel: String,
    val dateLabel: String,
    val totalUtuh: Int,
    val totalRetak: Int,
    val totalPakan: Int,
) {
    val totalTelur: Int get() = totalUtuh + totalRetak
}

data class KandangDaySummary(
    val kandang: KandangEntity,
    val telurUtuh: Int,
    val telurRetak: Int,
    val pakanGram: Int,
    val ayamMati: Int,
    val ayamSakit: Int,
    val entryCount: Int,
) {
    val totalTelur: Int get() = telurUtuh + telurRetak
    val henDayPercent: Double
        get() = if (kandang.jumlahAyam > 0) (totalTelur.toDouble() / kandang.jumlahAyam) * 100.0 else 0.0
}

data class InputSheetState(
    val editingId: Long = 0L,
    val kandangId: Int = 1,
    val tanggal: String = DateUtils.todayIso(),
    val sesi: String = "Pagi",
    val telurUtuh: Int = 0,
    val telurRetak: Int = 0,
    val pakanGram: String = "",
    val ayamMati: Int = 0,
    val ayamSakit: Int = 0,
    val kurangiPopulasi: Boolean = true,
    val catatan: String = "",
)

data class SaleInputSheetState(
    val editingId: Long = 0L,
    val tanggal: String = DateUtils.todayIso(),
    val paket: PaketPenjualanTelur = PaketPenjualanTelur.ONE_KG,
    val jumlahPaket: Int = 1,
    val namaPembeli: String = "",
    val catatan: String = "",
) {
    val totalHarga: Int get() = paket.hargaSatuan * jumlahPaket.coerceAtLeast(1)
}

data class BelanjaInputSheetState(
    val editingId: Long = 0L,
    val tanggal: String = DateUtils.todayIso(),
    val jenis: JenisBelanjaPakan = JenisBelanjaPakan.PUR_GT,
    val jumlahText: String = "1",
    val satuan: String = JenisBelanjaPakan.PUR_GT.defaultSatuan,
    val hargaPerKgText: String = "",
    val toko: String = "",
    val catatan: String = "",
) {
    val parsedJumlah: Double
        get() = jumlahText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val parsedHargaPerKg: Int
        get() = hargaPerKgText.filter { it.isDigit() }.toIntOrNull() ?: 0
    val isWeightUnit: Boolean
        get() = satuan == "kg" || satuan == "gram"
    val unitPriceLabel: String
        get() = if (isWeightUnit) "kg" else satuan
    val computedTotalHarga: Int
        get() {
            val qty = parsedJumlah.let { if (it <= 0.0) 0.0 else it }
            val unitPrice = parsedHargaPerKg
            return if (satuan == "gram") {
                kotlin.math.round((qty / 1000.0) * unitPrice).toInt()
            } else {
                kotlin.math.round(qty * unitPrice).toInt()
            }
        }
}

data class AsetInputSheetState(
    val editingId: Long = 0L,
    val tanggal: String = DateUtils.todayIso(),
    val kategori: KategoriAset = KategoriAset.AYAM,
    val namaItem: String = "",
    val jumlah: Int = 1,
    val hargaSatuanText: String = "",
    val inputTotalLangsung: Boolean = false,
    val totalManualText: String = "",
    val penjual: String = "",
    val catatan: String = "",
) {
    val parsedHargaSatuan: Int
        get() = hargaSatuanText.filter { it.isDigit() }.toIntOrNull() ?: 0
    val parsedTotalManual: Int
        get() = totalManualText.filter { it.isDigit() }.toIntOrNull() ?: 0
    val computedTotalHarga: Int
        get() = if (inputTotalLangsung) {
            parsedTotalManual
        } else {
            jumlah.coerceAtLeast(1) * parsedHargaSatuan
        }
    val effectiveHargaSatuan: Int
        get() = if (inputTotalLangsung) {
            val q = jumlah.coerceAtLeast(1)
            kotlin.math.round(parsedTotalManual.toDouble() / q).toInt()
        } else {
            parsedHargaSatuan
        }
}

data class FarmUiState(
    val isLoading: Boolean = true,
    val selectedTab: FarmTab = FarmTab.BERANDA,
    val selectedBelanjaSubTab: BelanjaSubTab = BelanjaSubTab.PAKAN,
    val selectedRiwayatCategory: RiwayatCategory = RiwayatCategory.SEMUA,
    val selectedDate: String = DateUtils.todayIso(),
    val selectedHistoryKandangId: Int? = null,
    val selectedSalesPaketKode: String? = null,
    val selectedBelanjaJenisKode: String? = null,
    val selectedAsetKategoriKode: String? = null,
    val kandangList: List<KandangEntity> = emptyList(),
    val allProduksi: List<ProduksiDenganKandang> = emptyList(),
    val todayProduksi: List<ProduksiDenganKandang> = emptyList(),
    val allPenjualan: List<PenjualanTelurEntity> = emptyList(),
    val todayPenjualan: List<PenjualanTelurEntity> = emptyList(),
    val allBelanja: List<BelanjaPakanEntity> = emptyList(),
    val todayBelanja: List<BelanjaPakanEntity> = emptyList(),
    val allPembelianAset: List<PembelianAsetEntity> = emptyList(),
    val kandangRowCount: Int = 0,
    val produksiRowCount: Int = 0,
    val penjualanRowCount: Int = 0,
    val belanjaRowCount: Int = 0,
    val pembelianAsetRowCount: Int = 0,
    val inputSheet: InputSheetState? = null,
    val saleInputSheet: SaleInputSheetState? = null,
    val belanjaInputSheet: BelanjaInputSheetState? = null,
    val asetInputSheet: AsetInputSheetState? = null,
    val editingKandang: KandangEntity? = null,
    val showAddKandangDialog: Boolean = false,
    val kandangFormError: String? = null,
    val pendingDeleteRecord: ProduksiDenganKandang? = null,
    val pendingDeleteSale: PenjualanTelurEntity? = null,
    val pendingDeleteBelanja: BelanjaPakanEntity? = null,
    val pendingDeleteAset: PembelianAsetEntity? = null,
    val pendingDeleteKandang: KandangEntity? = null,
    val statusMessage: String? = null,
) {
    val totalAyam: Int get() = kandangList.sumOf { it.jumlahAyam }
    val totalKandang: Int get() = kandangList.size

    val todayTelurUtuh: Int get() = todayProduksi.sumOf { it.telurUtuh }
    val todayTelurRetak: Int get() = todayProduksi.sumOf { it.telurRetak }
    val todayTotalTelur: Int get() = todayTelurUtuh + todayTelurRetak
    val todayTelurPagi: Int get() = todayProduksi.filter { it.sesi == "Pagi" }.sumOf { it.totalTelur }
    val todayTelurSiang: Int get() = todayProduksi.filter { it.sesi == "Siang" }.sumOf { it.totalTelur }
    val todayTelurSore: Int get() = todayProduksi.filter { it.sesi == "Sore" }.sumOf { it.totalTelur }
    val todayTotalPakan: Int get() = todayProduksi.sumOf { it.pakanGram }
    val todayPakanPagi: Int get() = todayProduksi.filter { it.sesi == "Pagi" }.sumOf { it.pakanGram }
    val todayPakanSore: Int get() = todayProduksi.filter { it.sesi == "Sore" }.sumOf { it.pakanGram }
    val todayTotalMati: Int get() = todayProduksi.sumOf { it.ayamMati }
    val todayTotalSakit: Int get() = todayProduksi.sumOf { it.ayamSakit }

    val todayHenDayPercent: Double
        get() = if (totalAyam > 0) (todayTotalTelur.toDouble() / totalAyam) * 100.0 else 0.0

    val todayTotalPenjualanRp: Int get() = todayPenjualan.sumOf { it.totalHarga }
    val todayPenjualanCount: Int get() = todayPenjualan.size
    val allTimeTotalPenjualanRp: Int get() = allPenjualan.sumOf { it.totalHarga }

    val todayTotalBelanjaRp: Int get() = todayBelanja.sumOf { it.totalHarga }
    val todayBelanjaCount: Int get() = todayBelanja.size
    val allTimeTotalBelanjaRp: Int get() = allBelanja.sumOf { it.totalHarga }

    val pembelianAyamList: List<PembelianAsetEntity>
        get() = allPembelianAset.filter { it.kategori == KategoriAset.AYAM.kode }
    val pembelianKandangList: List<PembelianAsetEntity>
        get() = allPembelianAset.filter { it.kategori == KategoriAset.KANDANG.kode }

    val allTimeTotalAsetAyamRp: Int get() = pembelianAyamList.sumOf { it.totalHarga }
    val allTimeTotalAsetKandangRp: Int get() = pembelianKandangList.sumOf { it.totalHarga }
    val allTimeTotalAsetRp: Int get() = allPembelianAset.sumOf { it.totalHarga }

    val allTimeTotalPengeluaranRp: Int get() = allTimeTotalBelanjaRp + allTimeTotalAsetRp
    val allTimeNetBalanceRp: Int get() = allTimeTotalPenjualanRp - allTimeTotalPengeluaranRp

    val filteredSales: List<PenjualanTelurEntity>
        get() = if (selectedSalesPaketKode == null) {
            allPenjualan
        } else {
            allPenjualan.filter { it.paketKode == selectedSalesPaketKode }
        }

    val filteredSalesTotalRp: Int get() = filteredSales.sumOf { it.totalHarga }
    val filteredSalesTotalPaket: Int get() = filteredSales.sumOf { it.jumlahPaket }

    val filteredBelanja: List<BelanjaPakanEntity>
        get() = if (selectedBelanjaJenisKode == null) {
            allBelanja
        } else {
            allBelanja.filter { it.jenisKode == selectedBelanjaJenisKode }
        }

    val filteredBelanjaTotalRp: Int get() = filteredBelanja.sumOf { it.totalHarga }

    val filteredAset: List<PembelianAsetEntity>
        get() = if (selectedAsetKategoriKode == null) {
            allPembelianAset
        } else {
            allPembelianAset.filter { it.kategori == selectedAsetKategoriKode }
        }

    val filteredAsetTotalRp: Int get() = filteredAset.sumOf { it.totalHarga }

    val kandangDaySummaries: List<KandangDaySummary>
        get() {
            val grouped = todayProduksi.groupBy { it.kandangId }
            return kandangList.map { k ->
                val rows = grouped[k.id].orEmpty()
                KandangDaySummary(
                    kandang = k,
                    telurUtuh = rows.sumOf { it.telurUtuh },
                    telurRetak = rows.sumOf { it.telurRetak },
                    pakanGram = rows.sumOf { it.pakanGram },
                    ayamMati = rows.sumOf { it.ayamMati },
                    ayamSakit = rows.sumOf { it.ayamSakit },
                    entryCount = rows.size,
                )
            }
        }

    val filteredHistory: List<ProduksiDenganKandang>
        get() = if (selectedHistoryKandangId == null) {
            allProduksi
        } else {
            allProduksi.filter { it.kandangId == selectedHistoryKandangId }
        }

    val filteredTotalTelur: Int get() = filteredHistory.sumOf { it.totalTelur }
    val filteredTotalRetak: Int get() = filteredHistory.sumOf { it.telurRetak }
    val filteredTotalPakan: Int get() = filteredHistory.sumOf { it.pakanGram }
    val filteredDistinctDays: Int get() = filteredHistory.map { it.tanggal }.distinct().size
    val filteredAvgPerDay: Double
        get() = if (filteredDistinctDays > 0) filteredTotalTelur.toDouble() / filteredDistinctDays else 0.0

    val last7DaysChartPoints: List<DailyChartPoint>
        get() {
            val days = DateUtils.lastNDaysIso(DateUtils.todayIso(), 7)
            val grouped = filteredHistory.groupBy { it.tanggal }
            return days.map { iso ->
                val rows = grouped[iso].orEmpty()
                DailyChartPoint(
                    tanggal = iso,
                    dayLabel = DateUtils.formatShortDayLabel(iso),
                    dateLabel = DateUtils.formatShortDateLabel(iso),
                    totalUtuh = rows.sumOf { it.telurUtuh },
                    totalRetak = rows.sumOf { it.telurRetak },
                    totalPakan = rows.sumOf { it.pakanGram },
                )
            }
        }

    val allTimeTotalTelur: Int get() = allProduksi.sumOf { it.totalTelur }
    val allTimeTotalPakan: Int get() = allProduksi.sumOf { it.pakanGram }
}
