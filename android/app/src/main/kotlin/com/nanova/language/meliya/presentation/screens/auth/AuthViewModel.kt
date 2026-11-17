package com.nanova.language.meliya.presentation.screens.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.nanova.language.meliya.domain.usecase.CreateAccountUseCase
import com.nanova.language.meliya.domain.usecase.SendPasswordResetUseCase
import com.nanova.language.meliya.domain.usecase.SignInWithEmailUseCase
import com.nanova.language.meliya.domain.usecase.SignInWithGoogleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isCreatingAccount: Boolean = false,
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val message: String? = null,
    val isError: Boolean = true
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInWithEmail: SignInWithEmailUseCase,
    private val createAccount: CreateAccountUseCase,
    private val resetPassword: SendPasswordResetUseCase,
    private val signInWithGoogle: SignInWithGoogleUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state = _state.asStateFlow()

    fun setEmail(value: String) = _state.update { it.copy(email = value, message = null) }
    fun setPassword(value: String) = _state.update { it.copy(password = value, message = null) }
    fun toggleMode() = _state.update {
        it.copy(isCreatingAccount = !it.isCreatingAccount, message = null)
    }

    fun submitEmail() = execute {
        val current = state.value
        if (current.email.isBlank() || !current.email.contains('@')) {
            throw IllegalArgumentException("Enter a valid email address.")
        }
        if (current.password.length < 6) {
            throw IllegalArgumentException("Password must contain at least 6 characters.")
        }
        if (current.isCreatingAccount) createAccount(current.email, current.password)
        else signInWithEmail(current.email, current.password)
        "Signed in successfully."
    }

    fun submitGoogle(context: Context) = execute {
        signInWithGoogle(context)
        "Signed in successfully."
    }

    fun forgotPassword() = execute(authenticateOnSuccess = false) {
        val email = state.value.email
        if (email.isBlank() || !email.contains('@')) {
            throw IllegalArgumentException("Enter your email to receive a password reset link.")
        }
        resetPassword(email)
        "A password reset email was sent if an account exists for this address."
    }

    private fun execute(authenticateOnSuccess: Boolean = true, action: suspend () -> String) {
        if (state.value.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, message = null) }
            try {
                val message = action()
                _state.update {
                    it.copy(
                        isLoading = false,
                        isAuthenticated = it.isAuthenticated || authenticateOnSuccess,
                        message = message,
                        isError = false
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                _state.update {
                    it.copy(isLoading = false, message = error.toUserMessage(), isError = true)
                }
            }
        }
    }

    private fun Throwable.toUserMessage(): String = when (this) {
        is IllegalArgumentException -> message ?: "The information is not valid."
        is FirebaseAuthWeakPasswordException -> "Password must contain at least 6 characters."
        is FirebaseAuthUserCollisionException -> "This email is already registered. Sign in instead of creating a new account."
        is FirebaseAuthInvalidCredentialsException -> "The email or password is incorrect."
        is FirebaseAuthException -> "Authentication is unavailable. Check your connection and try again."
        else -> message ?: "Something went wrong. Please try again."
    }
}
