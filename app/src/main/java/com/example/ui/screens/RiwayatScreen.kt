package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BelanjaPakanEntity
import com.example.data.local.KategoriAset
import com.example.data.local.PembelianAsetEntity
import com.example.data.local.PenjualanTelurEntity
import com.example.data.local.ProduksiDenganKandang
import com.example.ui.components.EmptyNestState
import com.example.ui.components.MiniStatPill
import com.example.ui.components.ProduksiRecordCard
import com.example.ui.components.SharedAsetRecordCard
import com.example.ui.components.SharedBelanjaRecordCard
import com.example.ui.components.SharedSaleRecordCard
import com.example.ui.components.WeeklyProductionChart
import com.example.ui.viewmodel.FarmUiState
import com.example.ui.viewmodel.RiwayatCategory
import com.example.util.DateUtils
import java.util.Locale

private sealed class UnifiedHistoryEntry(
    val key: String,
    val tanggal: String,
    val createdAt: Long,
) {
    class Produksi(val item: ProduksiDenganKandang) :
        UnifiedHistoryEntry("prod_${item.id}", item.tanggal, item.createdAt)
    class Penjualan(val item: PenjualanTelurEntity) :
        UnifiedHistoryEntry("sale_${item.id}", item.tanggal, item.createdAt)
    class Belanja(val item: BelanjaPakanEntity) :
        UnifiedHistoryEntry("feed_${item.id}", item.tanggal, item.createdAt)
    class Aset(val item: PembelianAsetEntity) :
        UnifiedHistoryEntry("aset_${item.id}", item.tanggal, item.createdAt)
}

