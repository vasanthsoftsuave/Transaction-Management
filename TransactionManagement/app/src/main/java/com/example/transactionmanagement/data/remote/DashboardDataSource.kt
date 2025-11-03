package com.example.transactionmanagement.data.remote

import com.example.transactionmanagement.data.model.DashboardData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardDataSource @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getDashboardData(): Result<DashboardData> = withContext(Dispatchers.IO) {
        try {
            val dashboardData = apiService.getUserData()
            Result.success(dashboardData)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
