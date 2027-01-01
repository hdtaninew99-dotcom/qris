package com.example.ui.admin

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.auth.signOutAdmin
import com.example.data.model.FarmerRegistration
import com.example.data.model.UiState
import com.example.data.model.formatPhoneDisplay
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.WhatsAppColor
import com.example.util.CsvExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AdminViewModel,
    adminEmail: String,
    onBackToFarmer: () -> Unit,
    onSignedOut: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val farmersState by viewModel.farmersState.collectAsStateWithLifecycle()
    val filteredFarmers by viewModel.filteredFarmers.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val availableProvinces by viewModel.availableProvinces.collectAsStateWithLifecycle()
    val availableCommodities by viewModel.availableCommodities.collectAsStateWithLifecycle()
    val summary by viewModel.summaryData.collectAsStateWithLifecycle()
    val qrUrlInput by viewModel.qrUrlInput.collectAsStateWithLifecycle()
    val activeQrUrl by viewModel.activeQrUrl.collectAsStateWithLifecycle()
    val isSavingQr by viewModel.isSavingQr.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingFarmer by remember { mutableStateOf<FarmerRegistration?>(null) }
    var deletingFarmer by remember { mutableStateOf<FarmerRegistration?>(null) }

    LaunchedEffect(message) {
        val current = message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(current)
        viewModel.clearMessage()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EmeraldDeep,
                    titleContentColor = Color.White,
                    navigationIconContentColor = GoldBright,
                    actionIconContentColor = GoldBright
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBackToFarmer,
                        modifier = Modifier.testTag("dashboard_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_button)
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Admin HD TANI",
                            style = MaterialTheme.typography.titleLarge.copy(color = GoldBright)
                        )
                        Text(
                            text = adminEmail,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val listToExport = filteredFarmers.ifEmpty {
                                (farmersState as? UiState.Success)?.data ?: emptyList()
                            }
                            if (listToExport.isEmpty()) {
                                viewModel.postMessage("Belum ada data petani untuk diekspor.")
                            } else {
                                CsvExporter.shareCsv(context, listToExport)
                                    .onFailure {
                                        viewModel.postMessage("Gagal mengekspor CSV.")
                                    }
                            }
                        },
                        modifier = Modifier.testTag("export_csv_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FileDownload,
                            contentDescription = stringResource(R.string.cd_export_csv)
                        )
                    }
                    IconButton(
                        onClick = {
                            signOutAdmin(
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = onSignedOut
                            )
                        },
                        modifier = Modifier.testTag("admin_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.cd_sign_out)
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.Groups, contentDescription = null) },
                    label = { Text("Petani") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldDeep,
                        selectedTextColor = EmeraldDeep,
                        indicatorColor = GoldSoft
                    ),
                    modifier = Modifier.testTag("tab_farmers")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.BarChart, contentDescription = null) },
                    label = { Text("Ringkasan") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldDeep,
                        selectedTextColor = EmeraldDeep,
                        indicatorColor = GoldSoft
                    ),
                    modifier = Modifier.testTag("tab_summary")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.QrCode2, contentDescription = null) },
                    label = { Text("Kode QR") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldDeep,
                        selectedTextColor = EmeraldDeep,
                        indicatorColor = GoldSoft
                    ),
                    modifier = Modifier.testTag("tab_qr")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> FarmersListTab(
                    farmersState = farmersState,
                    filteredFarmers = filteredFarmers,
                    filter = filter,
                    availableProvinces = availableProvinces,
                    availableCommodities = availableCommodities,
                    onQueryChange = viewModel::onQueryChange,
                    onSelectProvince = viewModel::onSelectProvince,
                    onSelectCommodity = viewModel::onSelectCommodity,
                    onResetFilters = viewModel::resetFilters,
                    onEdit = { editingFarmer = it },
                    onDelete = { deletingFarmer = it },
                    onWhatsApp = { farmer -> openWhatsAppChat(context, farmer.whatsapp) }
                )
                1 -> AdminSummaryTab(summary = summary)
                2 -> AdminQrTab(
                    qrUrlInput = qrUrlInput,
                    activeQrUrl = activeQrUrl,
                    isSavingQr = isSavingQr,
                    onQrUrlInputChange = viewModel::onQrUrlInputChange,
                    onSaveQrUrl = viewModel::saveAndUpdateQrUrl,
                    onShowMessage = viewModel::postMessage
                )
            }
        }
    }

    editingFarmer?.let { farmer ->
        EditFarmerDialog(
            farmer = farmer,
            onDismiss = { editingFarmer = null },
            onSave = { name, village, district, regency, province, commodities, other, area, unit ->
                val id = farmer.id.ifBlank { farmer.whatsapp }
                viewModel.updateFarmer(
                    farmerId = id,
                    fullName = name,
                    village = village,
                    district = district,
                    regency = regency,
                    province = province,
                    commodities = commodities,
                    otherCommodity = other,
                    landArea = area,
                    landUnit = unit,
                    onComplete = { editingFarmer = null }
                )
            }
        )
    }

    deletingFarmer?.let { farmer ->
        DeleteFarmerDialog(
            farmer = farmer,
            onDismiss = { deletingFarmer = null },
            onConfirmDelete = {
                viewModel.deleteFarmer(farmer) { deletingFarmer = null }
            }
        )
    }
}

