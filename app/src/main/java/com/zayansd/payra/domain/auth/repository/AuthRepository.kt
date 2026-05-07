package com.zayansd.payra.domain.auth.repository

import android.content.Context
import androidx.credentials.GetCredentialResponse
import com.zayansd.payra.domain.auth.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun signInWithGoogle(context: Context): Result<AuthUser>
    suspend fun handleSignInResult(result: GetCredentialResponse): Result<AuthUser>
    suspend fun signOut()
    fun observeCurrentUser(): Flow<AuthUser?>
}
