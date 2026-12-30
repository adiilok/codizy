package com.codeair.mhe.auth

import android.content.Context
import android.app.Activity
import com.codeair.mhe.auth.model.AppUser
import com.codeair.mhe.auth.model.AuthState
import com.codeair.mhe.auth.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow

object AuthRepositoryProvider {
    fun get(context: Context): AuthRepository = LocalAccount
}

private object LocalAccount : AuthRepository {
    override val authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    override val currentUser: AppUser? = null
    private fun <T> unavailable(): Result<T> = Result.failure(UnsupportedOperationException("This build uses local workspaces"))
    override suspend fun signInWithEmail(email: String, password: String): Result<AppUser> = unavailable()
    override suspend fun signUpWithEmail(name: String, email: String, password: String): Result<AppUser> = unavailable()
    override suspend fun signInWithGoogle(idToken: String): Result<AppUser> = unavailable()
    override suspend fun signInWithGitHub(activity: Activity): Result<AppUser> = unavailable()
    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> = unavailable()
    override suspend fun sendEmailVerification(): Result<Unit> = unavailable()
    override suspend fun reloadUser(): Result<AppUser?> = unavailable()
    override suspend fun updateDisplayName(displayName: String): Result<Unit> = unavailable()
    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> = unavailable()
    override suspend fun reauthenticate(password: String): Result<Unit> = unavailable()
    override suspend fun deleteAccount(password: String?): Result<Unit> = unavailable()
    override suspend fun signOut(): Result<Unit> = Result.success(Unit)
}
