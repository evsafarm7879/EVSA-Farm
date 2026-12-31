package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.example.data.local.KandangEntity
import com.example.ui.viewmodel.InputSheetState
import com.example.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProduksiInputSheet(
    draft: InputSheetState,
    kandangList: List<KandangEntity>,
    onUpdate: ((InputSheetState) -> InputSheetState) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedKandang = remember(draft.kandangId, kandangList) {
        kandangList.find { it.id == draft.kandangId }
    }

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
                    text = if (draft.editingId == 0L) "Catat Produksi Harian" else "Ubah Catatan Produksi",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Data langsung disimpan ke tabel SQL produksi_harian.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Coop selector (1, 2, 3, 4)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Pilih Kandang",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    kandangList.forEach { k ->
                        val isSelected = draft.kandangId == k.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { onUpdate { it.copy(kandangId = k.id) } },
                            label = {
                                Text(
                                    text = k.nomor,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("sheet_kandang_${k.nomor}"),
                        )
                    }
                }
                if (selectedKandang != null) {
                    Text(
                        text = "Kandang ${selectedKandang.nomor} · ${selectedKandang.jumlahAyam} ekor ayam aktif",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Date row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tanggal Pencatatan",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("sheet_date_button"),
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

            // Session selector: Pagi, Siang, Sore
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Sesi Produksi Telur",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                val sesiOptions = listOf("Pagi", "Siang", "Sore")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    sesiOptions.forEach { option ->
                        val isSelected = draft.sesi == option
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onUpdate {
                                    it.copy(
                                        sesi = option,
                                        pakanGram = if (option == "Siang") "" else it.pakanGram,
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sheet_sesi_${option.lowercase()}"),
                        )
                    }
                }
            }

            // Egg inputs
            NumberStepperRow(
                label = "Telur Utuh",
                subtitle = "Kondisi bagus / layak jual",
                value = draft.telurUtuh,
                onValueChange = { next -> onUpdate { it.copy(telurUtuh = next) } },
                accentColor = MaterialTheme.colorScheme.primary,
                testTagPrefix = "sheet_telur_utuh",
            )

            NumberStepperRow(
                label = "Telur Retak / Pecah",
                subtitle = "Cangkang rusak atau cacat",
                value = draft.telurRetak,
                onValueChange = { next -> onUpdate { it.copy(telurRetak = next) } },
                accentColor = MaterialTheme.colorScheme.error,
                testTagPrefix = "sheet_telur_retak",
            )

            // Total eggs live pill
            val totalEggs = draft.telurUtuh + draft.telurRetak
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Total Panen Telur",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Text(
                        text = "$totalEggs butir",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }

            // Feed input in grams — ONLY for Pagi and Sore sessions
            if (draft.sesi == "Pagi" || draft.sesi == "Sore") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draft.pakanGram,
                        onValueChange = { raw ->
                            onUpdate { it.copy(pakanGram = raw.filter { c -> c.isDigit() }.take(6)) }
                        },
                        label = { Text("Pemberian Pakan ${draft.sesi} (gram)") },
                        placeholder = { Text("Contoh: 550") },
                        supportingText = {
                            Text("Input pemberian pakan hanya tersedia untuk sesi Pagi dan Sore.")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sheet_pakan_input"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(250, 500, 750, 1000).forEach { preset ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                onClick = { onUpdate { it.copy(pakanGram = preset.toString()) } },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sheet_pakan_preset_$preset"),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = if (preset >= 1000) "1 kg" else "${preset}g",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "Pemberian Pakan Nonaktif di Sesi Siang",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Sesi Siang hanya mencatat panen telur & kondisi ayam. Pemberian pakan dicatat di sesi Pagi dan Sore saja.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Mortality & sick inputs
            NumberStepperRow(
                label = "Ayam Mati",
                subtitle = "Mortalitas hari ini",
                value = draft.ayamMati,
                onValueChange = { next -> onUpdate { it.copy(ayamMati = next) } },
                accentColor = MaterialTheme.colorScheme.error,
                testTagPrefix = "sheet_ayam_mati",
            )

            if (draft.ayamMati > 0) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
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
                                text = "Kurangi populasi aktif kandang",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Text(
                                text = "Otomatis ubah jumlah ayam di tabel kandang SQL",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                            )
                        }
                        Switch(
                            checked = draft.kurangiPopulasi,
                            onCheckedChange = { checked -> onUpdate { it.copy(kurangiPopulasi = checked) } },
                            modifier = Modifier.testTag("sheet_kurangi_populasi_switch"),
                        )
                    }
                }
            }

            NumberStepperRow(
                label = "Ayam Sakit / Lemas",
                subtitle = "Untuk pemantauan kesehatan",
                value = draft.ayamSakit,
                onValueChange = { next -> onUpdate { it.copy(ayamSakit = next) } },
                accentColor = MaterialTheme.colorScheme.secondary,
                testTagPrefix = "sheet_ayam_sakit",
            )

            // Notes
            OutlinedTextField(
                value = draft.catatan,
                onValueChange = { text -> onUpdate { it.copy(catatan = text) } },
                label = { Text("Catatan (Opsional)") },
                placeholder = { Text("Mis. ganti sekam, beri vitamin, suhu panas") },
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sheet_catatan_input"),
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
                        .testTag("sheet_save_button"),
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
