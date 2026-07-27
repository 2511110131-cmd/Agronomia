package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AgroDatabase
import com.example.data.local.entity.AiInsightEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.CropListingEntity
import com.example.data.local.entity.TransportRequestEntity
import com.example.data.local.entity.UserProfileEntity
import com.example.data.repository.AgroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AiChatBubble(
    val id: String,
    val sender: String, // "USER" or "AGRO_AI"
    val text: String,
    val isAi: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class FreightEstimate(
    val distanceKm: Double,
    val tonnage: Double,
    val totalCostSoles: Double,
    val fuelEstimateSoles: Double,
    val tollsEstimateSoles: Double,
    val costPerTonKmSoles: Double
)

class AgroViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AgroDatabase.getDatabase(application, viewModelScope)
    private val repository = AgroRepository(
        userDao = db.userDao(),
        cropDao = db.cropDao(),
        transportDao = db.transportDao(),
        chatDao = db.chatDao(),
        aiInsightDao = db.aiInsightDao()
    )

    // User Profile
    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Search and Filtering State
    val searchQuery = MutableStateFlow("")
    val selectedRegion = MutableStateFlow("Todas") // "Todas", "Junín", "Cusco", "Piura", "Huánuco", "Cajamarca", "Puno", "Ica", "Lima"
    val selectedCategory = MutableStateFlow("Todas") // "Todas", "Frutas", "Tubérculos", "Cereales", "Café y Cacao"
    val organicOnly = MutableStateFlow(false)

    // Filtered Listings
    val filteredListings: StateFlow<List<CropListingEntity>> = combine(
        repository.allListings,
        searchQuery,
        selectedRegion,
        selectedCategory,
        organicOnly
    ) { listings, query, region, category, organic ->
        listings.filter { crop ->
            val matchesQuery = query.isBlank() ||
                    crop.cropName.contains(query, ignoreCase = true) ||
                    crop.variety.contains(query, ignoreCase = true) ||
                    crop.department.contains(query, ignoreCase = true)

            val matchesRegion = region == "Todas" || crop.department.equals(region, ignoreCase = true)
            val matchesCategory = category == "Todas" || crop.category.equals(category, ignoreCase = true)
            val matchesOrganic = !organic || crop.isOrganic

            matchesQuery && matchesRegion && matchesCategory && matchesOrganic
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteListings: StateFlow<List<CropListingEntity>> = repository.favoriteListings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Transport Requests
    val transportRequests: StateFlow<List<TransportRequestEntity>> = repository.allTransportRequests
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Active Role Insights
    val activeRoleInsights: StateFlow<List<AiInsightEntity>> = userProfile
        .flatMapLatest { profile ->
            val role = profile?.activeRole ?: "AGRICULTOR"
            repository.getAiInsights(role)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Interactive AI Assistant State
    private val _aiChatMessages = MutableStateFlow<List<AiChatBubble>>(
        listOf(
            AiChatBubble(
                id = "init_1",
                sender = "AgroLink IA",
                text = "¡Hola! Soy AgroLink IA, tu asesor inteligente del campo peruano. ¿En qué puedo ayudarte hoy? Puedes consultarme precios de mercado, consejos de siembra/cosecha, fletes o analizar la salud de tus cultivos.",
                isAi = true
            )
        )
    )
    val aiChatMessages: StateFlow<List<AiChatBubble>> = _aiChatMessages.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    // Actions
    fun switchActiveRole(newRole: String) {
        viewModelScope.launch {
            repository.updateActiveRole(newRole)
        }
    }

    fun toggleFavorite(listingId: Long, currentFav: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(listingId, currentFav)
        }
    }

    fun createNewListing(
        cropName: String,
        variety: String,
        category: String,
        department: String,
        province: String,
        quantityTons: Double,
        pricePerKg: Double,
        harvestDate: String,
        isOrganic: Boolean,
        certifications: String
    ) {
        viewModelScope.launch {
            val profile = userProfile.value
            val sellerName = profile?.fullName ?: "Productor Verificado"
            val sellerPhone = profile?.phone ?: "+51 900 000 000"
            val sellerRating = profile?.reputation ?: 4.8

            // AI dynamic price calculation logic for Peru market
            val aiPrice = pricePerKg * 1.05

            val newListing = CropListingEntity(
                cropName = cropName,
                variety = variety,
                category = category,
                department = department,
                province = province,
                quantityTons = quantityTons,
                pricePerKg = pricePerKg,
                aiSuggestedPrice = String.format("%.2f", aiPrice).toDoubleOrNull() ?: pricePerKg,
                harvestDate = harvestDate,
                isOrganic = isOrganic,
                certifications = certifications,
                status = "ACTIVA",
                sellerName = sellerName,
                sellerPhone = sellerPhone,
                sellerRating = sellerRating
            )

            repository.addCropListing(newListing)
        }
    }

    fun createTransportRequest(
        cropName: String,
        originRegion: String,
        destinationRegion: String,
        tonnage: Double,
        cargoType: String
    ) {
        viewModelScope.launch {
            val distKm = when {
                originRegion.contains("Junín") -> 310.0
                originRegion.contains("Cusco") -> 1100.0
                originRegion.contains("Piura") -> 980.0
                originRegion.contains("Cajamarca") -> 850.0
                originRegion.contains("Huánuco") -> 410.0
                else -> 450.0
            }
            val cost = calculateFreightCost(distKm, tonnage, cargoType).totalCostSoles

            val request = TransportRequestEntity(
                cropName = cropName,
                originRegion = originRegion,
                destinationRegion = destinationRegion,
                tonnage = tonnage,
                cargoType = cargoType,
                estimatedDistanceKm = distKm,
                estimatedCostSoles = cost,
                status = "SOLICITADO"
            )

            repository.createTransportRequest(request)
        }
    }

    fun acceptTransportRequest(id: Long, carrierName: String, phone: String, plate: String) {
        viewModelScope.launch {
            repository.acceptTransport(id, carrierName, phone, plate)
        }
    }

    fun askAiAssistant(userQuery: String, imageBase64: String? = null) {
        if (userQuery.isBlank() && imageBase64 == null) return

        val userBubble = AiChatBubble(
            id = "usr_${System.currentTimeMillis()}",
            sender = "Tú",
            text = if (imageBase64 != null && userQuery.isBlank()) "📷 [Imagen de cultivo enviada para análisis de salud/plaga]" else userQuery,
            isAi = false
        )

        _aiChatMessages.value = _aiChatMessages.value + userBubble
        _isAiThinking.value = true

        viewModelScope.launch {
            val currentRole = userProfile.value?.activeRole ?: "AGRICULTOR"
            val aiReply = repository.askGeminiAi(
                prompt = if (userQuery.isBlank()) "Analiza esta fotografía de mi cultivo en Perú. Detecta la salud de la planta, posibles enfermedades o plagas y proporciona recomendaciones fitosanitarias." else userQuery,
                role = currentRole,
                imageBase64 = imageBase64
            )

            val aiBubble = AiChatBubble(
                id = "ai_${System.currentTimeMillis()}",
                sender = "AgroLink IA",
                text = aiReply,
                isAi = true
            )

            _aiChatMessages.value = _aiChatMessages.value + aiBubble
            _isAiThinking.value = false
        }
    }

    fun calculateFreightCost(distanceKm: Double, tonnage: Double, cargoType: String): FreightEstimate {
        val baseRatePerKmTon = if (cargoType.contains("Refrigerado")) 0.85 else 0.65
        val fuelMultiplier = 1.15
        val totalCost = (distanceKm * tonnage * baseRatePerKmTon * fuelMultiplier) + 120.0 // + 120 tolls base
        val fuel = totalCost * 0.45
        val tolls = 120.0

        return FreightEstimate(
            distanceKm = distanceKm,
            tonnage = tonnage,
            totalCostSoles = String.format("%.2f", totalCost).toDoubleOrNull() ?: totalCost,
            fuelEstimateSoles = String.format("%.2f", fuel).toDoubleOrNull() ?: fuel,
            tollsEstimateSoles = tolls,
            costPerTonKmSoles = baseRatePerKmTon
        )
    }
}
