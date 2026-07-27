package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.AiInsightEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.CropListingEntity
import com.example.data.local.entity.TransportRequestEntity
import com.example.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profiles WHERE id = 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profiles SET activeRole = :newRole WHERE id = 1")
    suspend fun updateActiveRole(newRole: String)
}

@Dao
interface CropDao {
    @Query("SELECT * FROM crop_listings ORDER BY createdAt DESC")
    fun getAllListings(): Flow<List<CropListingEntity>>

    @Query("SELECT * FROM crop_listings WHERE isFavorite = 1")
    fun getFavoriteListings(): Flow<List<CropListingEntity>>

    @Query("SELECT * FROM crop_listings WHERE department LIKE '%' || :region || '%' OR cropName LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchListings(query: String, region: String): Flow<List<CropListingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: CropListingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(listings: List<CropListingEntity>)

    @Query("UPDATE crop_listings SET isFavorite = :isFav WHERE id = :id")
    suspend fun toggleFavorite(id: Long, isFav: Boolean)

    @Query("UPDATE crop_listings SET status = :newStatus WHERE id = :id")
    suspend fun updateStatus(id: Long, newStatus: String)

    @Query("DELETE FROM crop_listings WHERE id = :id")
    suspend fun deleteListing(id: Long)
}

@Dao
interface TransportDao {
    @Query("SELECT * FROM transport_requests ORDER BY createdAt DESC")
    fun getAllTransportRequests(): Flow<List<TransportRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: TransportRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(requests: List<TransportRequestEntity>)

    @Query("UPDATE transport_requests SET status = :status, carrierName = :carrier, carrierPhone = :phone, vehiclePlate = :plate WHERE id = :id")
    suspend fun acceptTransport(id: Long, status: String, carrier: String, phone: String, plate: String)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages WHERE conversationId = :convId ORDER BY timestamp ASC")
    fun getMessagesForConversation(convId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)
}

@Dao
interface AiInsightDao {
    @Query("SELECT * FROM ai_insights WHERE roleTarget = :role OR roleTarget = 'TODOS' ORDER BY timestamp DESC")
    fun getInsightsForRole(role: String): Flow<List<AiInsightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInsight(insight: AiInsightEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(insights: List<AiInsightEntity>)
}
