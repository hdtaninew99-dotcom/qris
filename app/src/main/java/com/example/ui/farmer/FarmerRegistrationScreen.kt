package com.example.ui.farmer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.HDTaniConstants
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FarmerRegistrationScreen(
    state: FarmerFormState,
    onFullNameChange: (String) -> Unit,
    onWhatsappChange: (String) -> Unit,
    onVillageChange: (String) -> Unit,
    onDistrictChange: (String) -> Unit,
    onRegencyChange: (String) -> Unit,
    onProvinceChange: (String) -> Unit,
    onToggleCommodity: (String) -> Unit,
    onOtherCommodityChange: (String) -> Unit,
    onLandAreaChange: (String) -> Unit,
    onLandUnitChange: (String) -> Unit,
    onConsentChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onOpenAdmin: () -> Unit,
) {
    val scrollState = rememberScrollState()
    var unitExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .imePadding()
                .windowInsetsPadding(WindowInsets.navigationBars),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Header with Indonesian Rice Terrace Photography
            HeroHeader(onOpenAdmin = onOpenAdmin)

            // Main Form Content constrained for tablets/foldables
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Friendly Intro Strip
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GoldSoft,
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = GoldDeep,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.farmer_form_subtitle),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                lineHeight = 21.sp
                            ),
                            color = EmeraldDeep
                        )
                    }
                }

                // Validation or Duplicate Alert Banner
                AnimatedVisibility(visible = state.bannerMessage != null) {
                    val isDuplicate = state.isDuplicateError
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isDuplicate) GoldContainer else MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(
                            1.5.dp,
                            if (isDuplicate) GoldDeep else MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_alert_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (isDuplicate) Icons.Filled.VerifiedUser else Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = if (isDuplicate) GoldDeep else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = state.bannerMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 22.sp
                                ),
                                color = if (isDuplicate) EmeraldDeep else MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                // Section 1: Data Diri Petani
                FormSectionCard(
                    stepNumber = "1",
                    title = "Data Diri Petani",
                    icon = Icons.Filled.Person
                ) {
                    FarmerTextField(
                        value = state.fullName,
                        onValueChange = onFullNameChange,
                        label = "Nama Lengkap *",
                        placeholder = "Contoh: Budi Santoso",
                        error = state.errors["fullName"],
                        leadingIcon = Icons.Filled.Person,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        testTag = "input_full_name"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    FarmerTextField(
                        value = state.whatsapp,
                        onValueChange = onWhatsappChange,
                        label = "Nomor WhatsApp *",
                        placeholder = "Contoh: 081234567890",
                        helperText = "Gunakan nomor HP aktif WhatsApp (awal 08 atau +628).",
                        error = state.errors["whatsapp"],
                        leadingIcon = Icons.Filled.PhoneAndroid,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        ),
                        testTag = "input_whatsapp"
                    )
                }

                // Section 2: Alamat Lahan
                FormSectionCard(
                    stepNumber = "2",
                    title = "Lokasi Lahan Pertanian",
                    icon = Icons.Filled.LocationOn
                ) {
                    FarmerTextField(
                        value = state.village,
                        onValueChange = onVillageChange,
                        label = "Desa / Kelurahan *",
                        placeholder = "Contoh: Sukamaju",
                        error = state.errors["village"],
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        testTag = "input_village"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    FarmerTextField(
                        value = state.district,
                        onValueChange = onDistrictChange,
                        label = "Kecamatan *",
                        placeholder = "Contoh: Cibinong",
                        error = state.errors["district"],
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        testTag = "input_district"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    FarmerTextField(
                        value = state.regency,
                        onValueChange = onRegencyChange,
                        label = "Kabupaten / Kota *",
                        placeholder = "Contoh: Bogor",
                        error = state.errors["regency"],
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        testTag = "input_regency"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    FarmerTextField(
                        value = state.province,
                        onValueChange = onProvinceChange,
                        label = "Provinsi *",
                        placeholder = "Contoh: Jawa Barat",
                        error = state.errors["province"],
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        testTag = "input_province"
                    )
                }

                // Section 3: Komoditas & Luas Lahan
                FormSectionCard(
                    stepNumber = "3",
                    title = "Komoditas & Luas Lahan",
                    icon = Icons.Filled.Grass
                ) {
                    Text(
                        text = "Komoditas yang Ditanam * (boleh pilih lebih dari satu)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HDTaniConstants.PRESET_COMMODITIES.forEach { commodity ->
                            val selected = commodity in state.selectedCommodities
                            CommoditySelectPill(
                                label = commodity,
                                selected = selected,
                                onClick = { onToggleCommodity(commodity) },
                                modifier = Modifier.testTag("commodity_${commodity.lowercase().replace(" ", "_")}")
                            )
                        }
                    }

                    state.errors["commodities"]?.let { errorMsg ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    AnimatedVisibility(visible = HDTaniConstants.COMMODITY_OTHER in state.selectedCommodities) {
                        Column {
                            Spacer(modifier = Modifier.height(14.dp))
                            FarmerTextField(
                                value = state.otherCommodity,
                                onValueChange = onOtherCommodityChange,
                                label = "Tuliskan Komoditas Lainnya *",
                                placeholder = "Contoh: Porang, Jahe Merah, Vanili",
                                error = state.errors["otherCommodity"],
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Next
                                ),
                                testTag = "input_other_commodity"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Luas Lahan & Satuan *",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = state.landAreaText,
                                onValueChange = onLandAreaChange,
                                placeholder = {
                                    Text(
                                        text = "Contoh: 1,5",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.SquareFoot,
                                        contentDescription = null,
                                        tint = EmeraldPrimary
                                    )
                                },
                                isError = state.errors["landArea"] != null,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Done
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = farmerTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 58.dp)
                                    .testTag("input_land_area")
                            )
                        }

                        ExposedDropdownMenuBox(
                            expanded = unitExpanded,
                            onExpandedChange = { unitExpanded = !unitExpanded },
                            modifier = Modifier.weight(1.15f)
                        ) {
                            OutlinedTextField(
                                value = state.landUnit,
                                onValueChange = {},
                                readOnly = true,
                                singleLine = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.ExpandMore,
                                        contentDescription = "Pilih satuan lahan",
                                        tint = EmeraldPrimary
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                shape = RoundedCornerShape(14.dp),
                                colors = farmerTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 58.dp)
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("dropdown_land_unit")
                            )

                            ExposedDropdownMenu(
                                expanded = unitExpanded,
                                onDismissRequest = { unitExpanded = false }
                            ) {
                                HDTaniConstants.LAND_UNITS.forEach { unit ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = unit,
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                        },
                                        onClick = {
                                            onLandUnitChange(unit)
                                            unitExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    state.errors["landArea"]?.let { errorMsg ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                // Section 4: Persetujuan Data
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (state.consentAccepted) EmeraldSoft else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (state.errors["consent"] != null) 2.dp else 1.5.dp,
                        color = when {
                            state.errors["consent"] != null -> MaterialTheme.colorScheme.error
                            state.consentAccepted -> EmeraldPrimary
                            else -> MaterialTheme.colorScheme.outline
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onConsentChange(!state.consentAccepted) }
                        .testTag("consent_checkbox_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = state.consentAccepted,
                                onCheckedChange = onConsentChange,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = EmeraldPrimary,
                                    checkmarkColor = Color.White,
                                    uncheckedColor = EmeraldPrimary
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("consent_checkbox")
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(top = 6.dp)
                            ) {
                                Text(
                                    text = "Persetujuan Penyimpanan Data *",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldDeep
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.consent_text),
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        state.errors["consent"]?.let { errorMsg ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = errorMsg,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }
                }

                // Giant Emerald-Gold Submit Button
                Button(
                    onClick = onSubmit,
                    enabled = !state.isSubmitting,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = EmeraldPrimary.copy(alpha = 0.6f),
                        disabledContentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 1.dp
                    ),
                    contentPadding = PaddingValues(vertical = 18.dp, horizontal = 24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 62.dp)
                        .border(2.dp, GoldBright, RoundedCornerShape(18.dp))
                        .testTag("submit_registration_button")
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            color = GoldBright,
                            strokeWidth = 3.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Menyimpan data...",
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.submit_registration),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                color = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Subtle Admin Portal Footer Link
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenAdmin)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("admin_footer_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Masuk Khusus Admin HD TANI",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun HeroHeader(onOpenAdmin: () -> Unit) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_farm_1798785840416)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9.2f)
            .heightIn(min = 220.dp, max = 320.dp)
    ) {
        AsyncImage(
            model = R.drawable.img_hero_farm_1798785840416,
            contentDescription = stringResource(R.string.cd_hero_banner),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Rich emerald-gold atmospheric scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            EmeraldDeep.copy(alpha = 0.45f),
                            EmeraldDeep.copy(alpha = 0.25f),
                            EmeraldDeep.copy(alpha = 0.88f),
                        )
                    )
                )
        )

        // Gold hairline bottom accent
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(4.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(GoldDeep, GoldBright, GoldPrimary, GoldDeep)
                    )
                )
        )

        // Top bar with Brand pill & Admin quick lock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = EmeraldDeep.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Agriculture,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "HD TANI",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = GoldBright,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = EmeraldDeep.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                onClick = onOpenAdmin,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("admin_header_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = stringResource(R.string.cd_admin_button),
                        tint = GoldBright,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Bottom Hero Title
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = "MITRA TANI INDONESIA",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = GoldBright,
                    letterSpacing = 1.5.sp
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.farmer_form_title),
                style = MaterialTheme.typography.displaySmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }
}

@Composable
private fun FormSectionCard(
    stepNumber: String,
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(EmeraldPrimary, EmeraldBright))
                        )
                        .border(1.5.dp, GoldBright, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stepNumber,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = EmeraldDeep,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun FarmerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    error: String? = null,
    helperText: String? = null,
    leadingIcon: ImageVector? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTag: String,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                )
            },
            leadingIcon = leadingIcon?.let { icon ->
                {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            },
            isError = error != null,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(14.dp),
            colors = farmerTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .testTag(testTag)
        )
        if (error != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.error
            )
        } else if (helperText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CommoditySelectPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) GoldBright else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                )
            )
        }
    }
}

@Composable
private fun farmerTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = EmeraldPrimary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    cursorColor = EmeraldPrimary,
    errorBorderColor = MaterialTheme.colorScheme.error,
)
