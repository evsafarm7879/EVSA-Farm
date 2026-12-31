package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.KategoriAset
import com.example.data.local.PembelianAsetEntity
import com.example.ui.viewmodel.AsetInputSheetState
import com.example.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsetInputSheet(
    draft: AsetInputSheetState,
    onUpdate: ((AsetInputSheetState) -> AsetInputSheetState) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDatePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column {
                Text(
                    text = if (draft.editingId == 0L) "Catat ${draft.kategori.label}" else "Ubah ${draft.kategori.label}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Data tersimpan permanen di tabel SQL pembelian_aset.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Date selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tanggal Pembelian",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("aset_sheet_date_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = DateUtils.formatShortDateLabel(draft.tanggal),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            // Category selector: Ayam vs Kandang
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KategoriAset.entries.forEach { kat ->
                    val isSelected = draft.kategori == kat
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onUpdate { it.copy(kategori = kat) } }
                            .testTag("aset_kategori_${kat.kode.lowercase()}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (kat == KategoriAset.AYAM) "Ayam" else "Kandang",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Terpilih",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Item name
            OutlinedTextField(
                value = draft.namaItem,
                onValueChange = { text -> onUpdate { it.copy(namaItem = text) } },
                label = { Text("Nama / Jenis ${if (draft.kategori == KategoriAset.AYAM) "Ayam" else "Kandang"}") },
                placeholder = { Text(draft.kategori.placeholderNama) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("aset_nama_input"),
            )

            // Quantity stepper
            NumberStepperRow(
                label = "Jumlah (${draft.kategori.satuanLabel})",
                subtitle = if (draft.kategori == KategoriAset.AYAM) "Banyak ekor yang dibeli" else "Banyak unit kandang yang dibeli",
                value = draft.jumlah,
                onValueChange = { next -> onUpdate { it.copy(jumlah = next.coerceAtLeast(1)) } },
                minValue = 1,
                maxValue = 500,
                accentColor = MaterialTheme.colorScheme.primary,
                testTagPrefix = "aset_jumlah",
            )

            // Manual total price mode toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = "Input Total Harga Langsung",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Aktifkan jika membeli borongan",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = draft.inputTotalLangsung,
                        onCheckedChange = { checked -> onUpdate { it.copy(inputTotalLangsung = checked) } },
                        modifier = Modifier.testTag("aset_total_mode_switch"),
                    )
                }
            }

            if (draft.inputTotalLangsung) {
                OutlinedTextField(
                    value = draft.totalManualText,
                    onValueChange = { raw ->
                        onUpdate { it.copy(totalManualText = raw.filter { c -> c.isDigit() }.take(10)) }
                    },
                    label = { Text("Total Harga Beli Manual (Rp)") },
                    placeholder = { Text("Contoh: 450000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("aset_total_manual_input"),
                )
            } else {
                OutlinedTextField(
                    value = draft.hargaSatuanText,
                    onValueChange = { raw ->
                        onUpdate { it.copy(hargaSatuanText = raw.filter { c -> c.isDigit() }.take(10)) }
                    },
                    label = { Text("Harga per ${draft.kategori.satuanLabel} (Rp)") },
                    placeholder = { Text(if (draft.kategori == KategoriAset.AYAM) "Contoh: 95000" else "Contoh: 350000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("aset_harga_satuan_input"),
                )
            }

            // Live total highlight
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Total ${draft.kategori.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Text(
                            text = "${draft.jumlah} ${draft.kategori.satuanLabel} · @${DateUtils.formatRupiah(draft.effectiveHargaSatuan)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                        )
                    }
                    Text(
                        text = DateUtils.formatRupiah(draft.computedTotalHarga),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }

            OutlinedTextField(
                value = draft.penjual,
                onValueChange = { text -> onUpdate { it.copy(penjual = text) } },
                label = { Text("Penjual / Toko (Opsional)") },
                placeholder = { Text("Mis. Peternakan Berkah") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("aset_penjual_input"),
            )

            OutlinedTextField(
                value = draft.catatan,
                onValueChange = { text -> onUpdate { it.copy(catatan = text) } },
                label = { Text("Catatan (Opsional)") },
                placeholder = { Text("Mis. usia 18 minggu / bahan kayu") },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("aset_catatan_input"),
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                ) {
                    Text("Batal")
                }
                Button(
                    onClick = onSave,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(2f)
                        .height(52.dp)
                        .testTag("aset_save_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (draft.editingId == 0L) "Simpan ke SQL" else "Perbarui SQL",
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.isoToEpochMillis(draft.tanggal),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onUpdate { it.copy(tanggal = DateUtils.epochMillisToIso(millis)) }
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun DeleteAsetConfirmDialog(
    item: PembelianAsetEntity,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Hapus ${item.kategoriEnum.label}?",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Text(
                text = "${item.namaItem} (${item.formatJumlah()}, ${DateUtils.formatRupiah(item.totalHarga)}) " +
                    "pada ${DateUtils.formatShortDateLabel(item.tanggal)} akan dihapus dari SQL.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("confirm_delete_aset_button"),
            ) {
                Text("Hapus")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}
