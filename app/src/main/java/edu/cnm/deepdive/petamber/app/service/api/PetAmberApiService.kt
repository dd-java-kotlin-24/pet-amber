package edu.cnm.deepdive.petamber.app.service.api

import edu.cnm.deepdive.petamber.app.service.dto.AlertDto
import edu.cnm.deepdive.petamber.app.service.dto.CreateAlertRequest
import edu.cnm.deepdive.petamber.app.service.dto.CreateSightingRequest
import edu.cnm.deepdive.petamber.app.service.dto.ResolveAlertRequest
import edu.cnm.deepdive.petamber.app.service.dto.SightingDto
import edu.cnm.deepdive.petamber.app.service.dto.UpdateProfileRequest
import edu.cnm.deepdive.petamber.app.service.dto.UserProfileDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface PetAmberApiService {

    @GET("alerts")
    suspend fun getAlerts(
        @Query("status") status: String? = null,
        @Query("species") species: String? = null
    ): List<AlertDto>

    @GET("alerts/{externalKey}")
    suspend fun getAlert(@Path("externalKey") externalKey: String): AlertDto

    @POST("alerts")
    suspend fun createAlert(@Body request: CreateAlertRequest): AlertDto

    @PATCH("alerts/{externalKey}/resolve")
    suspend fun resolveAlert(
        @Path("externalKey") externalKey: String,
        @Body request: ResolveAlertRequest
    ): AlertDto

    @GET("alerts/{externalKey}/sightings")
    suspend fun getSightings(@Path("externalKey") externalKey: String): List<SightingDto>

    @POST("alerts/{externalKey}/sightings")
    suspend fun createSighting(
        @Path("externalKey") externalKey: String,
        @Body request: CreateSightingRequest
    ): SightingDto

    @GET("profiles/me")
    suspend fun getMyProfile(): UserProfileDto

    @PUT("profiles/me")
    suspend fun updateMyProfile(@Body request: UpdateProfileRequest): UserProfileDto
}
