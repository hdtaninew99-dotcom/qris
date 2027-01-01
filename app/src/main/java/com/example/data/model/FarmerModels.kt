package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object HDTaniConstants {
    const val ADMIN_EMAIL = "hdtaninew99@gmail.com"
    const val DEFAULT_REGISTRATION_URL =
        "https://ais-pre-czhhr3hp2cnfg5h47w6k6n-1049475207652.asia-northeast1.run.app"

    // Matched to each platform's real URL (Instagram & TikTok labels were swapped in the brief)
    const val INSTAGRAM_URL = "https://www.instagram.com/hd.tani99?jplx=dWViZ3VzbnZzaG9j"
    const val TIKTOK_URL = "https://www.tiktok.com/@hd.tanii?_r=1&_t=ZS-9Chs4Snv1DF"
    const val FACEBOOK_URL = "https://www.facebook.com/share/1J72uG9jpx/"
    const val YOUTUBE_URL = "https://youtube.com/@hdtani?si=xaFgW58FiQvbRKG2"

    const val COLLECTION_FARMERS = "farmers"
    const val COLLECTION_SETTINGS = "settings"
    const val DOC_QR_CONFIG = "qr_config"

    const val COMMODITY_OTHER = "Lainnya"

    val PRESET_COMMODITIES = listOf(
        "Padi",
        "Jagung",
        "Cabai",
        "Bawang Merah",
        "Sayuran",
        "Kopi",
        "Kakao",
        "Sawit",
        "Buah-buahan",
        "Singkong",
        "Kedelai",
        "Lainnya",
    )

    val LAND_UNITS = listOf(
        "Hektar (ha)",
        "Meter Persegi (m²)",
        "Are",
        "Tumbak",
        "Bata",
        "Rante",
    )
}

@Keep
@IgnoreExtraProperties
data class FarmerRegistration(
    @DocumentId val id: String = "",
    val fullName: String = "",
    val whatsapp: String = "",
    val village: String = "",
    val district: String = "",
    val regency: String = "",
    val province: String = "",
    val commodities: List<String> = emptyList(),
    val otherCommodity: String = "",
    val landArea: Double = 0.0,
    val landUnit: String = "Hektar (ha)",
    val consentAccepted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun displayCommodities(): String {
        val cleaned = commodities.map { item ->
            if (item == HDTaniConstants.COMMODITY_OTHER && otherCommodity.isNotBlank()) {
                "Lainnya ($otherCommodity)"
            } else {
                item
            }
        }
        return cleaned.joinToString(", ")
    }

    fun effectiveCommodityList(): List<String> {
        val result = mutableListOf<String>()
        commodities.forEach { item ->
            if (item == HDTaniConstants.COMMODITY_OTHER && otherCommodity.isNotBlank()) {
                result.add(otherCommodity.trim())
            } else {
                result.add(item)
            }
        }
        return result
    }

    fun displayAddress(): String =
        listOf(village, district, regency, province)
            .filter { it.isNotBlank() }
            .joinToString(", ")

    fun displayLandArea(): String {
        val formattedNumber = if (landArea % 1.0 == 0.0) {
            landArea.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", landArea).trimEnd('0').trimEnd('.')
        }
        return "$formattedNumber $landUnit"
    }

    fun formattedDateTime(): String {
        val ts = createdAt ?: updatedAt ?: return "-"
        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("id-ID"))
        formatter.timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        return "${formatter.format(ts.toDate())} WIB"
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class FarmerFormInput(
    val fullName: String,
    val whatsappRaw: String,
    val normalizedWhatsapp: String,
    val village: String,
    val district: String,
    val regency: String,
    val province: String,
    val commodities: List<String>,
    val otherCommodity: String,
    val landArea: Double,
    val landUnit: String,
    val consentAccepted: Boolean,
)

sealed interface RegistrationOutcome {
    data class Success(
        val fullName: String,
        val displayWhatsapp: String,
        val normalizedWhatsapp: String,
        val regionSummary: String,
        val commoditySummary: String,
        val landSummary: String,
        val timestampText: String,
    ) : RegistrationOutcome

    data object DuplicatePhone : RegistrationOutcome
    data class Failure(val message: String) : RegistrationOutcome
}

/**
 * Normalizes an Indonesian WhatsApp number into standard Firestore ID format `628XXXXXXXXX`.
 * Accepts `08...`, `+628...`, `628...`, `8...`, and strips spaces/hyphens/dots/parentheses.
 * Returns null if the number does not match valid Indonesian mobile phone rules.
 */
fun normalizeIndonesianPhone(raw: String): String? {
    val digitsOnly = raw.replace(Regex("[^0-9+]"), "")
    val stripped = when {
        digitsOnly.startsWith("+62") -> "62" + digitsOnly.removePrefix("+62")
        digitsOnly.startsWith("62") -> digitsOnly
        digitsOnly.startsWith("0") -> "62" + digitsOnly.removePrefix("0")
        digitsOnly.startsWith("8") -> "62$digitsOnly"
        else -> return null
    }
    return if (Regex("^628[0-9]{8,13}$").matches(stripped)) stripped else null
}

fun formatPhoneDisplay(normalized: String): String {
    return if (normalized.startsWith("628")) {
        "0" + normalized.removePrefix("62")
    } else {
        normalized
    }
}

fun parseLandArea(raw: String): Double? {
    val cleaned = raw.trim().replace(",", ".")
    val value = cleaned.toDoubleOrNull() ?: return null
    return if (value > 0.0 && value <= 1_000_000.0) value else null
}

fun nowJakartaFormatted(): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("id-ID"))
    formatter.timeZone = TimeZone.getTimeZone("Asia/Jakarta")
    return "${formatter.format(java.util.Date())} WIB"
}
