package com.hisabkhata.data.cloud

import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The signed-in account, or null when the app is locked behind sign-in. */
data class CloudAccount(val userId: String, val email: String?)

enum class SignInFailure {
    INVALID_CREDENTIALS,
    /** The owner disabled this account in Supabase; the server rejected the sign-in. */
    ACCOUNT_DISABLED,
    NETWORK,
    UNEXPECTED
}

sealed interface SignInOutcome {
    data object Success : SignInOutcome
    data class Failed(val reason: SignInFailure) : SignInOutcome
}

/**
 * Owns the current session for this process only.
 *
 * Accounts are created by the owner in the Supabase dashboard with sign-up disabled,
 * so there is no registration path here at all — only email + password sign-in.
 */
@Singleton
open class CloudSession @Inject constructor(private val auth: Auth?) {
    /** Test-only: a signed-out session with no network client. */
    protected constructor() : this(null)
    private val mutableAccount = MutableStateFlow<CloudAccount?>(null)
    val account: StateFlow<CloudAccount?> = mutableAccount.asStateFlow()

    private val passwordRequired = MutableStateFlow(false)
    val mustChangePassword = passwordRequired.asStateFlow()
    fun currentUserId(): String? = mutableAccount.value?.userId?.takeUnless { passwordRequired.value }

    suspend fun checkPasswordRequirement() {
        val token = auth?.currentAccessTokenOrNull() ?: error("Not signed in")
        val response = PasswordApi.call(token, "status")
        passwordRequired.value = response["required"]?.toString() != "false"
    }

    suspend fun changeTemporaryPassword(current: String, password: String) {
        val token = auth?.currentAccessTokenOrNull() ?: error("Not signed in")
        PasswordApi.call(token, "change", mapOf("current_password" to current, "password" to password))
        passwordRequired.value = false
    }

    suspend fun signIn(email: String, password: String): SignInOutcome {
        val auth = auth ?: return SignInOutcome.Failed(SignInFailure.UNEXPECTED)
        return try {
            auth.signInWith(Email) {
                this.email = email.trim()
                this.password = password
            }
            val user = auth.currentSessionOrNull()?.user
            if (user == null) {
                SignInOutcome.Failed(SignInFailure.UNEXPECTED)
            } else {
                checkPasswordRequirement()
                mutableAccount.value = CloudAccount(user.id, user.email)
                SignInOutcome.Success
            }
        } catch (cancellation: kotlinx.coroutines.CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            SignInOutcome.Failed(classify(error))
        }
    }

    fun currentRefreshToken(): String? = auth?.currentSessionOrNull()?.refreshToken

    open suspend fun restoreSession(refreshToken: String): Boolean {
        val auth = this.auth ?: return false
        return try {
            auth.refreshSession(refreshToken)
            val user = auth.currentSessionOrNull()?.user ?: return false
            checkPasswordRequirement()
            mutableAccount.value = CloudAccount(user.id, user.email)
            true
        } catch (cancellation: kotlinx.coroutines.CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            false
        }
    }

    suspend fun signOut() {
        // Local session state is cleared even if the network call fails, so the
        // app never keeps a stale owner visible to the next person using the phone.
        runCatching { auth?.signOut() }
        mutableAccount.value = null
        passwordRequired.value = false
    }

    private fun classify(error: Exception): SignInFailure {
        val text = (error.message ?: "") + " " + (error.cause?.message ?: "")
        return when {
            text.contains("disabled", ignoreCase = true) -> SignInFailure.ACCOUNT_DISABLED
            text.contains("invalid", ignoreCase = true) ||
                text.contains("credentials", ignoreCase = true) -> SignInFailure.INVALID_CREDENTIALS
            text.contains("unable to resolve", ignoreCase = true) ||
                text.contains("host", ignoreCase = true) ||
                text.contains("timeout", ignoreCase = true) ||
                text.contains("connect", ignoreCase = true) -> SignInFailure.NETWORK
            else -> SignInFailure.UNEXPECTED
        }
    }
}
