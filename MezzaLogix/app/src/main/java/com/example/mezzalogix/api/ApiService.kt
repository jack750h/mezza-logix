package com.example.mezzalogix.api

import com.example.mezzalogix.entity.BatchTracking
import com.example.mezzalogix.entity.ClientEntity
import com.example.mezzalogix.entity.ConsumptionEntity
import com.example.mezzalogix.entity.OrderEntity
import com.example.mezzalogix.entity.OrderItemEntity
import com.example.mezzalogix.entity.PalletEntity
import com.example.mezzalogix.entity.PalletLocationEntity
import com.example.mezzalogix.entity.RecipeEntity
import com.example.mezzalogix.entity.RecipeIngredientEntity
import com.example.mezzalogix.entity.UploadInitRequest
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @GET("getRecipes")
    suspend fun getRecipes(): Response<List<RecipeEntity>>

    @GET("getClients")
    suspend fun getClients(): Response<List<ClientEntity>>

    @GET("getRecipeIngredients")
    suspend fun getRecipeIngredients(): Response<List<RecipeIngredientEntity>>

    @GET("getPallets")
    suspend fun getPallets(): Response<List<PalletEntity>>

    @GET("getPalletLocations")
    suspend fun getPalletLocations(): Response<List<PalletLocationEntity>>

    @POST("initializeUpload")
    fun initializeUpload(@Body request: UploadInitRequest): Call<Int>

    @POST("insertConsumption")
    suspend fun insertConsumption(@Body info: ConsumptionEntity): Call<Void>

    @POST("insertPalletLocation")
    suspend fun insertPalletLocation(@Body palletLocation: PalletLocationEntity): Call<Void>

    @POST("insertBatchTracking")
    suspend fun insertBatchTracking(@Body batchTracking: BatchTracking): Call<Void>

    @POST("insertOrderHeader")
    suspend fun insertOrderHeader(@Body orderHeader: OrderEntity): Call<Void>

    @POST("insertOrderItem")
    suspend fun insertOrderItem(@Body orderItem: OrderItemEntity): Call<Void>

    @POST("validateUpload")
    fun validateUpload(@Query("uploadId") uploadId: Int, @Query("uploadedCount") uploadedCount: Int): Call<Void>

    @POST("markUploadIncomplete")
    fun markUploadIncomplete(@Query("uploadId") uploadId: Int): Call<Void>

    @POST("markUploadComplete")
    fun markUploadComplete(@Query("uploadId") uploadId: Int): Call<Void>
}