@Composable
fun RiwayatScreen(
    uiState: FarmUiState,
    onSelectCategory: (RiwayatCategory) -> Unit,
    onSelectFilter: (Int?) -> Unit,
    onAddRecord: () -> Unit,
    onEditRecord: (ProduksiDenganKandang) -> Unit,
    onDeleteRecord: (ProduksiDenganKandang) -> Unit,
    onAddSale: () -> Unit,
    onEditSale: (PenjualanTelurEntity) -> Unit,
    onDeleteSale: (PenjualanTelurEntity) -> Unit,
    onAddBelanja: () -> Unit,
    onEditBelanja: (BelanjaPakanEntity) -> Unit,
    onDeleteBelanja: (BelanjaPakanEntity) -> Unit,
    onAddAset: (KategoriAset) -> Unit,
    onEditAset: (PembelianAsetEntity) -> Unit,
    onDeleteAset: (PembelianAsetEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groupedProduksi = remember(uiState.filteredHistory) {
        uiState.filteredHistory.groupBy { it.tanggal }
    }
    val targetPopulation = remember(uiState.selectedHistoryKandangId, uiState.kandangList) {
        if (uiState.selectedHistoryKandangId == null) {
            uiState.totalAyam
        } else {
            uiState.kandangList.find { it.id == uiState.selectedHistoryKandangId }?.jumlahAyam ?: 0
        }
    }
    val unifiedGrouped = remember(
        uiState.allProduksi,
        uiState.allPenjualan,
        uiState.allBelanja,
        uiState.allPembelianAset,
    ) {
        val entries = buildList {
            uiState.allProduksi.forEach { add(UnifiedHistoryEntry.Produksi(it)) }
            uiState.allPenjualan.forEach { add(UnifiedHistoryEntry.Penjualan(it)) }
            uiState.allBelanja.forEach { add(UnifiedHistoryEntry.Belanja(it)) }
            uiState.allPembelianAset.forEach { add(UnifiedHistoryEntry.Aset(it)) }
        }
        entries
            .sortedWith(compareByDescending<UnifiedHistoryEntry> { it.tanggal }.thenByDescending { it.createdAt })
            .groupBy { it.tanggal }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Riwayat Lengkap",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Produksi, penjualan telur, belanja pakan, ayam & kandang dari SQL.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RiwayatCategory.entries.forEach { category ->
                        val isSelected = uiState.selectedRiwayatCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectCategory(category) },
                            label = { Text(category.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("riwayat_cat_${category.name.lowercase()}"),
                        )
                    }
                }
            }

            when (uiState.selectedRiwayatCategory) {
                RiwayatCategory.SEMUA -> {
                    // Overall Financial Summary Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Ringkasan Semua Aktivitas (SQL)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    MiniStatPill(
                                        icon = Icons.Rounded.Payments,
                                        label = "Penjualan",
                                        value = DateUtils.formatRupiah(uiState.allTimeTotalPenjualanRp),
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.weight(1f),
                                    )
                                    MiniStatPill(
                                        icon = Icons.Rounded.ShoppingBag,
                                        label = "Belanja Pakan",
                                        value = DateUtils.formatRupiah(uiState.allTimeTotalBelanjaRp),
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    MiniStatPill(
                                        icon = Icons.Rounded.Pets,
                                        label = "Beli Ayam",
                                        value = DateUtils.formatRupiah(uiState.allTimeTotalAsetAyamRp),
                                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.weight(1f),
                                    )
                                    MiniStatPill(
                                        icon = Icons.Rounded.GridView,
                                        label = "Beli Kandang",
                                        value = DateUtils.formatRupiah(uiState.allTimeTotalAsetKandangRp),
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    if (unifiedGrouped.isEmpty()) {
                        item {
                            EmptyNestState(
                                title = "Belum Ada Riwayat Tersimpan",
                                message = "Mulai catat produksi harian, penjualan telur, belanja pakan, atau pembelian ayam & kandang.",
                                actionLabel = "Catat Produksi",
                                onAction = onAddRecord,
                            )
                        }
                    } else {
                        unifiedGrouped.forEach { (dateIso, entries) ->
                            item(key = "all_header_$dateIso") {
                                Text(
                                    text = DateUtils.formatGroupDate(dateIso),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                            }
                            items(entries, key = { it.key }) { entry ->
                                when (entry) {
                                    is UnifiedHistoryEntry.Produksi -> ProduksiRecordCard(
                                        record = entry.item,
                                        onEdit = { onEditRecord(entry.item) },
                                        onDelete = { onDeleteRecord(entry.item) },
                                    )
                                    is UnifiedHistoryEntry.Penjualan -> SharedSaleRecordCard(
                                        sale = entry.item,
                                        showDate = false,
                                        onEdit = { onEditSale(entry.item) },
                                        onDelete = { onDeleteSale(entry.item) },
                                    )
                                    is UnifiedHistoryEntry.Belanja -> SharedBelanjaRecordCard(
                                        item = entry.item,
                                        onEdit = { onEditBelanja(entry.item) },
                                        onDelete = { onDeleteBelanja(entry.item) },
                                    )
                                    is UnifiedHistoryEntry.Aset -> SharedAsetRecordCard(
                                        item = entry.item,
                                        onEdit = { onEditAset(entry.item) },
                                        onDelete = { onDeleteAset(entry.item) },
                                    )
                                }
                            }
                        }
                    }
                }

                RiwayatCategory.PRODUKSI -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = uiState.selectedHistoryKandangId == null,
                                onClick = { onSelectFilter(null) },
                                label = { Text("Semua Kandang") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier.height(48.dp).testTag("filter_kandang_all"),
                            )
                            uiState.kandangList.forEach { k ->
                                FilterChip(
                                    selected = uiState.selectedHistoryKandangId == k.id,
                                    onClick = { onSelectFilter(k.id) },
                                    label = { Text("Kandang ${k.nomor}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier.height(48.dp).testTag("filter_kandang_${k.nomor}"),
                                )
                            }
                        }
                    }

                    item {
                        WeeklyProductionChart(
                            points = uiState.last7DaysChartPoints,
                            targetEggs = targetPopulation,
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                val selectedKandangName = uiState.kandangList
                                    .find { it.id == uiState.selectedHistoryKandangId }
                                    ?.nomor
                                Text(
                                    text = if (selectedKandangName == null) {
                                        "Ringkasan Total (Semua Kandang)"
                                    } else {
                                        "Ringkasan Kandang $selectedKandangName"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    MiniStatPill(
                                        icon = Icons.Rounded.Egg,
                                        label = "Total Telur",
                                        value = "${uiState.filteredTotalTelur}",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.weight(1f),
                                    )
                                    MiniStatPill(
                                        icon = Icons.Rounded.TrendingUp,
                                        label = "Rata/Hari",
                                        value = String.format(Locale.US, "%.1f", uiState.filteredAvgPerDay),
                                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    MiniStatPill(
                                        icon = Icons.Rounded.Grain,
                                        label = "Total Pakan",
                                        value = DateUtils.formatFeedWeight(uiState.filteredTotalPakan),
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.weight(1f),
                                    )
                                    MiniStatPill(
                                        icon = Icons.Rounded.WarningAmber,
                                        label = "Telur Retak",
                                        value = "${uiState.filteredTotalRetak}",
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    if (groupedProduksi.isEmpty()) {
                        item {
                            EmptyNestState(
                                title = "Belum Ada Riwayat Produksi",
                                message = "Setiap catatan produksi harian akan tampil berurutan di sini.",
                                actionLabel = "Tambah Catatan",
                                onAction = onAddRecord,
                            )
                        }
                    } else {
                        groupedProduksi.forEach { (dateIso, records) ->
                            item(key = "header_$dateIso") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = DateUtils.formatGroupDate(dateIso),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Text(
                                        text = "${records.sumOf { it.totalTelur }} butir",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            items(records, key = { it.id }) { record ->
                                ProduksiRecordCard(
                                    record = record,
                                    onEdit = { onEditRecord(record) },
                                    onDelete = { onDeleteRecord(record) },
                                )
                            }
                        }
                    }
                }

                RiwayatCategory.PENJUALAN -> {
                    item {
                        MiniStatPill(
                            icon = Icons.Rounded.Payments,
                            label = "Total Penjualan Telur (${uiState.allPenjualan.size} transaksi)",
                            value = DateUtils.formatRupiah(uiState.allTimeTotalPenjualanRp),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (uiState.allPenjualan.isEmpty()) {
                        item {
                            EmptyNestState(
                                title = "Belum Ada Riwayat Penjualan Telur",
                                message = "Catat penjualan eceran 3 butir, ¼ kg, ½ kg, atau 1 kg untuk melihat riwayatnya.",
                                actionLabel = "Catat Penjualan",
                                onAction = onAddSale,
                            )
                        }
                    } else {
                        items(uiState.allPenjualan, key = { it.id }) { sale ->
                            SharedSaleRecordCard(
                                sale = sale,
                                showDate = true,
                                onEdit = { onEditSale(sale) },
                                onDelete = { onDeleteSale(sale) },
                            )
                        }
                    }
                }

                RiwayatCategory.PAKAN -> {
                    item {
                        MiniStatPill(
                            icon = Icons.Rounded.ShoppingBag,
                            label = "Total Pembelian Pakan (${uiState.allBelanja.size} transaksi)",
                            value = DateUtils.formatRupiah(uiState.allTimeTotalBelanjaRp),
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (uiState.allBelanja.isEmpty()) {
                        item {
                            EmptyNestState(
                                title = "Belum Ada Riwayat Pembelian Pakan",
                                message = "Catat belanja Pur GT, jagung giling, dedak, tepung ikan, kalsium, atau vitamin.",
                                actionLabel = "Catat Belanja Pakan",
                                onAction = onAddBelanja,
                            )
                        }
                    } else {
                        items(uiState.allBelanja, key = { it.id }) { item ->
                            SharedBelanjaRecordCard(
                                item = item,
                                onEdit = { onEditBelanja(item) },
                                onDelete = { onDeleteBelanja(item) },
                            )
                        }
                    }
                }

                RiwayatCategory.AYAM -> {
                    item {
                        MiniStatPill(
                            icon = Icons.Rounded.Pets,
                            label = "Total Pembelian Ayam (${uiState.pembelianAyamList.size} transaksi)",
                            value = DateUtils.formatRupiah(uiState.allTimeTotalAsetAyamRp),
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (uiState.pembelianAyamList.isEmpty()) {
                        item {
                            EmptyNestState(
                                title = "Belum Ada Riwayat Pembelian Ayam",
                                message = "Catat pembelian ayam baru dengan harga manual di sini atau di tab Belanja → Ayam & Kandang.",
                                actionLabel = "Catat Pembelian Ayam",
                                onAction = { onAddAset(KategoriAset.AYAM) },
                            )
                        }
                    } else {
                        items(uiState.pembelianAyamList, key = { it.id }) { item ->
                            SharedAsetRecordCard(
                                item = item,
                                onEdit = { onEditAset(item) },
                                onDelete = { onDeleteAset(item) },
                            )
                        }
                    }
                }

                RiwayatCategory.KANDANG -> {
                    item {
                        MiniStatPill(
                            icon = Icons.Rounded.GridView,
                            label = "Total Pembelian Kandang (${uiState.pembelianKandangList.size} transaksi)",
                            value = DateUtils.formatRupiah(uiState.allTimeTotalAsetKandangRp),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (uiState.pembelianKandangList.isEmpty()) {
                        item {
                            EmptyNestState(
                                title = "Belum Ada Riwayat Pembelian Kandang",
                                message = "Catat pembelian unit kandang baru dengan harga manual di sini atau di tab Belanja → Ayam & Kandang.",
                                actionLabel = "Catat Pembelian Kandang",
                                onAction = { onAddAset(KategoriAset.KANDANG) },
                            )
                        }
                    } else {
                        items(uiState.pembelianKandangList, key = { it.id }) { item ->
                            SharedAsetRecordCard(
                                item = item,
                                onEdit = { onEditAset(item) },
                                onDelete = { onDeleteAset(item) },
                            )
                        }
                    }
                }
            }
        }
    }
}
