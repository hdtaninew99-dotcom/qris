package com.example.ui.admin

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import java.util.Locale

@Composable
fun AdminSummaryTab(summary: AdminSummaryData) {
    var showByRegency by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // KPI Grid (2x2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KpiCard(
                    title = "Total Petani",
                    value = summary.totalFarmers.toString(),
                    subtitle = "Terdaftar resmi",
                    icon = Icons.Filled.Groups,
                    containerColor = EmeraldPrimary,
                    contentColor = Color.White,
                    accentColor = GoldBright,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Perkiraan Luas",
                    value = String.format(Locale.US, "%.1f ha", summary.totalLandHectaresApprox),
                    subtitle = "Konversi setara ha",
                    icon = Icons.Filled.Landscape,
                    containerColor = GoldSoft,
                    contentColor = EmeraldDeep,
                    accentColor = GoldDeep,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KpiCard(
                    title = "Provinsi",
                    value = summary.totalProvinces.toString(),
                    subtitle = "${summary.totalRegencies} kabupaten/kota",
                    icon = Icons.Filled.LocationCity,
                    containerColor = EmeraldSoft,
                    contentColor = EmeraldDeep,
                    accentColor = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Komoditas",
                    value = summary.totalCommodities.toString(),
                    subtitle = "Jenis tanaman aktif",
                    icon = Icons.Filled.Grass,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = EmeraldDeep,
                    accentColor = GoldPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Region Breakdown Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.BarChart, contentDescription = null, tint = EmeraldPrimary)
                        Text(
                            text = "Jumlah Petani per Wilayah",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldDeep
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !showByRegency,
                            onClick = { showByRegency = false },
                            label = { Text("Provinsi") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = showByRegency,
                            onClick = { showByRegency = true },
                            label = { Text("Kabupaten / Kota") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }

                    val regionEntries = if (showByRegency) summary.byRegency else summary.byProvince
                    if (regionEntries.isEmpty()) {
                        Text(
                            text = "Belum ada data petani untuk dirangkum.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val maxCount = regionEntries.maxOf { it.count }.coerceAtLeast(1)
                        regionEntries.forEach { entry ->
                            HorizontalStatBar(
                                label = entry.label,
                                count = entry.count,
                                maxCount = maxCount,
                                total = summary.totalFarmers,
                                barBrush = Brush.horizontalGradient(listOf(EmeraldPrimary, EmeraldBright))
                            )
                        }
                    }
                }
            }

            // Commodity Breakdown Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Grass, contentDescription = null, tint = GoldPrimary)
                        Text(
                            text = "Jumlah Petani per Komoditas",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldDeep
                        )
                    }

                    if (summary.byCommodity.isEmpty()) {
                        Text(
                            text = "Belum ada data komoditas.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val maxCount = summary.byCommodity.maxOf { it.count }.coerceAtLeast(1)
                        summary.byCommodity.forEach { entry ->
                            HorizontalStatBar(
                                label = entry.label,
                                count = entry.count,
                                maxCount = maxCount,
                                total = summary.totalFarmers,
                                barBrush = Brush.horizontalGradient(listOf(GoldDeep, GoldPrimary, GoldBright))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.85f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = contentColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun HorizontalStatBar(
    label: String,
    count: Int,
    maxCount: Int,
    total: Int,
    barBrush: Brush,
) {
    val targetFraction = (count.toFloat() / maxCount.toFloat()).coerceIn(0.05f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(dampingRatio = 0.8f),
        label = "stat_bar"
    )
    val percentage = if (total > 0) (count * 100 / total) else 0

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$count petani ($percentage%)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = EmeraldPrimary
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(barBrush)
            )
        }
    }
}
