package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val documentType: String, // DNI, RUC
    val documentNumber: String,
    val email: String,
    val phone: String,
    val department: String,
    val province: String,
    val activeRole: String, // AGRICULTOR, COMPRADOR, TRANSPORTISTA, EXPORTADOR, COOPERATIVA
    val availableRoles: String, // Comma separated: "AGRICULTOR,COMPRADOR,TRANSPORTISTA"
    val verificationLevel: Int, // 0 to 5
    val reputation: Double,
    val organizationName: String? = null
)

@Entity(tableName = "crop_listings")
data class CropListingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cropName: String,
    val variety: String,
    val category: String,
    val department: String,
    val province: String,
    val quantityTons: Double,
    val pricePerKg: Double,
    val aiSuggestedPrice: Double,
    val harvestDate: String,
    val isOrganic: Boolean,
    val certifications: String,
    val status: String, // ACTIVA, EN_NEGOCIACION, RESERVADA, VENDIDA
    val sellerName: String,
    val sellerPhone: String,
    val sellerRating: Double,
    val isFavorite: Boolean = false,
    val imageResName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transport_requests")
data class TransportRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cropName: String,
    val originRegion: String,
    val destinationRegion: String,
    val tonnage: Double,
    val cargoType: String, // Refrigerado, Camión Baranda, Sacos
    val estimatedDistanceKm: Double,
    val estimatedCostSoles: Double,
    val carrierName: String = "",
    val carrierPhone: String = "",
    val vehiclePlate: String = "",
    val status: String = "SOLICITADO", // SOLICITADO, ACEPTADO, EN_RUTA, ENTREGADO
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: String,
    val senderName: String,
    val senderRole: String,
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFromMe: Boolean = false,
    val isAiSuggestion: Boolean = false
)

@Entity(tableName = "ai_insights")
data class AiInsightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roleTarget: String,
    val title: String,
    val content: String,
    val confidenceScore: Double,
    val category: String, // PRECIO, CLIMA, PLAGAS, RUTAS, EXPORTACION
    val timestamp: Long = System.currentTimeMillis()
)
