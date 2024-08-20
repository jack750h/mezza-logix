package com.example.mezzalogix.api

import com.example.mezzalogix.entity.BatchTracking
import com.example.mezzalogix.entity.ConsumptionEntity
import com.example.mezzalogix.entity.PalletEntity
import com.example.mezzalogix.entity.PalletLocationEntity
import com.example.mezzalogix.entity.RecipeEntity
import com.example.mezzalogix.entity.RecipeIngredientEntity
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @GET("getRecipes")
    suspend fun getRecipes(): Response<List<RecipeEntity>>

    @GET("getRecipeIngredients")
    suspend fun getRecipeIngredients(): Response<List<RecipeIngredientEntity>>

    @GET("getPallets")
    suspend fun getPallets(): Response<List<PalletEntity>>

    @GET("getPalletLocations")
    suspend fun getPalletLocations(): Response<List<PalletLocationEntity>>

    @POST("insertConsumption")
    suspend fun insertConsumption(@Body consumption: ConsumptionEntity): Response<Unit>

    @POST("insertPalletLocation")
    suspend fun insertPalletLocation(@Body palletLocation: PalletLocationEntity): Response<Unit>

    @POST("insertBatchTracking")
    suspend fun insertBatchTracking(@Body batchTracking: BatchTracking): Response<Unit>
}