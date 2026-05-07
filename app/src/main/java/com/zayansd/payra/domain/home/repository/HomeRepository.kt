package com.zayansd.payra.domain.home.repository

import com.zayansd.payra.domain.home.model.DashboardData
import kotlinx.coroutines.flow.Flow

interface HomeRepository {
    fun observeDashboard(): Flow<DashboardData>
}
