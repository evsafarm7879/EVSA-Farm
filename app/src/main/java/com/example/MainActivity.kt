package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Egg
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.KategoriAset
import com.example.ui.components.AddKandangDialog
import com.example.ui.components.AsetInputSheet
import com.example.ui.components.BelanjaInputSheet
import com.example.ui.components.DeleteAsetConfirmDialog
import com.example.ui.components.DeleteBelanjaConfirmDialog
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.DeleteKandangConfirmDialog
import com.example.ui.components.DeleteSaleConfirmDialog
import com.example.ui.components.EditKandangDialog
import com.example.ui.components.PenjualanInputSheet
import com.example.ui.components.ProduksiInputSheet
import com.example.ui.components.SplashLoadingScreen
import com.example.ui.screens.BelanjaScreen
import com.example.ui.screens.BerandaScreen
import com.example.ui.screens.KandangScreen
import com.example.ui.screens.PenjualanScreen
import com.example.ui.screens.RiwayatScreen
import com.example.ui.theme.EvsaFarmTheme
import com.example.ui.viewmodel.BelanjaSubTab
import com.example.ui.viewmodel.FarmTab
import com.example.ui.viewmodel.FarmViewModel
import com.example.ui.viewmodel.RiwayatCategory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: FarmViewModel by viewModels {
        FarmViewModel.Factory((application as EvsaFarmApp).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EvsaFarmTheme {
                EvsaFarmRoot(viewModel = viewModel)
            }
        }
    }
}

private fun tabIcon(tab: FarmTab, selected: Boolean): ImageVector = when (tab) {
    FarmTab.BERANDA -> if (selected) Icons.Rounded.Egg else Icons.Outlined.Egg
    FarmTab.JUAL -> if (selected) Icons.Rounded.ShoppingBasket else Icons.Outlined.ShoppingBasket
    FarmTab.PAKAN -> if (selected) Icons.Rounded.ShoppingBag else Icons.Outlined.ShoppingBag
    FarmTab.RIWAYAT -> if (selected) Icons.Rounded.BarChart else Icons.Outlined.BarChart
    FarmTab.KANDANG -> if (selected) Icons.Rounded.GridView else Icons.Outlined.GridView
}

