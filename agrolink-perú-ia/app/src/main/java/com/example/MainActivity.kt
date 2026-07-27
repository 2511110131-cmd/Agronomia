package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.data.local.entity.CropListingEntity
import com.example.ui.components.AgroBottomBar
import com.example.ui.components.AgroTab
import com.example.ui.components.AgroTopBar
import com.example.ui.components.NegotiateDialog
import com.example.ui.components.NewListingDialog
import com.example.ui.components.NewTransportDialog
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TransportScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AgroViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: AgroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AgroLinkApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun AgroLinkApp(viewModel: AgroViewModel) {
    var currentTab by remember { mutableStateOf(AgroTab.HOME) }
    var showNewListingDialog by remember { mutableStateOf(false) }
    var showNewTransportDialog by remember { mutableStateOf(false) }
    var selectedCropForNegotiation by remember { mutableStateOf<CropListingEntity?>(null) }

    val userProfile by viewModel.userProfile.collectAsState()
    val insights by viewModel.activeRoleInsights.collectAsState()
    val listings by viewModel.filteredListings.collectAsState()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            AgroTopBar(
                userProfile = userProfile,
                onSwitchRole = { newRole ->
                    viewModel.switchActiveRole(newRole)
                    scope.launch {
                        snackbarHostState.showSnackbar("Rol cambiado a: $newRole")
                    }
                }
            )
        },
        bottomBar = {
            AgroBottomBar(
                currentTab = currentTab,
                onTabSelected = { currentTab = it }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        val screenModifier = Modifier.padding(innerPadding)

        when (currentTab) {
            AgroTab.HOME -> {
                HomeScreen(
                    userProfile = userProfile,
                    insights = insights,
                    cropListings = listings,
                    onNavigateToMarketplace = { currentTab = AgroTab.MARKETPLACE },
                    onNavigateToTransport = { currentTab = AgroTab.TRANSPORT },
                    onNavigateToAiAssistant = { currentTab = AgroTab.AI_ASSISTANT },
                    onOpenNewListing = { showNewListingDialog = true },
                    onOpenNewTransport = { showNewTransportDialog = true },
                    onToggleFavorite = { id, fav -> viewModel.toggleFavorite(id, fav) },
                    onNegotiate = { crop -> selectedCropForNegotiation = crop },
                    modifier = screenModifier
                )
            }

            AgroTab.MARKETPLACE -> {
                MarketplaceScreen(
                    viewModel = viewModel,
                    onOpenNewListing = { showNewListingDialog = true },
                    onOpenNewTransport = { showNewTransportDialog = true },
                    onNegotiate = { crop -> selectedCropForNegotiation = crop },
                    modifier = screenModifier
                )
            }

            AgroTab.TRANSPORT -> {
                TransportScreen(
                    viewModel = viewModel,
                    onOpenNewTransport = { showNewTransportDialog = true },
                    modifier = screenModifier
                )
            }

            AgroTab.AI_ASSISTANT -> {
                AiAssistantScreen(
                    viewModel = viewModel,
                    modifier = screenModifier
                )
            }

            AgroTab.PROFILE -> {
                ProfileScreen(
                    viewModel = viewModel,
                    modifier = screenModifier
                )
            }
        }

        // Dialogs
        if (showNewListingDialog) {
            NewListingDialog(
                onDismiss = { showNewListingDialog = false },
                onSubmit = { cropName, variety, category, department, province, quantityTons, pricePerKg, harvestDate, isOrganic, certifications ->
                    viewModel.createNewListing(
                        cropName = cropName,
                        variety = variety,
                        category = category,
                        department = department,
                        province = province,
                        quantityTons = quantityTons,
                        pricePerKg = pricePerKg,
                        harvestDate = harvestDate,
                        isOrganic = isOrganic,
                        certifications = certifications
                    )
                    showNewListingDialog = false
                    scope.launch {
                        snackbarHostState.showSnackbar("¡Oferta de $cropName publicada con éxito!")
                    }
                }
            )
        }

        if (showNewTransportDialog) {
            NewTransportDialog(
                onDismiss = { showNewTransportDialog = false },
                onSubmit = { cropName, origin, destination, tonnage, cargoType ->
                    viewModel.createTransportRequest(cropName, origin, destination, tonnage, cargoType)
                    showNewTransportDialog = false
                    scope.launch {
                        snackbarHostState.showSnackbar("Solicitud de flete publicada para $cropName")
                    }
                }
            )
        }

        selectedCropForNegotiation?.let { crop ->
            NegotiateDialog(
                crop = crop,
                onDismiss = { selectedCropForNegotiation = null },
                onSendOffer = { targetPriceKg, quantityTons, message ->
                    selectedCropForNegotiation = null
                    scope.launch {
                        snackbarHostState.showSnackbar("Contraoferta de S/ $targetPriceKg enviada a ${crop.sellerName}")
                    }
                }
            )
        }
    }
}