@Composable
private fun FarmersListTab(
    farmersState: UiState<List<FarmerRegistration>>,
    filteredFarmers: List<FarmerRegistration>,
    filter: AdminDashboardFilter,
    availableProvinces: List<String>,
    availableCommodities: List<String>,
    onQueryChange: (String) -> Unit,
    onSelectProvince: (String?) -> Unit,
    onSelectCommodity: (String?) -> Unit,
    onResetFilters: () -> Unit,
    onEdit: (FarmerRegistration) -> Unit,
    onDelete: (FarmerRegistration) -> Unit,
    onWhatsApp: (FarmerRegistration) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Search Input
            OutlinedTextField(
                value = filter.query,
                onValueChange = onQueryChange,
                placeholder = { Text("Cari nama, WhatsApp, desa, atau komoditas...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = EmeraldPrimary) },
                trailingIcon = {
                    if (filter.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_search_input")
            )

            // Province & Commodity Filter Chips
            if (availableProvinces.isNotEmpty() || availableCommodities.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (filter.selectedProvince != null || filter.selectedCommodity != null) {
                        TextButton(onClick = onResetFilters) {
                            Text("Reset Filter", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    availableProvinces.forEach { province ->
                        FilterChip(
                            selected = filter.selectedProvince == province,
                            onClick = {
                                onSelectProvince(if (filter.selectedProvince == province) null else province)
                            },
                            label = { Text(province) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    availableCommodities.forEach { commodity ->
                        FilterChip(
                            selected = filter.selectedCommodity == commodity,
                            onClick = {
                                onSelectCommodity(if (filter.selectedCommodity == commodity) null else commodity)
                            },
                            label = { Text(commodity) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldSoft,
                                selectedLabelColor = EmeraldDeep
                            )
                        )
                    }
                }
            }
        }

        when (farmersState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = farmersState.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
            is UiState.Success -> {
                val total = farmersState.data.size
                if (filteredFarmers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.Groups,
                                contentDescription = null,
                                tint = EmeraldPrimary.copy(alpha = 0.4f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (total == 0) {
                                    "Belum ada petani yang mendaftar.\nBagikan Kode QR dari tab Kode QR!"
                                } else {
                                    "Tidak ada data yang cocok dengan pencarian/filter."
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Text(
                                text = "Menampilkan ${filteredFarmers.size} dari $total petani terdaftar",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 760.dp)
                            )
                        }
                        items(
                            items = filteredFarmers,
                            key = { it.id.ifBlank { it.whatsapp } }
                        ) { farmer ->
                            FarmerAdminCard(
                                farmer = farmer,
                                onEdit = { onEdit(farmer) },
                                onDelete = { onDelete(farmer) },
                                onWhatsApp = { onWhatsApp(farmer) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 760.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FarmerAdminCard(
    farmer: FarmerRegistration,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(EmeraldSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = farmer.fullName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = EmeraldPrimary
                        )
                    }
                    Column {
                        Text(
                            text = farmer.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldDeep
                        )
                        Text(
                            text = formatPhoneDisplay(farmer.whatsapp),
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = GoldSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = EmeraldDeep,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = farmer.formattedDateTime().removeSuffix(" WIB"),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldDeep
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            InfoLine(icon = Icons.Filled.LocationOn, text = farmer.displayAddress())
            InfoLine(icon = Icons.Filled.Grass, text = farmer.displayCommodities())
            InfoLine(icon = Icons.Filled.SquareFoot, text = "Luas lahan: ${farmer.displayLandArea()}")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onWhatsApp,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, WhatsAppColor),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Chat,
                        contentDescription = null,
                        tint = WhatsAppColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", color = WhatsAppColor, style = MaterialTheme.typography.labelMedium)
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit ${farmer.fullName}",
                        tint = EmeraldPrimary
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Hapus ${farmer.fullName}",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoLine(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = EmeraldPrimary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun openWhatsAppChat(context: Context, normalizedPhone: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$normalizedPhone"))
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "WhatsApp tidak tersedia di perangkat ini.", Toast.LENGTH_SHORT).show()
    }
}