@Composable
private fun EvsaFarmRoot(viewModel: FarmViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showLaunchSplash by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (showLaunchSplash) {
            delay(1300)
            showLaunchSplash = false
        }
    }

    // Return to Beranda tab on system back when viewing a secondary tab
    BackHandler(enabled = uiState.selectedTab != FarmTab.BERANDA) {
        viewModel.selectTab(FarmTab.BERANDA)
    }

    LaunchedEffect(uiState.statusMessage) {
        val message = uiState.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessage()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                val fabLabel = when (uiState.selectedTab) {
                    FarmTab.JUAL -> "Jual"
                    FarmTab.PAKAN -> if (uiState.selectedBelanjaSubTab == BelanjaSubTab.AYAM_KANDANG) "Beli" else "Belanja"
                    FarmTab.RIWAYAT -> when (uiState.selectedRiwayatCategory) {
                        RiwayatCategory.PENJUALAN -> "Jual"
                        RiwayatCategory.PAKAN -> "Pakan"
                        RiwayatCategory.AYAM -> "Ayam"
                        RiwayatCategory.KANDANG -> "Kandang"
                        else -> "Catat"
                    }
                    FarmTab.KANDANG -> "Kandang"
                    else -> "Catat"
                }
                val fabDesc = when (uiState.selectedTab) {
                    FarmTab.JUAL -> "Tambah penjualan telur"
                    FarmTab.PAKAN -> if (uiState.selectedBelanjaSubTab == BelanjaSubTab.AYAM_KANDANG) {
                        "Tambah pembelian ayam atau kandang"
                    } else {
                        "Tambah belanja pakan"
                    }
                    FarmTab.RIWAYAT -> when (uiState.selectedRiwayatCategory) {
                        RiwayatCategory.PENJUALAN -> "Tambah penjualan telur"
                        RiwayatCategory.PAKAN -> "Tambah pembelian pakan"
                        RiwayatCategory.AYAM -> "Tambah pembelian ayam"
                        RiwayatCategory.KANDANG -> "Tambah pembelian kandang"
                        else -> "Tambah catatan produksi"
                    }
                    FarmTab.KANDANG -> "Tambah kandang dan jumlah ayam"
                    else -> "Tambah catatan produksi"
                }
                val fabTag = when (uiState.selectedTab) {
                    FarmTab.JUAL -> "fab_add_sale"
                    FarmTab.PAKAN -> if (uiState.selectedBelanjaSubTab == BelanjaSubTab.AYAM_KANDANG) {
                        "fab_add_aset"
                    } else {
                        "fab_add_belanja"
                    }
                    FarmTab.RIWAYAT -> when (uiState.selectedRiwayatCategory) {
                        RiwayatCategory.PENJUALAN -> "fab_add_sale"
                        RiwayatCategory.PAKAN -> "fab_add_belanja"
                        RiwayatCategory.AYAM, RiwayatCategory.KANDANG -> "fab_add_aset"
                        else -> "fab_add_produksi"
                    }
                    FarmTab.KANDANG -> "fab_add_kandang"
                    else -> "fab_add_produksi"
                }
                ExtendedFloatingActionButton(
                    onClick = {
                        when (uiState.selectedTab) {
                            FarmTab.JUAL -> viewModel.openAddSaleSheet()
                            FarmTab.PAKAN -> if (uiState.selectedBelanjaSubTab == BelanjaSubTab.AYAM_KANDANG) {
                                val defaultKategori = if (uiState.selectedAsetKategoriKode == KategoriAset.KANDANG.kode) {
                                    KategoriAset.KANDANG
                                } else {
                                    KategoriAset.AYAM
                                }
                                viewModel.openAddAsetSheet(defaultKategori)
                            } else {
                                viewModel.openAddBelanjaSheet()
                            }
                            FarmTab.RIWAYAT -> when (uiState.selectedRiwayatCategory) {
                                RiwayatCategory.PENJUALAN -> viewModel.openAddSaleSheet()
                                RiwayatCategory.PAKAN -> viewModel.openAddBelanjaSheet()
                                RiwayatCategory.AYAM -> viewModel.openAddAsetSheet(KategoriAset.AYAM)
                                RiwayatCategory.KANDANG -> viewModel.openAddAsetSheet(KategoriAset.KANDANG)
                                else -> viewModel.openAddSheet(uiState.kandangList.firstOrNull()?.id ?: 1)
                            }
                            FarmTab.KANDANG -> viewModel.openAddKandangDialog()
                            else -> viewModel.openAddSheet(uiState.kandangList.firstOrNull()?.id ?: 1)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = fabDesc,
                        )
                    },
                    text = { Text(fabLabel) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag(fabTag),
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        FarmTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_tab_${tab.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        FarmTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_tab_${tab.route}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(
                        targetState = uiState.selectedTab,
                        animationSpec = tween(durationMillis = 220),
                        label = "tab_crossfade",
                    ) { tab ->
                        when (tab) {
                            FarmTab.BERANDA -> BerandaScreen(
                                uiState = uiState,
                                onShiftDate = viewModel::shiftDate,
                                onSelectDate = viewModel::selectDate,
                                onAddForKandang = viewModel::openAddSheet,
                                onOpenSaleSheet = { viewModel.openAddSaleSheet() },
                                onOpenBelanjaSheet = { viewModel.openAddBelanjaSheet() },
                                onEditRecord = viewModel::openEditSheet,
                                onDeleteRecord = viewModel::requestDeleteRecord,
                            )

                            FarmTab.JUAL -> PenjualanScreen(
                                uiState = uiState,
                                onSelectFilter = viewModel::setSalesPaketFilter,
                                onAddSale = viewModel::openAddSaleSheet,
                                onEditSale = viewModel::openEditSaleSheet,
                                onDeleteSale = viewModel::requestDeleteSale,
                            )

                            FarmTab.PAKAN -> BelanjaScreen(
                                uiState = uiState,
                                onSelectSubTab = viewModel::selectBelanjaSubTab,
                                onSelectFilter = viewModel::setBelanjaJenisFilter,
                                onSelectAsetFilter = viewModel::setAsetKategoriFilter,
                                onAddBelanja = viewModel::openAddBelanjaSheet,
                                onEditBelanja = viewModel::openEditBelanjaSheet,
                                onDeleteBelanja = viewModel::requestDeleteBelanja,
                                onAddAset = viewModel::openAddAsetSheet,
                                onEditAset = viewModel::openEditAsetSheet,
                                onDeleteAset = viewModel::requestDeleteAset,
                            )

                            FarmTab.RIWAYAT -> RiwayatScreen(
                                uiState = uiState,
                                onSelectCategory = viewModel::selectRiwayatCategory,
                                onSelectFilter = viewModel::setHistoryFilter,
                                onAddRecord = { viewModel.openAddSheet(uiState.selectedHistoryKandangId ?: 1) },
                                onEditRecord = viewModel::openEditSheet,
                                onDeleteRecord = viewModel::requestDeleteRecord,
                                onAddSale = { viewModel.openAddSaleSheet() },
                                onEditSale = viewModel::openEditSaleSheet,
                                onDeleteSale = viewModel::requestDeleteSale,
                                onAddBelanja = { viewModel.openAddBelanjaSheet() },
                                onEditBelanja = viewModel::openEditBelanjaSheet,
                                onDeleteBelanja = viewModel::requestDeleteBelanja,
                                onAddAset = viewModel::openAddAsetSheet,
                                onEditAset = viewModel::openEditAsetSheet,
                                onDeleteAset = viewModel::requestDeleteAset,
                            )

                            FarmTab.KANDANG -> KandangScreen(
                                uiState = uiState,
                                onAddKandang = viewModel::openAddKandangDialog,
                                onAdjustPopulation = viewModel::adjustKandangPopulation,
                                onEditKandang = viewModel::openEditKandangDialog,
                                onCopyCsv = {
                                    scope.launch {
                                        val csv = viewModel.generateCsvReport()
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("EvsaFarm CSV", csv))
                                        val totalRows = uiState.produksiRowCount +
                                            uiState.penjualanRowCount +
                                            uiState.belanjaRowCount +
                                            uiState.pembelianAsetRowCount
                                        viewModel.showMessage("CSV ($totalRows baris SQL) disalin ke clipboard.")
                                    }
                                },
                                onShareReport = {
                                    val report = viewModel.buildTextReport()
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, report)
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "Bagikan Laporan EvsaFarm")
                                    context.startActivity(shareIntent)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    // Input bottom sheet for adding/editing daily production records
    val activeDraft = uiState.inputSheet
    if (activeDraft != null && uiState.kandangList.isNotEmpty()) {
        ProduksiInputSheet(
            draft = activeDraft,
            kandangList = uiState.kandangList,
            onUpdate = viewModel::updateInputSheet,
            onSave = viewModel::saveInputSheet,
            onDismiss = viewModel::closeInputSheet,
        )
    }

    // Add coop dialog
    if (uiState.showAddKandangDialog) {
        AddKandangDialog(
            errorText = uiState.kandangFormError,
            onClearError = viewModel::clearKandangFormError,
            onDismiss = viewModel::dismissAddKandangDialog,
            onSave = { nomor, count, note ->
                viewModel.addNewKandang(nomor, count, note)
            },
        )
    }

    // Edit coop dialog
    val editingKandang = uiState.editingKandang
    if (editingKandang != null) {
        EditKandangDialog(
            kandang = editingKandang,
            errorText = uiState.kandangFormError,
            onClearError = viewModel::clearKandangFormError,
            onDismiss = viewModel::dismissEditKandangDialog,
            onDelete = if (uiState.kandangList.size > 1) {
                {
                    viewModel.dismissEditKandangDialog()
                    viewModel.requestDeleteKandang(editingKandang)
                }
            } else {
                null
            },
            onSave = { newNomor, newCount, newNote ->
                viewModel.saveKandangUpdate(editingKandang, newNomor, newCount, newNote)
            },
        )
    }

    // Delete coop confirmation dialog
    val pendingDeleteKandang = uiState.pendingDeleteKandang
    if (pendingDeleteKandang != null) {
        DeleteKandangConfirmDialog(
            kandang = pendingDeleteKandang,
            onDismiss = viewModel::dismissDeleteKandangDialog,
            onConfirm = viewModel::confirmDeleteKandang,
        )
    }

    // Delete record confirmation dialog
    val pendingDelete = uiState.pendingDeleteRecord
    if (pendingDelete != null) {
        DeleteConfirmDialog(
            record = pendingDelete,
            onDismiss = viewModel::dismissDeleteDialog,
            onConfirm = viewModel::confirmDeleteRecord,
        )
    }

    // Input bottom sheet for adding/editing egg sales
    val activeSaleDraft = uiState.saleInputSheet
    if (activeSaleDraft != null) {
        PenjualanInputSheet(
            draft = activeSaleDraft,
            onUpdate = viewModel::updateSaleInputSheet,
            onSave = viewModel::saveSaleInputSheet,
            onDismiss = viewModel::closeSaleInputSheet,
        )
    }

    // Delete sale confirmation dialog
    val pendingDeleteSale = uiState.pendingDeleteSale
    if (pendingDeleteSale != null) {
        DeleteSaleConfirmDialog(
            sale = pendingDeleteSale,
            onDismiss = viewModel::dismissDeleteSaleDialog,
            onConfirm = viewModel::confirmDeleteSale,
        )
    }

    // Input bottom sheet for adding/editing feed purchases
    val activeBelanjaDraft = uiState.belanjaInputSheet
    if (activeBelanjaDraft != null) {
        BelanjaInputSheet(
            draft = activeBelanjaDraft,
            onUpdate = viewModel::updateBelanjaInputSheet,
            onSave = viewModel::saveBelanjaInputSheet,
            onDismiss = viewModel::closeBelanjaInputSheet,
        )
    }

    // Delete feed purchase confirmation dialog
    val pendingDeleteBelanja = uiState.pendingDeleteBelanja
    if (pendingDeleteBelanja != null) {
        DeleteBelanjaConfirmDialog(
            item = pendingDeleteBelanja,
            onDismiss = viewModel::dismissDeleteBelanjaDialog,
            onConfirm = viewModel::confirmDeleteBelanja,
        )
    }

    // Input bottom sheet for adding/editing chicken & coop purchases
    val activeAsetDraft = uiState.asetInputSheet
    if (activeAsetDraft != null) {
        AsetInputSheet(
            draft = activeAsetDraft,
            onUpdate = viewModel::updateAsetInputSheet,
            onSave = viewModel::saveAsetInputSheet,
            onDismiss = viewModel::closeAsetInputSheet,
        )
    }

    // Delete chicken/coop purchase confirmation dialog
    val pendingDeleteAset = uiState.pendingDeleteAset
    if (pendingDeleteAset != null) {
        DeleteAsetConfirmDialog(
            item = pendingDeleteAset,
            onDismiss = viewModel::dismissDeleteAsetDialog,
            onConfirm = viewModel::confirmDeleteAset,
        )
    }

    AnimatedVisibility(
        visible = showLaunchSplash || uiState.isLoading,
        exit = fadeOut(animationSpec = tween(durationMillis = 420)),
    ) {
        SplashLoadingScreen()
    }
}
