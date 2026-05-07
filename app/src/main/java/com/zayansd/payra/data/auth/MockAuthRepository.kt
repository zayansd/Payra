package com.zayansd.payra.data.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.zayansd.payra.domain.auth.model.AuthUser
import com.zayansd.payra.domain.auth.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockAuthRepository @Inject constructor() : AuthRepository {
    
    private val _currentUser = MutableStateFlow<AuthUser?>(null)
    
    override suspend fun signInWithGoogle(context: Context): Result<AuthUser> {
        return try {
            // Mock successful Google Sign-In
            val mockUser = AuthUser(
                uid = "mock_user_12345",
                email = "user@example.com",
                displayName = "Mock User",
                photoUrl = null
            )
            _currentUser.value = mockUser
            Result.success(mockUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun handleSignInResult(result: GetCredentialResponse): Result<AuthUser> {
        // Mock implementation - return a mock user
        val mockUser = AuthUser(
            uid = "mock_user_12345",
            email = "user@example.com",
            displayName = "Mock User",
            photoUrl = null
        )
        _currentUser.value = mockUser
        return Result.success(mockUser)
    }
    
    override suspend fun signOut() {
        _currentUser.value = null
    }
    
    override fun observeCurrentUser(): Flow<AuthUser?> = _currentUser
}
