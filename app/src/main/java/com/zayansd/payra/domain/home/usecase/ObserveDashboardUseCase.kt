package com.zayansd.payra.domain.home.usecase

import com.zayansd.payra.domain.home.model.DashboardData
import com.zayansd.payra.domain.home.repository.HomeRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveDashboardUseCase @Inject constructor(
    private val repository: HomeRepository
) {
    operator fun invoke(): Flow<DashboardData> = repository.observeDashboard()
}
