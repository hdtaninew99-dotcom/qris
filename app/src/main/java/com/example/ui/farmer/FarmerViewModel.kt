package com.example.ui.farmer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FarmerRepository
import com.example.data.model.FarmerFormInput
import com.example.data.model.HDTaniConstants
import com.example.data.model.RegistrationOutcome
import com.example.data.model.normalizeIndonesianPhone
import com.example.data.model.parseLandArea
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FarmerFormState(
    val fullName: String = "",
    val whatsapp: String = "",
    val village: String = "",
    val district: String = "",
    val regency: String = "",
    val province: String = "",
    val selectedCommodities: Set<String> = emptySet(),
    val otherCommodity: String = "",
    val landAreaText: String = "",
    val landUnit: String = HDTaniConstants.LAND_UNITS.first(),
    val consentAccepted: Boolean = false,
    val isSubmitting: Boolean = false,
    val errors: Map<String, String> = emptyMap(),
    val bannerMessage: String? = null,
    val isDuplicateError: Boolean = false,
    val successOutcome: RegistrationOutcome.Success? = null,
)

class FarmerViewModel(
    private val repository: FarmerRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(FarmerFormState())
    val state: StateFlow<FarmerFormState> = _state.asStateFlow()

    fun onFullNameChange(value: String) {
        if (value.length <= 100) {
            _state.update { it.copy(fullName = value, errors = it.errors - "fullName", bannerMessage = null) }
        }
    }

    fun onWhatsappChange(value: String) {
        if (value.length <= 20) {
            _state.update {
                it.copy(
                    whatsapp = value,
                    errors = it.errors - "whatsapp",
                    bannerMessage = null,
                    isDuplicateError = false
                )
            }
        }
    }

    fun onVillageChange(value: String) {
        if (value.length <= 80) {
            _state.update { it.copy(village = value, errors = it.errors - "village") }
        }
    }

    fun onDistrictChange(value: String) {
        if (value.length <= 80) {
            _state.update { it.copy(district = value, errors = it.errors - "district") }
        }
    }

    fun onRegencyChange(value: String) {
        if (value.length <= 80) {
            _state.update { it.copy(regency = value, errors = it.errors - "regency") }
        }
    }

    fun onProvinceChange(value: String) {
        if (value.length <= 80) {
            _state.update { it.copy(province = value, errors = it.errors - "province") }
        }
    }

    fun onToggleCommodity(commodity: String) {
        _state.update { current ->
            val updated = current.selectedCommodities.toMutableSet()
            if (commodity in updated) updated.remove(commodity) else updated.add(commodity)
            val updatedOther = if (HDTaniConstants.COMMODITY_OTHER !in updated) "" else current.otherCommodity
            current.copy(
                selectedCommodities = updated,
                otherCommodity = updatedOther,
                errors = current.errors - "commodities" - "otherCommodity"
            )
        }
    }

    fun onOtherCommodityChange(value: String) {
        if (value.length <= 120) {
            _state.update { it.copy(otherCommodity = value, errors = it.errors - "otherCommodity") }
        }
    }

    fun onLandAreaChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' || it == ',' }
        if (filtered.length <= 12) {
            _state.update { it.copy(landAreaText = filtered, errors = it.errors - "landArea") }
        }
    }

    fun onLandUnitChange(unit: String) {
        _state.update { it.copy(landUnit = unit) }
    }

    fun onConsentChange(checked: Boolean) {
        _state.update { it.copy(consentAccepted = checked, errors = it.errors - "consent") }
    }

    fun clearBanner() {
        _state.update { it.copy(bannerMessage = null, isDuplicateError = false) }
    }

    fun submit() {
        val current = _state.value
        if (current.isSubmitting) return

        val validationErrors = mutableMapOf<String, String>()
        val nameTrimmed = current.fullName.trim()
        if (nameTrimmed.length < 2) {
            validationErrors["fullName"] = "Nama lengkap wajib diisi (minimal 2 huruf)."
        }

        val normalizedPhone = normalizeIndonesianPhone(current.whatsapp)
        if (normalizedPhone == null) {
            validationErrors["whatsapp"] = "Masukkan nomor WhatsApp Indonesia yang benar (contoh: 081234567890)."
        }

        if (current.village.trim().length < 2) {
            validationErrors["village"] = "Desa/kelurahan wajib diisi."
        }
        if (current.district.trim().length < 2) {
            validationErrors["district"] = "Kecamatan wajib diisi."
        }
        if (current.regency.trim().length < 2) {
            validationErrors["regency"] = "Kabupaten/kota wajib diisi."
        }
        if (current.province.trim().length < 2) {
            validationErrors["province"] = "Provinsi wajib diisi."
        }

        if (current.selectedCommodities.isEmpty()) {
            validationErrors["commodities"] = "Pilih minimal satu komoditas yang ditanam."
        }
        if (HDTaniConstants.COMMODITY_OTHER in current.selectedCommodities && current.otherCommodity.trim().isEmpty()) {
            validationErrors["otherCommodity"] = "Tuliskan nama komoditas lainnya."
        }

        val landAreaValue = parseLandArea(current.landAreaText)
        if (landAreaValue == null) {
            validationErrors["landArea"] = "Masukkan luas lahan dengan angka lebih dari 0 (contoh: 1,5)."
        }

        if (!current.consentAccepted) {
            validationErrors["consent"] = "Centang kotak persetujuan terlebih dahulu untuk melanjutkan."
        }

        if (validationErrors.isNotEmpty() || normalizedPhone == null || landAreaValue == null) {
            _state.update {
                it.copy(
                    errors = validationErrors,
                    bannerMessage = "Mohon lengkapi kolom yang ditandai merah.",
                    isDuplicateError = false,
                )
            }
            return
        }

        val input = FarmerFormInput(
            fullName = nameTrimmed,
            whatsappRaw = current.whatsapp.trim(),
            normalizedWhatsapp = normalizedPhone,
            village = current.village.trim(),
            district = current.district.trim(),
            regency = current.regency.trim(),
            province = current.province.trim(),
            commodities = current.selectedCommodities.toList(),
            otherCommodity = current.otherCommodity.trim(),
            landArea = landAreaValue,
            landUnit = current.landUnit,
            consentAccepted = true,
        )

        _state.update { it.copy(isSubmitting = true, bannerMessage = null, isDuplicateError = false) }
        viewModelScope.launch {
            when (val outcome = repository.submitRegistration(input)) {
                is RegistrationOutcome.Success -> {
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            successOutcome = outcome,
                            errors = emptyMap(),
                            bannerMessage = null,
                        )
                    }
                }
                is RegistrationOutcome.DuplicatePhone -> {
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            isDuplicateError = true,
                            errors = mapOf("whatsapp" to "Nomor WhatsApp ini sudah terdaftar di HD TANI."),
                            bannerMessage = "Nomor WhatsApp ini sudah pernah didaftarkan sebelumnya. Terima kasih sudah bergabung dengan HD TANI!",
                        )
                    }
                }
                is RegistrationOutcome.Failure -> {
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            isDuplicateError = false,
                            bannerMessage = outcome.message,
                        )
                    }
                }
            }
        }
    }

    fun resetForm() {
        _state.value = FarmerFormState()
    }
}
