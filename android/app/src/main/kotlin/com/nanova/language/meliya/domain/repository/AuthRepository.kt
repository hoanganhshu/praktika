package com.nanova.language.meliya.domain.repository

import android.content.Context

interface AuthRepository {
    suspend fun signInWithEmail(email: String, password: String)
    suspend fun createAccount(email: String, password: String)
    suspend fun sendPasswordReset(email: String)
    suspend fun signInWithGoogle(context: Context)
    suspend fun signOut() {}
}
