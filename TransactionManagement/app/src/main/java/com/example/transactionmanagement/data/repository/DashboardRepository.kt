package com.example.transactionmanagement.data.repository

import com.example.transactionmanagement.data.model.DashboardData
import com.example.transactionmanagement.data.remote.DashboardDataSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepository @Inject constructor(
    private val dashboardDataSource: DashboardDataSource
) {
    suspend fun getDashboardData(): Result<DashboardData> {
        return dashboardDataSource.getDashboardData()
    }
}
