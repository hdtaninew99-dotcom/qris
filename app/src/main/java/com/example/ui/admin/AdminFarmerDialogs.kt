package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.FarmerRegistration
import com.example.data.model.HDTaniConstants
import com.example.data.model.formatPhoneDisplay
import com.example.data.model.parseLandArea
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EditFarmerDialog(
    farmer: FarmerRegistration,
    onDismiss: () -> Unit,
    onSave: (
        fullName: String,
        village: String,
        district: String,
        regency: String,
        province: String,
        commodities: List<String>,
        otherCommodity: String,
        landArea: Double,
        landUnit: String,
    ) -> Unit,
) {
    var fullName by remember(farmer) { mutableStateOf(farmer.fullName) }
    var village by remember(farmer) { mutableStateOf(farmer.village) }
    var district by remember(farmer) { mutableStateOf(farmer.district) }
    var regency by remember(farmer) { mutableStateOf(farmer.regency) }
    var province by remember(farmer) { mutableStateOf(farmer.province) }
    var commodities by remember(farmer) { mutableStateOf(farmer.commodities.toSet()) }
    var otherCommodity by remember(farmer) { mutableStateOf(farmer.otherCommodity) }
    var landAreaText by remember(farmer) {
        mutableStateOf(
            if (farmer.landArea % 1.0 == 0.0) farmer.landArea.toLong().toString()
            else farmer.landArea.toString()
        )
    }
    var landUnit by remember(farmer) { mutableStateOf(farmer.landUnit) }
    var unitExpanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(
                    text = "Edit Data Petani",
                    style = MaterialTheme.typography.titleLarge,
                    color = EmeraldDeep
                )
                Text(
                    text = "WA: ${formatPhoneDisplay(farmer.whatsapp)} (tetap)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                errorMsg?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nama Lengkap") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = { Text("Desa / Kelurahan") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = district,
                    onValueChange = { district = it },
                    label = { Text("Kecamatan") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = regency,
                    onValueChange = { regency = it },
                    label = { Text("Kabupaten / Kota") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = province,
                    onValueChange = { province = it },
                    label = { Text("Provinsi") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Komoditas",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldDeep
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HDTaniConstants.PRESET_COMMODITIES.forEach { item ->
                        val selected = item in commodities
                        Surface(
                            onClick = {
                                val next = commodities.toMutableSet()
                                if (selected) next.remove(item) else next.add(item)
                                commodities = next
                                if (HDTaniConstants.COMMODITY_OTHER !in next) otherCommodity = ""
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (selected) GoldBright else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if (HDTaniConstants.COMMODITY_OTHER in commodities) {
                    OutlinedTextField(
                        value = otherCommodity,
                        onValueChange = { otherCommodity = it },
                        label = { Text("Komoditas Lainnya") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = landAreaText,
                        onValueChange = { landAreaText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                        label = { Text("Luas") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.9f)
                    )
                    ExposedDropdownMenuBox(
                        expanded = unitExpanded,
                        onExpandedChange = { unitExpanded = !unitExpanded },
                        modifier = Modifier.weight(1.2f)
                    ) {
                        OutlinedTextField(
                            value = landUnit,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Satuan") },
                            singleLine = true,
                            trailingIcon = {
                                Icon(Icons.Filled.ExpandMore, contentDescription = null)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = unitExpanded,
                            onDismissRequest = { unitExpanded = false }
                        ) {
                            HDTaniConstants.LAND_UNITS.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text(u) },
                                    onClick = {
                                        landUnit = u
                                        unitExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val area = parseLandArea(landAreaText)
                    when {
                        fullName.trim().length < 2 -> errorMsg = "Nama lengkap minimal 2 huruf."
                        village.trim().length < 2 || district.trim().length < 2 ||
                            regency.trim().length < 2 || province.trim().length < 2 ->
                            errorMsg = "Semua kolom wilayah wajib diisi."
                        commodities.isEmpty() -> errorMsg = "Pilih minimal satu komoditas."
                        area == null -> errorMsg = "Luas lahan harus angka lebih dari 0."
                        else -> onSave(
                            fullName,
                            village,
                            district,
                            regency,
                            province,
                            commodities.toList(),
                            otherCommodity,
                            area,
                            landUnit
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.testTag("save_edit_farmer_button")
            ) {
                Text("Simpan Perubahan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun DeleteFarmerDialog(
    farmer: FarmerRegistration,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Hapus Data Petani?",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.error
            )
        },
        text = {
            Text(
                text = "Data atas nama ${farmer.fullName} (${formatPhoneDisplay(farmer.whatsapp)}) akan dihapus permanen dari Firebase Firestore.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("confirm_delete_farmer_button")
            ) {
                Text("Hapus Permanen", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
