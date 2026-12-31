package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BelanjaPakanEntity
import com.example.data.local.JenisBelanjaPakan
import com.example.data.local.KandangEntity
import com.example.data.local.KategoriAset
import com.example.data.local.PaketPenjualanTelur
import com.example.data.local.PembelianAsetEntity
import com.example.data.local.PenjualanTelurEntity
import com.example.data.local.ProduksiDenganKandang
import com.example.data.local.ProduksiHarianEntity
import com.example.data.repository.FarmRepository
import com.example.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FarmViewModel(private val repository: FarmRepository) : ViewModel() {

    private data class UiControls(
        val selectedTab: FarmTab = FarmTab.BERANDA,
        val selectedBelanjaSubTab: BelanjaSubTab = BelanjaSubTab.PAKAN,
        val selectedRiwayatCategory: RiwayatCategory = RiwayatCategory.SEMUA,
        val selectedDate: String = DateUtils.todayIso(),
        val selectedHistoryKandangId: Int? = null,
        val selectedSalesPaketKode: String? = null,
        val selectedBelanjaJenisKode: String? = null,
        val selectedAsetKategoriKode: String? = null,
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
    )

    private data class TableCounts(
        val kandang: Int = 0,
        val produksi: Int = 0,
        val penjualan: Int = 0,
        val belanja: Int = 0,
        val aset: Int = 0,
    )

    private data class FinanceData(
        val allSales: List<PenjualanTelurEntity> = emptyList(),
        val todaySales: List<PenjualanTelurEntity> = emptyList(),
        val allBelanja: List<BelanjaPakanEntity> = emptyList(),
        val todayBelanja: List<BelanjaPakanEntity> = emptyList(),
        val allAset: List<PembelianAsetEntity> = emptyList(),
    )

    private val controls = MutableStateFlow(UiControls())

    private val selectedDateFlow = MutableStateFlow(DateUtils.todayIso())

    private val todayProduksiFlow = selectedDateFlow.flatMapLatest { date ->
        repository.produksiByDate(date)
    }

    private val todayPenjualanFlow = selectedDateFlow.flatMapLatest { date ->
        repository.penjualanByDate(date)
    }

    private val todayBelanjaFlow = selectedDateFlow.flatMapLatest { date ->
        repository.belanjaByDate(date)
    }

    private val financeDataFlow = combine(
        repository.allPenjualan,
        todayPenjualanFlow,
        repository.allBelanja,
        todayBelanjaFlow,
        repository.allPembelianAset,
    ) { allSales, todaySales, allBelanja, todayBelanja, allAset ->
        FinanceData(
            allSales = allSales,
            todaySales = todaySales,
            allBelanja = allBelanja,
            todayBelanja = todayBelanja,
            allAset = allAset,
        )
    }

    private val countsFlow = combine(
        repository.kandangRowCount,
        repository.produksiRowCount,
        repository.penjualanRowCount,
        repository.belanjaRowCount,
        repository.pembelianAsetRowCount,
    ) { k, p, s, b, a ->
        TableCounts(kandang = k, produksi = p, penjualan = s, belanja = b, aset = a)
    }

    val uiState: StateFlow<FarmUiState> = combine(
        controls,
        repository.allKandang,
        repository.allProduksi,
        todayProduksiFlow,
        combine(financeDataFlow, countsFlow) { f, c -> f to c },
    ) { ctrl, kandang, allProduksi, todayProduksi, financeAndCounts ->
        val (finance, counts) = financeAndCounts
        FarmUiState(
            isLoading = false,
            selectedTab = ctrl.selectedTab,
            selectedBelanjaSubTab = ctrl.selectedBelanjaSubTab,
            selectedRiwayatCategory = ctrl.selectedRiwayatCategory,
            selectedDate = ctrl.selectedDate,
            selectedHistoryKandangId = ctrl.selectedHistoryKandangId,
            selectedSalesPaketKode = ctrl.selectedSalesPaketKode,
            selectedBelanjaJenisKode = ctrl.selectedBelanjaJenisKode,
            selectedAsetKategoriKode = ctrl.selectedAsetKategoriKode,
            kandangList = kandang,
            allProduksi = allProduksi,
            todayProduksi = todayProduksi,
            allPenjualan = finance.allSales,
            todayPenjualan = finance.todaySales,
            allBelanja = finance.allBelanja,
            todayBelanja = finance.todayBelanja,
            allPembelianAset = finance.allAset,
            kandangRowCount = counts.kandang,
            produksiRowCount = counts.produksi,
            penjualanRowCount = counts.penjualan,
            belanjaRowCount = counts.belanja,
            pembelianAsetRowCount = counts.aset,
            inputSheet = ctrl.inputSheet,
            saleInputSheet = ctrl.saleInputSheet,
            belanjaInputSheet = ctrl.belanjaInputSheet,
            asetInputSheet = ctrl.asetInputSheet,
            editingKandang = ctrl.editingKandang,
            showAddKandangDialog = ctrl.showAddKandangDialog,
            kandangFormError = ctrl.kandangFormError,
            pendingDeleteRecord = ctrl.pendingDeleteRecord,
            pendingDeleteSale = ctrl.pendingDeleteSale,
            pendingDeleteBelanja = ctrl.pendingDeleteBelanja,
            pendingDeleteAset = ctrl.pendingDeleteAset,
            pendingDeleteKandang = ctrl.pendingDeleteKandang,
            statusMessage = ctrl.statusMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FarmUiState(isLoading = true),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: FarmTab) {
        controls.update { it.copy(selectedTab = tab) }
    }

    fun selectBelanjaSubTab(subTab: BelanjaSubTab) {
        controls.update { it.copy(selectedBelanjaSubTab = subTab) }
    }

    fun selectRiwayatCategory(category: RiwayatCategory) {
        controls.update { it.copy(selectedRiwayatCategory = category) }
    }

    fun selectDate(isoDate: String) {
        selectedDateFlow.value = isoDate
        controls.update { it.copy(selectedDate = isoDate) }
    }

    fun shiftDate(deltaDays: Int) {
        val next = DateUtils.shiftDays(selectedDateFlow.value, deltaDays)
        selectDate(next)
    }

    fun setHistoryFilter(kandangId: Int?) {
        controls.update { it.copy(selectedHistoryKandangId = kandangId) }
    }

    fun setSalesPaketFilter(paketKode: String?) {
        controls.update { it.copy(selectedSalesPaketKode = paketKode) }
    }

    fun setBelanjaJenisFilter(jenisKode: String?) {
        controls.update { it.copy(selectedBelanjaJenisKode = jenisKode) }
    }

    fun setAsetKategoriFilter(kategoriKode: String?) {
        controls.update { it.copy(selectedAsetKategoriKode = kategoriKode) }
    }

    // Produksi actions
    fun openAddSheet(kandangId: Int = 1) {
        val date = selectedDateFlow.value
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val defaultSesi = when {
            hour < 11 -> "Pagi"
            hour < 15 -> "Siang"
            else -> "Sore"
        }
        controls.update {
            it.copy(
                inputSheet = InputSheetState(
                    editingId = 0L,
                    kandangId = kandangId,
                    tanggal = date,
                    sesi = defaultSesi,
                    telurUtuh = 0,
                    telurRetak = 0,
                    pakanGram = "",
                    ayamMati = 0,
                    ayamSakit = 0,
                    kurangiPopulasi = true,
                    catatan = "",
                )
            )
        }
    }

    fun openEditSheet(record: ProduksiDenganKandang) {
        controls.update {
            it.copy(
                inputSheet = InputSheetState(
                    editingId = record.id,
                    kandangId = record.kandangId,
                    tanggal = record.tanggal,
                    sesi = record.sesi,
                    telurUtuh = record.telurUtuh,
                    telurRetak = record.telurRetak,
                    pakanGram = if (record.pakanGram > 0) record.pakanGram.toString() else "",
                    ayamMati = record.ayamMati,
                    ayamSakit = record.ayamSakit,
                    kurangiPopulasi = record.populasiDikurangi || record.ayamMati == 0,
                    catatan = record.catatan,
                )
            )
        }
    }

    fun closeInputSheet() {
        controls.update { it.copy(inputSheet = null) }
    }

    fun updateInputSheet(transform: (InputSheetState) -> InputSheetState) {
        controls.update { ctrl ->
            val current = ctrl.inputSheet ?: return@update ctrl
            ctrl.copy(inputSheet = transform(current))
        }
    }

    fun saveInputSheet() {
        val draft = controls.value.inputSheet ?: return
        val isFeedAllowed = draft.sesi == "Pagi" || draft.sesi == "Sore"
        val pakan = if (isFeedAllowed) {
            draft.pakanGram.filter { it.isDigit() }.toIntOrNull() ?: 0
        } else {
            0
        }
        val entry = ProduksiHarianEntity(
            id = draft.editingId,
            kandangId = draft.kandangId,
            tanggal = draft.tanggal,
            sesi = draft.sesi,
            telurUtuh = draft.telurUtuh.coerceAtLeast(0),
            telurRetak = draft.telurRetak.coerceAtLeast(0),
            pakanGram = pakan.coerceAtLeast(0),
            ayamMati = draft.ayamMati.coerceAtLeast(0),
            ayamSakit = draft.ayamSakit.coerceAtLeast(0),
            populasiDikurangi = draft.kurangiPopulasi && draft.ayamMati > 0,
            catatan = draft.catatan.trim(),
            createdAt = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.saveProduksi(entry)
            val action = if (draft.editingId == 0L) "disimpan" else "diperbarui"
            controls.update {
                it.copy(
                    inputSheet = null,
                    statusMessage = "Catatan produksi berhasil $action ke SQL.",
                )
            }
        }
    }

    // Penjualan Telur actions
    fun openAddSaleSheet(paket: PaketPenjualanTelur = PaketPenjualanTelur.ONE_KG) {
        val date = selectedDateFlow.value
        controls.update {
            it.copy(
                saleInputSheet = SaleInputSheetState(
                    editingId = 0L,
                    tanggal = date,
                    paket = paket,
                    jumlahPaket = 1,
                    namaPembeli = "",
                    catatan = "",
                )
            )
        }
    }

    fun openEditSaleSheet(sale: PenjualanTelurEntity) {
        controls.update {
            it.copy(
                saleInputSheet = SaleInputSheetState(
                    editingId = sale.id,
                    tanggal = sale.tanggal,
                    paket = PaketPenjualanTelur.fromKode(sale.paketKode),
                    jumlahPaket = sale.jumlahPaket.coerceAtLeast(1),
                    namaPembeli = sale.namaPembeli,
                    catatan = sale.catatan,
                )
            )
        }
    }

    fun closeSaleInputSheet() {
        controls.update { it.copy(saleInputSheet = null) }
    }

    fun updateSaleInputSheet(transform: (SaleInputSheetState) -> SaleInputSheetState) {
        controls.update { ctrl ->
            val current = ctrl.saleInputSheet ?: return@update ctrl
            ctrl.copy(saleInputSheet = transform(current))
        }
    }

    fun saveSaleInputSheet() {
        val draft = controls.value.saleInputSheet ?: return
        val qty = draft.jumlahPaket.coerceAtLeast(1)
        val totalHarga = draft.paket.hargaSatuan * qty
        val entry = PenjualanTelurEntity(
            id = draft.editingId,
            tanggal = draft.tanggal,
            paketKode = draft.paket.kode,
            paketLabel = draft.paket.label,
            jumlahPaket = qty,
            hargaSatuan = draft.paket.hargaSatuan,
            totalHarga = totalHarga,
            namaPembeli = draft.namaPembeli.trim(),
            catatan = draft.catatan.trim(),
            createdAt = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.savePenjualan(entry)
            val action = if (draft.editingId == 0L) "disimpan" else "diperbarui"
            controls.update {
                it.copy(
                    saleInputSheet = null,
                    statusMessage = "Penjualan ${entry.paketLabel} (${DateUtils.formatRupiah(totalHarga)}) $action ke SQL.",
                )
            }
        }
    }

    fun requestDeleteSale(sale: PenjualanTelurEntity) {
        controls.update { it.copy(pendingDeleteSale = sale) }
    }

    fun dismissDeleteSaleDialog() {
        controls.update { it.copy(pendingDeleteSale = null) }
    }

    fun confirmDeleteSale() {
        val sale = controls.value.pendingDeleteSale ?: return
        viewModelScope.launch {
            repository.deletePenjualan(sale)
            controls.update {
                it.copy(
                    pendingDeleteSale = null,
                    statusMessage = "Penjualan ${sale.paketLabel} dihapus dari SQL.",
                )
            }
        }
    }

    // Belanja Pakan actions
    fun openAddBelanjaSheet(jenis: JenisBelanjaPakan = JenisBelanjaPakan.PUR_GT) {
        val date = selectedDateFlow.value
        controls.update {
            it.copy(
                belanjaInputSheet = BelanjaInputSheetState(
                    editingId = 0L,
                    tanggal = date,
                    jenis = jenis,
                    jumlahText = "1",
                    satuan = jenis.defaultSatuan,
                    hargaPerKgText = "",
                    toko = "",
                    catatan = "",
                )
            )
        }
    }

    fun openEditBelanjaSheet(item: BelanjaPakanEntity) {
        val isWhole = item.jumlah == item.jumlah.toLong().toDouble()
        val qtyText = if (isWhole) item.jumlah.toLong().toString() else item.jumlah.toString()
        val initialUnitPrice = if (item.hargaPerKg > 0) {
            item.hargaPerKg
        } else if (item.jumlah > 0.0) {
            if (item.satuan == "gram") {
                kotlin.math.round(item.totalHarga / (item.jumlah / 1000.0)).toInt()
            } else {
                kotlin.math.round(item.totalHarga / item.jumlah).toInt()
            }
        } else {
            0
        }
        controls.update {
            it.copy(
                belanjaInputSheet = BelanjaInputSheetState(
                    editingId = item.id,
                    tanggal = item.tanggal,
                    jenis = JenisBelanjaPakan.fromKode(item.jenisKode),
                    jumlahText = qtyText,
                    satuan = item.satuan,
                    hargaPerKgText = if (initialUnitPrice > 0) initialUnitPrice.toString() else "",
                    toko = item.toko,
                    catatan = item.catatan,
                )
            )
        }
    }

    fun closeBelanjaInputSheet() {
        controls.update { it.copy(belanjaInputSheet = null) }
    }

    fun updateBelanjaInputSheet(transform: (BelanjaInputSheetState) -> BelanjaInputSheetState) {
        controls.update { ctrl ->
            val current = ctrl.belanjaInputSheet ?: return@update ctrl
            ctrl.copy(belanjaInputSheet = transform(current))
        }
    }

    fun saveBelanjaInputSheet() {
        val draft = controls.value.belanjaInputSheet ?: return
        val qty = draft.parsedJumlah.let { if (it <= 0.0) 1.0 else it }
        val hargaPerKg = draft.parsedHargaPerKg.coerceAtLeast(0)
        val totalHarga = if (draft.satuan == "gram") {
            kotlin.math.round((qty / 1000.0) * hargaPerKg).toInt()
        } else {
            kotlin.math.round(qty * hargaPerKg).toInt()
        }
        val entry = BelanjaPakanEntity(
            id = draft.editingId,
            tanggal = draft.tanggal,
            jenisKode = draft.jenis.kode,
            jenisLabel = draft.jenis.label,
            jumlah = qty,
            satuan = draft.satuan,
            hargaPerKg = hargaPerKg,
            totalHarga = totalHarga,
            toko = draft.toko.trim(),
            catatan = draft.catatan.trim(),
            createdAt = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.saveBelanja(entry)
            val action = if (draft.editingId == 0L) "disimpan" else "diperbarui"
            controls.update {
                it.copy(
                    belanjaInputSheet = null,
                    statusMessage = "Belanja ${entry.jenisLabel} (${DateUtils.formatRupiah(totalHarga)}) $action ke SQL.",
                )
            }
        }
    }

    fun requestDeleteBelanja(item: BelanjaPakanEntity) {
        controls.update { it.copy(pendingDeleteBelanja = item) }
    }

    fun dismissDeleteBelanjaDialog() {
        controls.update { it.copy(pendingDeleteBelanja = null) }
    }

    fun confirmDeleteBelanja() {
        val item = controls.value.pendingDeleteBelanja ?: return
        viewModelScope.launch {
            repository.deleteBelanja(item)
            controls.update {
                it.copy(
                    pendingDeleteBelanja = null,
                    statusMessage = "Belanja ${item.jenisLabel} dihapus dari SQL.",
                )
            }
        }
    }

    // Pembelian Ayam & Kandang actions
    fun openAddAsetSheet(kategori: KategoriAset = KategoriAset.AYAM) {
        val date = selectedDateFlow.value
        controls.update {
            it.copy(
                asetInputSheet = AsetInputSheetState(
                    editingId = 0L,
                    tanggal = date,
                    kategori = kategori,
                    namaItem = "",
                    jumlah = 1,
                    hargaSatuanText = "",
                    inputTotalLangsung = false,
                    totalManualText = "",
                    penjual = "",
                    catatan = "",
                )
            )
        }
    }

    fun openEditAsetSheet(item: PembelianAsetEntity) {
        controls.update {
            it.copy(
                asetInputSheet = AsetInputSheetState(
                    editingId = item.id,
                    tanggal = item.tanggal,
                    kategori = item.kategoriEnum,
                    namaItem = item.namaItem,
                    jumlah = item.jumlah.coerceAtLeast(1),
                    hargaSatuanText = if (item.hargaSatuan > 0) item.hargaSatuan.toString() else "",
                    inputTotalLangsung = false,
                    totalManualText = if (item.totalHarga > 0) item.totalHarga.toString() else "",
                    penjual = item.penjual,
                    catatan = item.catatan,
                )
            )
        }
    }

    fun closeAsetInputSheet() {
        controls.update { it.copy(asetInputSheet = null) }
    }

    fun updateAsetInputSheet(transform: (AsetInputSheetState) -> AsetInputSheetState) {
        controls.update { ctrl ->
            val current = ctrl.asetInputSheet ?: return@update ctrl
            ctrl.copy(asetInputSheet = transform(current))
        }
    }

    fun saveAsetInputSheet() {
        val draft = controls.value.asetInputSheet ?: return
        val qty = draft.jumlah.coerceAtLeast(1)
        val totalHarga = draft.computedTotalHarga.coerceAtLeast(0)
        val hargaSatuan = draft.effectiveHargaSatuan.coerceAtLeast(0)
        val defaultName = if (draft.kategori == KategoriAset.AYAM) "Ayam Petelur" else "Kandang Baru"
        val entry = PembelianAsetEntity(
            id = draft.editingId,
            tanggal = draft.tanggal,
            kategori = draft.kategori.kode,
            namaItem = draft.namaItem.trim().ifBlank { defaultName },
            jumlah = qty,
            hargaSatuan = hargaSatuan,
            totalHarga = totalHarga,
            penjual = draft.penjual.trim(),
            catatan = draft.catatan.trim(),
            createdAt = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.savePembelianAset(entry)
            val action = if (draft.editingId == 0L) "disimpan" else "diperbarui"
            controls.update {
                it.copy(
                    asetInputSheet = null,
                    statusMessage = "${entry.kategoriEnum.label} (${DateUtils.formatRupiah(totalHarga)}) $action ke SQL.",
                )
            }
        }
    }

    fun requestDeleteAset(item: PembelianAsetEntity) {
        controls.update { it.copy(pendingDeleteAset = item) }
    }

    fun dismissDeleteAsetDialog() {
        controls.update { it.copy(pendingDeleteAset = null) }
    }

    fun confirmDeleteAset() {
        val item = controls.value.pendingDeleteAset ?: return
        viewModelScope.launch {
            repository.deletePembelianAset(item)
            controls.update {
                it.copy(
                    pendingDeleteAset = null,
                    statusMessage = "${item.kategoriEnum.label} \"${item.namaItem}\" dihapus dari SQL.",
                )
            }
        }
    }

    // Produksi delete
    fun requestDeleteRecord(record: ProduksiDenganKandang) {
        controls.update { it.copy(pendingDeleteRecord = record) }
    }

    fun dismissDeleteDialog() {
        controls.update { it.copy(pendingDeleteRecord = null) }
    }

    fun confirmDeleteRecord() {
        val record = controls.value.pendingDeleteRecord ?: return
        viewModelScope.launch {
            repository.deleteProduksi(record.id, restorePopulation = true)
            controls.update {
                it.copy(
                    pendingDeleteRecord = null,
                    statusMessage = "Catatan Kandang ${record.nomorKandang} dihapus dari SQL.",
                )
            }
        }
    }

    // Kandang management
    fun openAddKandangDialog() {
        controls.update { it.copy(showAddKandangDialog = true, kandangFormError = null) }
    }

    fun dismissAddKandangDialog() {
        controls.update { it.copy(showAddKandangDialog = false, kandangFormError = null) }
    }

    fun clearKandangFormError() {
        controls.update { it.copy(kandangFormError = null) }
    }

    fun addNewKandang(nomor: String, jumlahAyam: Int, catatan: String) {
        val cleanName = nomor.trim()
        if (cleanName.isBlank()) {
            controls.update { it.copy(kandangFormError = "Nama / nomor kandang wajib diisi.") }
            return
        }
        viewModelScope.launch {
            if (repository.isKandangNomorTaken(cleanName)) {
                controls.update { it.copy(kandangFormError = "Kandang \"$cleanName\" sudah ada.") }
                return@launch
            }
            repository.addKandang(cleanName, jumlahAyam.coerceAtLeast(0), catatan.trim())
            controls.update {
                it.copy(
                    showAddKandangDialog = false,
                    kandangFormError = null,
                    statusMessage = "Kandang $cleanName ($jumlahAyam ekor) berhasil ditambahkan ke SQL.",
                )
            }
        }
    }

    fun openEditKandangDialog(kandang: KandangEntity) {
        controls.update { it.copy(editingKandang = kandang, kandangFormError = null) }
    }

    fun dismissEditKandangDialog() {
        controls.update { it.copy(editingKandang = null, kandangFormError = null) }
    }

    fun adjustKandangPopulation(kandangId: Int, delta: Int) {
        viewModelScope.launch {
            repository.adjustKandangPopulation(kandangId, delta)
        }
    }

    fun saveKandangUpdate(kandang: KandangEntity, newNomor: String, newCount: Int, newNote: String) {
        val cleanName = newNomor.trim()
        if (cleanName.isBlank()) {
            controls.update { it.copy(kandangFormError = "Nama / nomor kandang wajib diisi.") }
            return
        }
        viewModelScope.launch {
            if (repository.isKandangNomorTaken(cleanName, excludeId = kandang.id)) {
                controls.update { it.copy(kandangFormError = "Nama kandang \"$cleanName\" sudah digunakan.") }
                return@launch
            }
            repository.updateKandang(
                kandang.copy(
                    nomor = cleanName,
                    jumlahAyam = newCount.coerceAtLeast(0),
                    catatan = newNote.trim(),
                )
            )
            controls.update {
                it.copy(
                    editingKandang = null,
                    kandangFormError = null,
                    statusMessage = "Data Kandang $cleanName diperbarui di SQL.",
                )
            }
        }
    }

    fun requestDeleteKandang(kandang: KandangEntity) {
        controls.update { it.copy(pendingDeleteKandang = kandang) }
    }

    fun dismissDeleteKandangDialog() {
        controls.update { it.copy(pendingDeleteKandang = null) }
    }

    fun confirmDeleteKandang() {
        val kandang = controls.value.pendingDeleteKandang ?: return
        viewModelScope.launch {
            repository.deleteKandang(kandang)
            controls.update {
                it.copy(
                    pendingDeleteKandang = null,
                    selectedHistoryKandangId = if (it.selectedHistoryKandangId == kandang.id) null else it.selectedHistoryKandangId,
                    statusMessage = "Kandang ${kandang.nomor} dihapus dari SQL.",
                )
            }
        }
    }

    fun generateCsvReport(): String {
        val state = uiState.value
        return repository.buildCsvExport(
            records = state.allProduksi,
            sales = state.allPenjualan,
            purchases = state.allBelanja,
            assetPurchases = state.allPembelianAset,
        )
    }

    fun buildTextReport(): String {
        val state = uiState.value
        val sb = StringBuilder()
        sb.appendLine("Laporan Produksi & Keuangan EvsaFarm")
        sb.appendLine("Total Kandang: ${state.totalKandang} | Total Populasi: ${state.totalAyam} ekor")
        sb.appendLine("Tanggal Dipilih: ${DateUtils.formatDisplayDate(state.selectedDate)}")
        sb.appendLine("Telur Hari Ini: ${state.todayTotalTelur} butir (${state.todayTelurUtuh} utuh, ${state.todayTelurRetak} retak)")
        sb.appendLine("Hen-Day Hari Ini: ${String.format(java.util.Locale.US, "%.1f", state.todayHenDayPercent)}%")
        sb.appendLine("Pakan Hari Ini: ${DateUtils.formatFeedWeight(state.todayTotalPakan)}")
        sb.appendLine()
        sb.appendLine("Ringkasan Keuangan Tersimpan (SQL):")
        sb.appendLine("- Penjualan Telur (${state.penjualanRowCount} trx): ${DateUtils.formatRupiah(state.allTimeTotalPenjualanRp)}")
        sb.appendLine("- Belanja Pakan (${state.belanjaRowCount} trx): ${DateUtils.formatRupiah(state.allTimeTotalBelanjaRp)}")
        sb.appendLine("- Pembelian Ayam: ${DateUtils.formatRupiah(state.allTimeTotalAsetAyamRp)}")
        sb.appendLine("- Pembelian Kandang: ${DateUtils.formatRupiah(state.allTimeTotalAsetKandangRp)}")
        sb.appendLine("- Total Pengeluaran: ${DateUtils.formatRupiah(state.allTimeTotalPengeluaranRp)}")
        sb.appendLine("- Selisih Bersih: ${DateUtils.formatRupiah(state.allTimeNetBalanceRp)}")
        return sb.toString().trimEnd()
    }

    fun showMessage(msg: String) {
        controls.update { it.copy(statusMessage = msg) }
    }

    fun clearMessage() {
        controls.update { it.copy(statusMessage = null) }
    }

    class Factory(private val repository: FarmRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FarmViewModel::class.java)) {
                return FarmViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
