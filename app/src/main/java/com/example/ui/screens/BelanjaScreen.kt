package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BelanjaPakanEntity
import com.example.data.local.JenisBelanjaPakan
import com.example.data.local.KategoriAset
import com.example.data.local.PembelianAsetEntity
import com.example.ui.components.EmptyNestState
import com.example.ui.components.MiniStatPill
import com.example.ui.components.SharedAsetRecordCard
import com.example.ui.viewmodel.BelanjaSubTab
import com.example.ui.viewmodel.FarmUiState
import com.example.util.DateUtils

private fun jenisIcon(jenis: JenisBelanjaPakan): ImageVector = when (jenis) {
    JenisBelanjaPakan.PUR_GT -> Icons.Rounded.Inventory2
    JenisBelanjaPakan.JAGUNG_GILING -> Icons.Rounded.Grain
    JenisBelanjaPakan.DEDAK -> Icons.Rounded.ShoppingBag
    JenisBelanjaPakan.TEPUNG_IKAN -> Icons.Rounded.SetMeal
    JenisBelanjaPakan.KALSIUM -> Icons.Rounded.Science
    JenisBelanjaPakan.VITAMIN -> Icons.Rounded.Medication
}

@Composable
fun BelanjaScreen(
    uiState: FarmUiState,
    onSelectSubTab: (BelanjaSubTab) -> Unit,
    onSelectFilter: (String?) -> Unit,
    onSelectAsetFilter: (String?) -> Unit,
    onAddBelanja: (JenisBelanjaPakan) -> Unit,
    onEditBelanja: (BelanjaPakanEntity) -> Unit,
    onDeleteBelanja: (BelanjaPakanEntity) -> Unit,
    onAddAset: (KategoriAset) -> Unit,
    onEditAset: (PembelianAsetEntity) -> Unit,
    onDeleteAset: (PembelianAsetEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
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
                        text = "Belanja & Pembelian",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Catat belanja pakan, pembelian ayam, dan pembelian kandang ke SQL.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Segmented Sub-Tab Bar: Pakan | Ayam & Kandang
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        BelanjaSubTab.entries.forEach { subTab ->
                            val selected = uiState.selectedBelanjaSubTab == subTab
                            Surface(
                                onClick = { onSelectSubTab(subTab) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                                shadowElevation = if (selected) 2.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("belanja_subtab_${subTab.name.lowercase()}"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = subTab.label,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (uiState.selectedBelanjaSubTab == BelanjaSubTab.PAKAN) {
                // Summary Hero Card for Feed Spending
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column {
                                    Text(
                                        text = "Total Belanja Pakan (SQL)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                    )
                                    Text(
                                        text = DateUtils.formatRupiah(uiState.allTimeTotalBelanjaRp),
                                        style = MaterialTheme.typography.displayMedium,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                                ) {
                                    Text(
                                        text = "${uiState.belanjaRowCount} belanja",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Selisih Bersih Total (Jual − Semua Belanja)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                                    )
                                    Text(
                                        text = DateUtils.formatRupiah(uiState.allTimeNetBalanceRp),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick-add 2x3 Grid for 6 requested items
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Tambah Cepat Belanja Pakan",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Ketuk jenis bahan untuk isi jumlah & harga per kg manual",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                val jenisRows = JenisBelanjaPakan.entries.chunked(2)
                items(jenisRows) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowItems.forEach { jenis ->
                            QuickBelanjaCard(
                                jenis = jenis,
                                onClick = { onAddBelanja(jenis) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Filter Chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = uiState.selectedBelanjaJenisKode == null,
                            onClick = { onSelectFilter(null) },
                            label = { Text("Semua") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("filter_belanja_all"),
                        )
                        JenisBelanjaPakan.entries.forEach { jenis ->
                            FilterChip(
                                selected = uiState.selectedBelanjaJenisKode == jenis.kode,
                                onClick = { onSelectFilter(jenis.kode) },
                                label = { Text(jenis.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("filter_belanja_${jenis.kode.lowercase()}"),
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MiniStatPill(
                            icon = Icons.Rounded.ShoppingBag,
                            label = "Subtotal",
                            value = DateUtils.formatRupiah(uiState.filteredBelanjaTotalRp),
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f),
                        )
                        MiniStatPill(
                            icon = Icons.Rounded.ReceiptLong,
                            label = "Transaksi",
                            value = "${uiState.filteredBelanja.size} baris",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                item {
                    Text(
                        text = "Tabel Belanja Pakan",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                if (uiState.filteredBelanja.isEmpty()) {
                    item {
                        EmptyNestState(
                            title = "Tabel Belanja Masih Kosong",
                            message = "Catat pembelian Pur GT, jagung giling, dedak, tepung ikan, kalsium, atau vitamin.",
                            actionLabel = "Catat Belanja Pertama",
                            onAction = { onAddBelanja(JenisBelanjaPakan.PUR_GT) },
                        )
                    }
                } else {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                        .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Tanggal & Item",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1.45f),
                                    )
                                    Text(
                                        text = "Jml & @/kg",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(0.95f),
                                    )
                                    Text(
                                        text = "Total",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(0.9f),
                                    )
                                    Spacer(modifier = Modifier.width(48.dp))
                                }

                                uiState.filteredBelanja.forEachIndexed { index, item ->
                                    if (index > 0) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    }
                                    BelanjaTableRow(
                                        item = item,
                                        onEdit = { onEditBelanja(item) },
                                        onDelete = { onDeleteBelanja(item) },
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Sub-tab: Pembelian Ayam & Kandang (Harga Manual)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "Total Pembelian Ayam & Kandang",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                            )
                            Text(
                                text = DateUtils.formatRupiah(uiState.allTimeTotalAsetRp),
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "Ayam",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                        )
                                        Text(
                                            text = DateUtils.formatRupiah(uiState.allTimeTotalAsetAyamRp),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "Kandang",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                        )
                                        Text(
                                            text = DateUtils.formatRupiah(uiState.allTimeTotalAsetKandangRp),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2 Quick-add buttons: Pembelian Ayam & Pembelian Kandang
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickAsetCard(
                            title = "Beli Ayam",
                            subtitle = "Input harga manual",
                            icon = Icons.Rounded.Pets,
                            onClick = { onAddAset(KategoriAset.AYAM) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_add_aset_ayam"),
                        )
                        QuickAsetCard(
                            title = "Beli Kandang",
                            subtitle = "Input harga manual",
                            icon = Icons.Rounded.GridView,
                            onClick = { onAddAset(KategoriAset.KANDANG) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_add_aset_kandang"),
                        )
                    }
                }

                // Filter chips: Semua, Ayam, Kandang
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = uiState.selectedAsetKategoriKode == null,
                            onClick = { onSelectAsetFilter(null) },
                            label = { Text("Semua") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.height(48.dp).testTag("filter_aset_all"),
                        )
                        FilterChip(
                            selected = uiState.selectedAsetKategoriKode == KategoriAset.AYAM.kode,
                            onClick = { onSelectAsetFilter(KategoriAset.AYAM.kode) },
                            label = { Text("Ayam") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.height(48.dp).testTag("filter_aset_ayam"),
                        )
                        FilterChip(
                            selected = uiState.selectedAsetKategoriKode == KategoriAset.KANDANG.kode,
                            onClick = { onSelectAsetFilter(KategoriAset.KANDANG.kode) },
                            label = { Text("Kandang") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.height(48.dp).testTag("filter_aset_kandang"),
                        )
                    }
                }

                if (uiState.filteredAset.isEmpty()) {
                    item {
                        EmptyNestState(
                            title = "Belum Ada Pembelian Ayam / Kandang",
                            message = "Catat pembelian ayam baru atau kandang beserta harga manualnya. Semua tersimpan aman di tabel SQL pembelian_aset.",
                            actionLabel = "Catat Pembelian Ayam",
                            onAction = { onAddAset(KategoriAset.AYAM) },
                        )
                    }
                } else {
                    items(uiState.filteredAset, key = { it.id }) { item ->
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

@Composable
private fun QuickAsetCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Tambah $title",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun QuickBelanjaCard(
    jenis: JenisBelanjaPakan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("quick_belanja_${jenis.kode.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = jenisIcon(jenis),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = jenis.label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = jenis.defaultSatuan,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Tambah belanja ${jenis.label}",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun BelanjaTableRow(
    item: BelanjaPakanEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
            .testTag("belanja_row_${item.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1.45f).padding(end = 6.dp)) {
            Text(
                text = item.jenisLabel,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val meta = buildString {
                append(DateUtils.formatShortDateLabel(item.tanggal))
                if (item.toko.isNotBlank()) {
                    append(" · ")
                    append(item.toko)
                }
            }
            Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(
            modifier = Modifier.weight(0.95f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = item.formatJumlah(),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            if (item.hargaPerKg > 0) {
                val unitLabel = if (item.satuan == "kg" || item.satuan == "gram") "kg" else item.satuan
                Text(
                    text = "@${DateUtils.formatRupiah(item.hargaPerKg)}/$unitLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            text = DateUtils.formatRupiah(item.totalHarga),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.9f),
            maxLines = 1,
        )
        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_belanja_${item.id}"),
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Hapus belanja ${item.jenisLabel}",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
