package com.zayansd.payra.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.zayansd.payra.data.local.datastore.UserPreferences
import com.zayansd.payra.domain.model.User
import com.zayansd.payra.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val userPreferences: UserPreferences
) : AuthRepository {

    override val currentUser: Flow<User?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val fbUser = auth.currentUser
            if (fbUser != null) {
                trySend(
                    User(
                        id = fbUser.uid,
                        name = fbUser.displayName ?: "",
                        email = fbUser.email ?: "",
                        photoUrl = fbUser.photoUrl?.toString() ?: ""
                    )
                )
            } else {
                trySend(null)
            }
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override suspend fun signInWithGoogle(idToken: String): Result<User> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = firebaseAuth.signInWithCredential(credential).await()
        val fbUser = result.user ?: throw Exception("Authentication failed")

        val payraId = "PAYRA-${fbUser.uid.take(8).uppercase()}"
        val memberSince = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())

        // Save or update user in Firestore
        val userDoc = firestore.collection("users").document(fbUser.uid)
        val existing = userDoc.get().await()

        val user = if (existing.exists()) {
            val data = existing.data!!
            User(
                id = fbUser.uid,
                name = fbUser.displayName ?: data["name"] as? String ?: "",
                email = fbUser.email ?: data["email"] as? String ?: "",
                photoUrl = fbUser.photoUrl?.toString() ?: data["photoUrl"] as? String ?: "",
                payraId = data["payraId"] as? String ?: payraId,
                balance = (data["balance"] as? Number)?.toDouble() ?: 0.0,
                isPinSet = data["isPinSet"] as? Boolean ?: false,
                memberSince = data["memberSince"] as? String ?: memberSince,
                tier = data["tier"] as? String ?: "Standard",
                isIdentityVerified = data["isIdentityVerified"] as? Boolean ?: false
            )
        } else {
            val newUser = User(
                id = fbUser.uid,
                name = fbUser.displayName ?: "",
                email = fbUser.email ?: "",
                photoUrl = fbUser.photoUrl?.toString() ?: "",
                payraId = payraId,
                balance = 12450.00, // Demo starting balance
                memberSince = memberSince
            )
            userDoc.set(mapOf(
                "id" to newUser.id,
                "name" to newUser.name,
                "email" to newUser.email,
                "photoUrl" to newUser.photoUrl,
                "payraId" to newUser.payraId,
                "balance" to newUser.balance,
                "isPinSet" to false,
                "memberSince" to memberSince,
                "tier" to "Standard",
                "isIdentityVerified" to false
            )).await()
            newUser
        }

        // Save to local prefs
        userPreferences.saveUserId(user.id)
        userPreferences.saveUserName(user.name)
        userPreferences.saveUserEmail(user.email)
        userPreferences.saveUserPhoto(user.photoUrl)
        userPreferences.savePayraId(user.payraId)
        userPreferences.saveBalance(user.balance)
        userPreferences.saveMemberSince(user.memberSince)
        userPreferences.setLoggedIn(true)

        user
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
        userPreferences.clearAll()
    }

    override suspend fun isLoggedIn(): Boolean =
        userPreferences.isLoggedInFlow.first() && firebaseAuth.currentUser != null

    override suspend fun setPin(pin: String): Result<Unit> = runCatching {
        val hash = hashPin(pin)
        userPreferences.savePinHash(hash)
        userPreferences.setIsPinSet(true)

        val userId = firebaseAuth.currentUser?.uid ?: throw Exception("Not authenticated")
        firestore.collection("users").document(userId)
            .update("isPinSet", true).await()
    }

    override suspend fun verifyPin(pin: String): Result<Boolean> = runCatching {
        val storedHash = userPreferences.getPinHash() ?: return Result.success(false)
        hashPin(pin) == storedHash
    }

    override suspend fun isPinSet(): Boolean =
        userPreferences.isPinSetFlow.first()

    override suspend fun setBiometricEnabled(enabled: Boolean) {
        userPreferences.setBiometricEnabled(enabled)
    }

    override suspend fun isBiometricEnabled(): Boolean =
        userPreferences.isBiometricEnabledFlow.first()

    override suspend fun updateUserProfile(user: User): Result<Unit> = runCatching {
        val userId = firebaseAuth.currentUser?.uid ?: throw Exception("Not authenticated")
        firestore.collection("users").document(userId).update(
            mapOf(
                "name" to user.name,
                "email" to user.email,
                "photoUrl" to user.photoUrl
            )
        ).await()
        userPreferences.saveUserName(user.name)
        userPreferences.saveUserEmail(user.email)
        userPreferences.saveUserPhoto(user.photoUrl)
    }

    override fun getCurrentUserId(): String? = firebaseAuth.currentUser?.uid

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(pin.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }
}
