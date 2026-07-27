package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfileEntity::class,
        CropListingEntity::class,
        TransportRequestEntity::class,
        ChatMessageEntity::class,
        AiInsightEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AgroDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun cropDao(): CropDao
    abstract fun transportDao(): TransportDao
    abstract fun chatDao(): ChatDao
    abstract fun aiInsightDao(): AiInsightDao

    companion object {
        @Volatile
        private var INSTANCE: AgroDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AgroDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AgroDatabase::class.java,
                    "agrolink_database"
                )
                    .addCallback(AgroDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AgroDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database)
                }
            }
        }

        suspend fun populateInitialData(db: AgroDatabase) {
            // Default user profile
            val initialUser = UserProfileEntity(
                id = 1,
                fullName = "Mateo Vilca Mendoza",
                documentType = "DNI",
                documentNumber = "45892103",
                email = "mateo.vilca@agrolink.pe",
                phone = "+51 984 521 039",
                department = "Junín",
                province = "Chanchamayo",
                activeRole = "AGRICULTOR",
                availableRoles = "AGRICULTOR,COMPRADOR,TRANSPORTISTA,EXPORTADOR,COOPERATIVA",
                verificationLevel = 4, // Nivel 4 Documento & Empresa Validado
                reputation = 4.9,
                organizationName = "Asociación AgroValle Chanchamayo"
            )
            db.userDao().insertOrUpdateProfile(initialUser)

            // Pre-populate crops
            val initialCrops = listOf(
                CropListingEntity(
                    cropName = "Palta Hass",
                    variety = "Hass Exportación",
                    category = "Frutas",
                    department = "Junín",
                    province = "Chanchamayo",
                    quantityTons = 12.5,
                    pricePerKg = 5.80,
                    aiSuggestedPrice = 6.20,
                    harvestDate = "15 Ago 2026",
                    isOrganic = true,
                    certifications = "GlobalGAP, Orgánico SENASA",
                    status = "ACTIVA",
                    sellerName = "Juan Quispe Morales",
                    sellerPhone = "+51 964 123 456",
                    sellerRating = 4.9,
                    isFavorite = true
                ),
                CropListingEntity(
                    cropName = "Cacao Chuncho",
                    variety = "Fino de Aroma",
                    category = "Café y Cacao",
                    department = "Cusco",
                    province = "La Convención",
                    quantityTons = 8.0,
                    pricePerKg = 14.50,
                    aiSuggestedPrice = 15.20,
                    harvestDate = "10 Ago 2026",
                    isOrganic = true,
                    certifications = "FairTrade, Orgánico UE",
                    status = "ACTIVA",
                    sellerName = "Coop. Agraria Quillabamba",
                    sellerPhone = "+51 984 777 888",
                    sellerRating = 4.95,
                    isFavorite = false
                ),
                CropListingEntity(
                    cropName = "Café Geisha",
                    variety = "Geisha Lavado 88 pts",
                    category = "Café y Cacao",
                    department = "Cajamarca",
                    province = "Jaén",
                    quantityTons = 5.0,
                    pricePerKg = 28.00,
                    aiSuggestedPrice = 29.50,
                    harvestDate = "28 Jul 2026",
                    isOrganic = false,
                    certifications = "Specialty Coffee Cert",
                    status = "ACTIVA",
                    sellerName = "María Mamani Aruquipa",
                    sellerPhone = "+51 976 333 222",
                    sellerRating = 4.85,
                    isFavorite = true
                ),
                CropListingEntity(
                    cropName = "Papa Amarilla Tumbay",
                    variety = "Tumbay Nativa",
                    category = "Tubérculos",
                    department = "Huánuco",
                    province = "Ambo",
                    quantityTons = 18.0,
                    pricePerKg = 2.40,
                    aiSuggestedPrice = 2.60,
                    harvestDate = "02 Ago 2026",
                    isOrganic = true,
                    certifications = "SENASA Nativa",
                    status = "ACTIVA",
                    sellerName = "Pedro Condori Rivas",
                    sellerPhone = "+51 962 444 111",
                    sellerRating = 4.70,
                    isFavorite = false
                ),
                CropListingEntity(
                    cropName = "Quinua Real Blanca",
                    variety = "Real Altiplano",
                    category = "Cereales",
                    department = "Puno",
                    province = "Juliaca",
                    quantityTons = 15.0,
                    pricePerKg = 8.20,
                    aiSuggestedPrice = 8.60,
                    harvestDate = "20 Jul 2026",
                    isOrganic = true,
                    certifications = "USDA Organic, FairTrade",
                    status = "ACTIVA",
                    sellerName = "Asociación AgroPuno",
                    sellerPhone = "+51 951 888 999",
                    sellerRating = 4.90,
                    isFavorite = false
                ),
                CropListingEntity(
                    cropName = "Mango Kent",
                    variety = "Kent Calibre A",
                    category = "Frutas",
                    department = "Piura",
                    province = "Tambogrande",
                    quantityTons = 22.0,
                    pricePerKg = 3.50,
                    aiSuggestedPrice = 3.80,
                    harvestDate = "25 Ago 2026",
                    isOrganic = false,
                    certifications = "GlobalGAP, USDA APHIS",
                    status = "ACTIVA",
                    sellerName = "Carlos Flores Ramos",
                    sellerPhone = "+51 969 555 444",
                    sellerRating = 4.80,
                    isFavorite = false
                )
            )
            db.cropDao().insertAll(initialCrops)

            // Pre-populate transport requests
            val initialTransports = listOf(
                TransportRequestEntity(
                    cropName = "Palta Hass (12.5 T)",
                    originRegion = "Chanchamayo, Junín",
                    destinationRegion = "Mercado Mayorista Santa Anita, Lima",
                    tonnage = 12.5,
                    cargoType = "Camión Baranda / Malla",
                    estimatedDistanceKm = 310.0,
                    estimatedCostSoles = 2480.0,
                    carrierName = "Transportes Los Andes E.I.R.L.",
                    carrierPhone = "+51 964 888 111",
                    vehiclePlate = "W2V-891",
                    status = "EN_RUTA"
                ),
                TransportRequestEntity(
                    cropName = "Café Geisha (5.0 T)",
                    originRegion = "Jaén, Cajamarca",
                    destinationRegion = "Puerto del Callao, Lima",
                    tonnage = 5.0,
                    cargoType = "Furgón Hermético Seco",
                    estimatedDistanceKm = 820.0,
                    estimatedCostSoles = 4100.0,
                    carrierName = "",
                    carrierPhone = "",
                    vehiclePlate = "",
                    status = "SOLICITADO"
                )
            )
            db.transportDao().insertAll(initialTransports)

            // Pre-populate AI insights
            val initialAiInsights = listOf(
                AiInsightEntity(
                    roleTarget = "AGRICULTOR",
                    title = "Oportunidad de Venta: Palta Hass",
                    content = "La demanda en Lima subió un 14% esta semana debido a menores envíos de la costa sur. Se recomienda listar a S/ 6.20/kg.",
                    confidenceScore = 0.94,
                    category = "PRECIO"
                ),
                AiInsightEntity(
                    roleTarget = "AGRICULTOR",
                    title = "Alerta Climática Junín",
                    content = "Se prevén lluvias moderadas en la selva central el viernes. Proteja la fruta cosechada con coberturas impermeables.",
                    confidenceScore = 0.89,
                    category = "CLIMA"
                ),
                AiInsightEntity(
                    roleTarget = "COMPRADOR",
                    title = "Tendencia Cacao Fino de Aroma",
                    content = "Lotes de Cusco ofrecen excelente relación rendimiento/precio ante la escasez internacional en África Occidental.",
                    confidenceScore = 0.96,
                    category = "PRECIO"
                ),
                AiInsightEntity(
                    roleTarget = "TRANSPORTISTA",
                    title = "Ruta Optimizada Carretera Central",
                    content = "Tramo Ticlio despejado. Salir antes de las 4:00 AM reduce el tiempo de viaje a Lima en 1.5 horas.",
                    confidenceScore = 0.91,
                    category = "RUTAS"
                )
            )
            db.aiInsightDao().insertAll(initialAiInsights)

            // Pre-populate initial chat message
            val initialChats = listOf(
                ChatMessageEntity(
                    conversationId = "conv_1",
                    senderName = "Empresa AgroMayorista Lima",
                    senderRole = "COMPRADOR",
                    messageText = "Hola Mateo, vi tu publicación de Palta Hass de 12.5 T. ¿Aceptas S/ 6.00/kg si compramos todo el lote?",
                    isFromMe = false
                ),
                ChatMessageEntity(
                    conversationId = "conv_1",
                    senderName = "IA AgroAssistant (Sugerencia)",
                    senderRole = "ASISTENTE_IA",
                    messageText = "💡 Sugerencia IA: S/ 6.00/kg es una oferta justa (3% por encima de tu base). Puedes cerrar reservando el 50% de adelanto.",
                    isFromMe = false,
                    isAiSuggestion = true
                )
            )
            initialChats.forEach { db.chatDao().insertMessage(it) }
        }
    }
}
