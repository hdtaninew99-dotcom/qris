package com.example.ui.admin

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FarmerRepository
import com.example.data.model.FarmerRegistration
import com.example.data.model.HDTaniConstants
import com.example.data.model.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CountEntry(
    val label: String,
    val count: Int,
)

data class AdminDashboardFilter(
    val query: String = "",
    val selectedProvince: String? = null,
    val selectedCommodity: String? = null,
)

data class AdminSummaryData(
    val totalFarmers: Int = 0,
    val totalProvinces: Int = 0,
    val totalRegencies: Int = 0,
    val totalCommodities: Int = 0,
    val totalLandHectaresApprox: Double = 0.0,
    val byProvince: List<CountEntry> = emptyList(),
    val byRegency: List<CountEntry> = emptyList(),
    val byCommodity: List<CountEntry> = emptyList(),
)

class AdminViewModel(
    private val repository: FarmerRepository,
    @Suppress("unused") private val adminUid: String,
) : ViewModel() {

    private val _filter = MutableStateFlow(AdminDashboardFilter())
    val filter: StateFlow<AdminDashboardFilter> = _filter.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _qrUrlInput = MutableStateFlow(HDTaniConstants.DEFAULT_REGISTRATION_URL)
    val qrUrlInput: StateFlow<String> = _qrUrlInput.asStateFlow()

    private val _activeQrUrl = MutableStateFlow(HDTaniConstants.DEFAULT_REGISTRATION_URL)
    val activeQrUrl: StateFlow<String> = _activeQrUrl.asStateFlow()

    private val _isSavingQr = MutableStateFlow(false)
    val isSavingQr: StateFlow<Boolean> = _isSavingQr.asStateFlow()

    // Two-tier Flow error handling for Query.snapshots()
    val farmersState: StateFlow<UiState<List<FarmerRegistration>>> = repository.observeFarmers()
        .map<List<FarmerRegistration>, UiState<List<FarmerRegistration>>> { list ->
            UiState.Success(list)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Gagal memuat daftar petani", rootError)
            emit(
                UiState.Error(
                    when (firestoreError?.code) {
                        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                            "Akses ditolak. Pastikan Anda masuk menggunakan ${HDTaniConstants.ADMIN_EMAIL}."
                        else ->
                            rootError.localizedMessage ?: "Gagal memuat data petani dari Firestore."
                    }
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val filteredFarmers: StateFlow<List<FarmerRegistration>> = combine(
        farmersState,
        _filter
    ) { state, activeFilter ->
        val list = (state as? UiState.Success)?.data ?: return@combine emptyList()
        val q = activeFilter.query.trim().lowercase()
        list.filter { farmer ->
            val matchesQuery = q.isEmpty() ||
                farmer.fullName.lowercase().contains(q) ||
                farmer.whatsapp.contains(q) ||
                farmer.village.lowercase().contains(q) ||
                farmer.district.lowercase().contains(q) ||
                farmer.regency.lowercase().contains(q) ||
                farmer.province.lowercase().contains(q) ||
                farmer.displayCommodities().lowercase().contains(q)

            val matchesProvince = activeFilter.selectedProvince == null ||
                farmer.province.equals(activeFilter.selectedProvince, ignoreCase = true)

            val matchesCommodity = activeFilter.selectedCommodity == null ||
                farmer.effectiveCommodityList().any {
                    it.equals(activeFilter.selectedCommodity, ignoreCase = true)
                } ||
                farmer.commodities.any {
                    it.equals(activeFilter.selectedCommodity, ignoreCase = true)
                }

            matchesQuery && matchesProvince && matchesCommodity
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val availableProvinces: StateFlow<List<String>> = farmersState
        .map { state ->
            val list = (state as? UiState.Success)?.data ?: return@map emptyList()
            list.map { it.province.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .sorted()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val availableCommodities: StateFlow<List<String>> = farmersState
        .map { state ->
            val list = (state as? UiState.Success)?.data ?: return@map emptyList()
            list.flatMap { it.effectiveCommodityList() }
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .sorted()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val summaryData: StateFlow<AdminSummaryData> = farmersState
        .map { state ->
            val list = (state as? UiState.Success)?.data ?: return@map AdminSummaryData()
            val provinceCounts = list.groupingBy { it.province.trim().ifEmpty { "Tidak diisi" } }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .map { CountEntry(it.key, it.value) }

            val regencyCounts = list.groupingBy { it.regency.trim().ifEmpty { "Tidak diisi" } }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .map { CountEntry(it.key, it.value) }

            val commodityMap = mutableMapOf<String, Int>()
            list.forEach { farmer ->
                farmer.effectiveCommodityList()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .forEach { commodity ->
                        commodityMap[commodity] = (commodityMap[commodity] ?: 0) + 1
                    }
            }
            val commodityCounts = commodityMap.entries
                .sortedByDescending { it.value }
                .map { CountEntry(it.key, it.value) }

            val approxHa = list.sumOf { farmer ->
                when (farmer.landUnit) {
                    "Hektar (ha)" -> farmer.landArea
                    "Meter Persegi (m²)" -> farmer.landArea / 10_000.0
                    "Are" -> farmer.landArea / 100.0
                    "Tumbak", "Bata" -> farmer.landArea * 14.0 / 10_000.0
                    "Rante" -> farmer.landArea * 400.0 / 10_000.0
                    else -> 0.0
                }
            }

            AdminSummaryData(
                totalFarmers = list.size,
                totalProvinces = provinceCounts.size,
                totalRegencies = regencyCounts.size,
                totalCommodities = commodityCounts.size,
                totalLandHectaresApprox = approxHa,
                byProvince = provinceCounts,
                byRegency = regencyCounts,
                byCommodity = commodityCounts,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AdminSummaryData())

    init {
        viewModelScope.launch {
            repository.observeQrUrl().collect { savedUrl ->
                _activeQrUrl.value = savedUrl
                _qrUrlInput.value = savedUrl
            }
        }
    }

    fun onQueryChange(query: String) {
        _filter.value = _filter.value.copy(query = query)
    }

    fun onSelectProvince(province: String?) {
        _filter.value = _filter.value.copy(selectedProvince = province)
    }

    fun onSelectCommodity(commodity: String?) {
        _filter.value = _filter.value.copy(selectedCommodity = commodity)
    }

    fun resetFilters() {
        _filter.value = AdminDashboardFilter()
    }

    fun onQrUrlInputChange(url: String) {
        _qrUrlInput.value = url
    }

    fun saveAndUpdateQrUrl() {
        val candidate = _qrUrlInput.value.trim()
        if (!candidate.startsWith("http://") && !candidate.startsWith("https://")) {
            _message.value = "URL harus diawali https:// atau http://"
            return
        }
        _isSavingQr.value = true
        viewModelScope.launch {
            val result = repository.saveQrUrl(candidate)
            _isSavingQr.value = false
            result.onSuccess {
                _activeQrUrl.value = candidate
                _message.value = "URL Kode QR berhasil diperbarui."
            }.onFailure { err ->
                _message.value = err.localizedMessage ?: "Gagal menyimpan URL Kode QR."
            }
        }
    }

    fun updateFarmer(
        farmerId: String,
        fullName: String,
        village: String,
        district: String,
        regency: String,
        province: String,
        commodities: List<String>,
        otherCommodity: String,
        landArea: Double,
        landUnit: String,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            val result = repository.updateFarmer(
                farmerId = farmerId,
                fullName = fullName,
                village = village,
                district = district,
                regency = regency,
                province = province,
                commodities = commodities,
                otherCommodity = otherCommodity,
                landArea = landArea,
                landUnit = landUnit,
            )
            result.onSuccess {
                _message.value = "Data petani berhasil diperbarui."
                onComplete()
            }.onFailure { err ->
                _message.value = err.localizedMessage ?: "Gagal memperbarui data petani."
            }
        }
    }

    fun deleteFarmer(farmer: FarmerRegistration, onComplete: () -> Unit) {
        val id = farmer.id.ifBlank { farmer.whatsapp }
        viewModelScope.launch {
            val result = repository.deleteFarmer(id)
            result.onSuccess {
                _message.value = "Data ${farmer.fullName} berhasil dihapus."
                onComplete()
            }.onFailure { err ->
                _message.value = err.localizedMessage ?: "Gagal menghapus data petani."
            }
        }
    }

    fun postMessage(msg: String) {
        _message.value = msg
    }

    fun clearMessage() {
        _message.value = null
    }

    private companion object {
        const val TAG = "AdminViewModel"
    }
}
