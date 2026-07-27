package com.example.data.repository

import com.example.data.local.dao.AiInsightDao
import com.example.data.local.dao.ChatDao
import com.example.data.local.dao.CropDao
import com.example.data.local.dao.TransportDao
import com.example.data.local.dao.UserDao
import com.example.data.local.entity.AiInsightEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.CropListingEntity
import com.example.data.local.entity.TransportRequestEntity
import com.example.data.local.entity.UserProfileEntity
import com.example.data.remote.GeminiClient
import kotlinx.coroutines.flow.Flow

class AgroRepository(
    private val userDao: UserDao,
    private val cropDao: CropDao,
    private val transportDao: TransportDao,
    private val chatDao: ChatDao,
    private val aiInsightDao: AiInsightDao
) {
    // User Profile & Roles
    val userProfile: Flow<UserProfileEntity?> = userDao.getUserProfile()

    suspend fun updateActiveRole(newRole: String) {
        userDao.updateActiveRole(newRole)
    }

    suspend fun saveUserProfile(profile: UserProfileEntity) {
        userDao.insertOrUpdateProfile(profile)
    }

    // Marketplace & Crops
    val allListings: Flow<List<CropListingEntity>> = cropDao.getAllListings()
    val favoriteListings: Flow<List<CropListingEntity>> = cropDao.getFavoriteListings()

    fun searchCrops(query: String, region: String): Flow<List<CropListingEntity>> {
        return cropDao.searchListings(query, region)
    }

    suspend fun addCropListing(listing: CropListingEntity) {
        cropDao.insertListing(listing)
    }

    suspend fun toggleFavorite(id: Long, currentFav: Boolean) {
        cropDao.toggleFavorite(id, !currentFav)
    }

    suspend fun updateListingStatus(id: Long, status: String) {
        cropDao.updateStatus(id, status)
    }

    // Transport & Logistics
    val allTransportRequests: Flow<List<TransportRequestEntity>> = transportDao.getAllTransportRequests()

    suspend fun createTransportRequest(request: TransportRequestEntity) {
        transportDao.insertRequest(request)
    }

    suspend fun acceptTransport(id: Long, carrierName: String, phone: String, plate: String) {
        transportDao.acceptTransport(
            id = id,
            status = "ACEPTADO",
            carrier = carrierName,
            phone = phone,
            plate = plate
        )
    }

    // Chat
    fun getMessages(conversationId: String): Flow<List<ChatMessageEntity>> {
        return chatDao.getMessagesForConversation(conversationId)
    }

    suspend fun sendChatMessage(message: ChatMessageEntity) {
        chatDao.insertMessage(message)
    }

    // AI Insights
    fun getAiInsights(role: String): Flow<List<AiInsightEntity>> {
        return aiInsightDao.getInsightsForRole(role)
    }

    suspend fun askGeminiAi(prompt: String, role: String, imageBase64: String? = null): String {
        return GeminiClient.askAgroAi(prompt, role, imageBase64)
    }
}
