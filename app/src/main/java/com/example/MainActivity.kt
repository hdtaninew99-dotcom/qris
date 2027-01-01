package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.isAdminEmail
import com.example.data.firebase.FarmerRepository
import com.example.ui.admin.AdminAuthScreen
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.admin.AdminViewModel
import com.example.ui.farmer.FarmerRegistrationScreen
import com.example.ui.farmer.FarmerSuccessScreen
import com.example.ui.farmer.FarmerViewModel
import com.example.ui.theme.HDTaniTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HDTaniTheme {
                HDTaniApp()
            }
        }
    }
}

private enum class AppRoute {
    FARMER_FORM,
    ADMIN_PORTAL
}

@Composable
fun HDTaniApp() {
    var currentRoute by rememberSaveable { mutableStateOf(AppRoute.FARMER_FORM) }

    when (currentRoute) {
        AppRoute.FARMER_FORM -> {
            val farmerViewModel: FarmerViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = FirebaseFirestore.getInstance(
                            app.getString(R.string.firestore_database_id)
                        )
                        FarmerViewModel(FarmerRepository(db))
                    }
                }
            )
            val formState by farmerViewModel.state.collectAsStateWithLifecycle()
            val success = formState.successOutcome
            if (success != null) {
                BackHandler { farmerViewModel.resetForm() }
                FarmerSuccessScreen(
                    outcome = success,
                    onRegisterAnother = farmerViewModel::resetForm
                )
            } else {
                FarmerRegistrationScreen(
                    state = formState,
                    onFullNameChange = farmerViewModel::onFullNameChange,
                    onWhatsappChange = farmerViewModel::onWhatsappChange,
                    onVillageChange = farmerViewModel::onVillageChange,
                    onDistrictChange = farmerViewModel::onDistrictChange,
                    onRegencyChange = farmerViewModel::onRegencyChange,
                    onProvinceChange = farmerViewModel::onProvinceChange,
                    onToggleCommodity = farmerViewModel::onToggleCommodity,
                    onOtherCommodityChange = farmerViewModel::onOtherCommodityChange,
                    onLandAreaChange = farmerViewModel::onLandAreaChange,
                    onLandUnitChange = farmerViewModel::onLandUnitChange,
                    onConsentChange = farmerViewModel::onConsentChange,
                    onSubmit = farmerViewModel::submit,
                    onOpenAdmin = { currentRoute = AppRoute.ADMIN_PORTAL }
                )
            }
        }

        AppRoute.ADMIN_PORTAL -> {
            BackHandler { currentRoute = AppRoute.FARMER_FORM }
            AdminPortalHost(onBackToFarmer = { currentRoute = AppRoute.FARMER_FORM })
        }
    }
}

@Composable
private fun AdminPortalHost(
    onBackToFarmer: () -> Unit,
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    when {
        user == null -> {
            AdminAuthScreen(
                unauthorizedEmail = null,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onSignedOut = { currentUser = null },
                onBackToFarmer = onBackToFarmer
            )
        }
        !isAdminEmail(user.email) -> {
            AdminAuthScreen(
                unauthorizedEmail = user.email ?: "(tanpa email)",
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onSignedOut = { currentUser = null },
                onBackToFarmer = onBackToFarmer
            )
        }
        else -> {
            val uid = user.uid
            key(uid) {
                val adminViewModel: AdminViewModel = viewModel(
                    key = uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val db = FirebaseFirestore.getInstance(
                                app.getString(R.string.firestore_database_id)
                            )
                            AdminViewModel(FarmerRepository(db), uid)
                        }
                    }
                )
                AdminDashboardScreen(
                    viewModel = adminViewModel,
                    adminEmail = user.email.orEmpty(),
                    onBackToFarmer = onBackToFarmer,
                    onSignedOut = {
                        currentUser = null
                        onBackToFarmer()
                    }
                )
            }
        }
    }
}
