package com.zayansd.payra.domain.repository

import com.zayansd.payra.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    suspend fun signInWithGoogle(idToken: String): Result<User>
    suspend fun signOut()
    suspend fun isLoggedIn(): Boolean
    suspend fun setPin(pin: String): Result<Unit>
    suspend fun verifyPin(pin: String): Result<Boolean>
    suspend fun isPinSet(): Boolean
    suspend fun setBiometricEnabled(enabled: Boolean)
    suspend fun isBiometricEnabled(): Boolean
    suspend fun updateUserProfile(user: User): Result<Unit>
    fun getCurrentUserId(): String?
}
