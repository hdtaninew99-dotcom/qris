package com.example.ui.farmer

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.HDTaniConstants
import com.example.data.model.RegistrationOutcome
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.FacebookColor
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InstagramColor
import com.example.ui.theme.TikTokColor
import com.example.ui.theme.YouTubeColor

@Composable
fun FarmerSuccessScreen(
    outcome: RegistrationOutcome.Success,
    onRegisterAnother: () -> Unit,
) {
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_harvest_success_1798785839832)
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Success Illustration
            AsyncImage(
                model = R.drawable.img_harvest_success_1798785839832,
                contentDescription = stringResource(R.string.cd_success_illustration),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, GoldPrimary.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Verified badge
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = EmeraldSoft,
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "PENDAFTARAN BERHASIL",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Terima Kasih, ${outcome.fullName}!",
                style = MaterialTheme.typography.headlineLarge,
                color = EmeraldDeep,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Data Anda telah tersimpan dengan aman di database HD TANI. Tim kami akan membagikan info pertanian dan penawaran terbaik melalui WhatsApp.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Receipt Summary Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Ringkasan Data Terdaftar",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldDeep
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SummaryRow(label = "WhatsApp", value = outcome.displayWhatsapp)
                    SummaryRow(label = "Wilayah", value = outcome.regionSummary)
                    SummaryRow(label = "Komoditas", value = outcome.commoditySummary)
                    SummaryRow(label = "Luas Lahan", value = outcome.landSummary)
                    SummaryRow(label = "Waktu Daftar", value = outcome.timestampText)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Social Follow Section
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = GoldSoft,
                border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.follow_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = EmeraldDeep,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.follow_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    SocialFollowButton(
                        label = "Follow Instagram HD TANI",
                        handle = "@hd.tani99",
                        icon = Icons.Filled.CameraAlt,
                        containerColor = InstagramColor,
                        onClick = { openExternalUrl(context, HDTaniConstants.INSTAGRAM_URL) },
                        testTag = "follow_instagram_button"
                    )

                    SocialFollowButton(
                        label = "Follow TikTok HD TANI",
                        handle = "@hd.tanii",
                        icon = Icons.Filled.MusicNote,
                        containerColor = TikTokColor,
                        onClick = { openExternalUrl(context, HDTaniConstants.TIKTOK_URL) },
                        testTag = "follow_tiktok_button"
                    )

                    SocialFollowButton(
                        label = "Ikuti Facebook HD TANI",
                        handle = "HD TANI Official",
                        icon = Icons.Filled.Public,
                        containerColor = FacebookColor,
                        onClick = { openExternalUrl(context, HDTaniConstants.FACEBOOK_URL) },
                        testTag = "follow_facebook_button"
                    )

                    SocialFollowButton(
                        label = "Subscribe YouTube HD TANI",
                        handle = "@hdtani",
                        icon = Icons.Filled.PlayArrow,
                        containerColor = YouTubeColor,
                        onClick = { openExternalUrl(context, HDTaniConstants.YOUTUBE_URL) },
                        testTag = "follow_youtube_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedButton(
                onClick = onRegisterAnother,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, EmeraldPrimary),
                contentPadding = PaddingValues(vertical = 15.dp, horizontal = 24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("register_another_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.AddCircleOutline,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Daftarkan Petani Lain",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(108.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SocialFollowButton(
    label: String,
    handle: String,
    icon: ImageVector,
    containerColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
            )
            Text(
                text = handle,
                style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.85f))
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            tint = GoldBright,
            modifier = Modifier.size(20.dp)
        )
    }
}

private fun openExternalUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Tidak dapat membuka tautan di perangkat ini.", Toast.LENGTH_SHORT).show()
    }
}
