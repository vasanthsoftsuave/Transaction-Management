package com.example.transactionmanagement.data.remote

import com.example.transactionmanagement.data.model.DashboardData
import retrofit2.http.GET

interface ApiService {
    @GET("userData")
    suspend fun getUserData(): DashboardData
}
