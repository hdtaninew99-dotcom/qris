package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.FarmerFormInput
import com.example.data.model.FarmerRegistration
import com.example.data.model.HDTaniConstants
import com.example.data.model.RegistrationOutcome
import com.example.data.model.formatPhoneDisplay
import com.example.data.model.nowJakartaFormatted
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FarmerRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireAdminUser(): String {
        val user = auth.currentUser
            ?: throw IllegalStateException("Silakan masuk dengan Google sebagai admin terlebih dahulu.")
        if (user.email?.lowercase() != HDTaniConstants.ADMIN_EMAIL.lowercase()) {
            throw SecurityException("Akun ini tidak memiliki izin admin HD TANI.")
        }
        return user.uid
    }

    /**
     * Public farmer registration (no login required).
     * Uses normalized WhatsApp ID (`628...`) as document ID so Firestore enforces
     * uniqueness atomically via `allow create` without granting public read access.
     */
    suspend fun submitRegistration(input: FarmerFormInput): RegistrationOutcome {
        val docPath = "${HDTaniConstants.COLLECTION_FARMERS}/${input.normalizedWhatsapp}"
        return try {
            val payload = mutableMapOf<String, Any>(
                "fullName" to input.fullName.trim(),
                "whatsapp" to input.normalizedWhatsapp,
                "village" to input.village.trim(),
                "district" to input.district.trim(),
                "regency" to input.regency.trim(),
                "province" to input.province.trim(),
                "commodities" to input.commodities,
                "landArea" to input.landArea,
                "landUnit" to input.landUnit,
                "consentAccepted" to input.consentAccepted,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val trimmedOther = input.otherCommodity.trim()
            if (trimmedOther.isNotEmpty()) {
                payload["otherCommodity"] = trimmedOther
            }

            db.collection(HDTaniConstants.COLLECTION_FARMERS)
                .document(input.normalizedWhatsapp)
                .set(payload)
                .await()

            val commodityText = input.commodities.joinToString(", ") { item ->
                if (item == HDTaniConstants.COMMODITY_OTHER && trimmedOther.isNotEmpty()) {
                    "Lainnya ($trimmedOther)"
                } else {
                    item
                }
            }
            val landText = if (input.landArea % 1.0 == 0.0) {
                "${input.landArea.toLong()} ${input.landUnit}"
            } else {
                "${input.landArea} ${input.landUnit}"
            }

            RegistrationOutcome.Success(
                fullName = input.fullName.trim(),
                displayWhatsapp = formatPhoneDisplay(input.normalizedWhatsapp),
                normalizedWhatsapp = input.normalizedWhatsapp,
                regionSummary = "${input.village.trim()}, ${input.district.trim()}, ${input.regency.trim()}, ${input.province.trim()}",
                commoditySummary = commodityText,
                landSummary = landText,
                timestampText = nowJakartaFormatted(),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            when (e.code) {
                FirebaseFirestoreException.Code.ALREADY_EXISTS,
                FirebaseFirestoreException.Code.PERMISSION_DENIED -> {
                    RegistrationOutcome.DuplicatePhone
                }
                FirebaseFirestoreException.Code.UNAVAILABLE -> {
                    RegistrationOutcome.Failure("Koneksi internet terputus. Pastikan sinyal tersedia lalu coba kirim lagi.")
                }
                else -> {
                    RegistrationOutcome.Failure("Gagal menyimpan data. Silakan coba lagi beberapa saat.")
                }
            }
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            RegistrationOutcome.Failure(
                e.localizedMessage ?: "Terjadi kesalahan saat menyimpan pendaftaran."
            )
        }
    }

    /**
     * Real-time admin listener for all registered farmers.
     */
    fun observeFarmers(): Flow<List<FarmerRegistration>> = flow {
        val uid = requireAdminUser()
        val path = HDTaniConstants.COLLECTION_FARMERS
        emitAll(
            db.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FarmerRegistration::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Admin partial update (preserves whatsapp ID and createdAt immutably).
     */
    suspend fun updateFarmer(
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
    ): Result<Unit> {
        val docPath = "${HDTaniConstants.COLLECTION_FARMERS}/$farmerId"
        return try {
            requireAdminUser()
            require(farmerId.isNotBlank()) { "ID petani tidak valid." }
            val payload = mapOf<String, Any>(
                "fullName" to fullName.trim(),
                "village" to village.trim(),
                "district" to district.trim(),
                "regency" to regency.trim(),
                "province" to province.trim(),
                "commodities" to commodities,
                "otherCommodity" to otherCommodity.trim(),
                "landArea" to landArea,
                "landUnit" to landUnit,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection(HDTaniConstants.COLLECTION_FARMERS)
                .document(farmerId)
                .update(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFarmer(farmerId: String): Result<Unit> {
        val docPath = "${HDTaniConstants.COLLECTION_FARMERS}/$farmerId"
        return try {
            requireAdminUser()
            require(farmerId.isNotBlank()) { "ID petani tidak valid." }
            db.collection(HDTaniConstants.COLLECTION_FARMERS)
                .document(farmerId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeQrUrl(): Flow<String> = flow {
        val uid = requireAdminUser()
        val path = "${HDTaniConstants.COLLECTION_SETTINGS}/${HDTaniConstants.DOC_QR_CONFIG}"
        emitAll(
            db.collection(HDTaniConstants.COLLECTION_SETTINGS)
                .document(HDTaniConstants.DOC_QR_CONFIG)
                .snapshots()
                .map { snapshot ->
                    val saved = snapshot.getString("registrationUrl")
                    if (!saved.isNullOrBlank()) saved else HDTaniConstants.DEFAULT_REGISTRATION_URL
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exToLog, OperationType.GET, path)
                    }
                    emit(HDTaniConstants.DEFAULT_REGISTRATION_URL)
                }
        )
    }

    suspend fun saveQrUrl(url: String): Result<Unit> {
        val docPath = "${HDTaniConstants.COLLECTION_SETTINGS}/${HDTaniConstants.DOC_QR_CONFIG}"
        return try {
            requireAdminUser()
            val clean = url.trim()
            require(clean.startsWith("http://") || clean.startsWith("https://")) {
                "URL harus diawali http:// atau https://"
            }
            val payload = mapOf(
                "registrationUrl" to clean,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection(HDTaniConstants.COLLECTION_SETTINGS)
                .document(HDTaniConstants.DOC_QR_CONFIG)
                .set(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
