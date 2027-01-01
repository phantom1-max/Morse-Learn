package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

class AuthManager(private val context: Context) {

    private val auth: FirebaseAuth? = runCatching {
        val hasFirebase = FirebaseApp.getApps(context).isNotEmpty() ||
            FirebaseApp.initializeApp(context) != null
        if (hasFirebase) Firebase.auth else null
    }.onFailure { e ->
        Log.w("AuthManager", "FirebaseAuth unavailable at startup: ${e.message}")
    }.getOrNull()

    private val credentialManager: CredentialManager? = runCatching {
        CredentialManager.create(context)
    }.onFailure { e ->
        Log.w("AuthManager", "CredentialManager unavailable at startup: ${e.message}")
    }.getOrNull()

    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth?.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    init {
        auth?.addAuthStateListener { firebaseAuth ->
            _currentUser.value = firebaseAuth.currentUser
        }
    }

    /**
     * Attempts silent sign-in on app startup.
     */
    suspend fun attemptAutoSignIn() {
        val firebaseAuth = auth ?: return
        val credManager = credentialManager ?: return
        if (firebaseAuth.currentUser != null) return

        val activity = context.findActivity() ?: return
        val webClientId = getWebClientId() ?: return

        try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credManager.getCredential(activity, request)
            handleCredential(result.credential)
        } catch (e: NoCredentialException) {
            Log.d("AuthManager", "No saved Google credentials for auto sign-in: ${e.message}")
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            // Silent sign-in fail is expected if no prior account is cached; non-fatal
            Log.d("AuthManager", "Auto sign-in silent pass: ${e.message}")
        }
    }

    /**
     * Interactive Google Sign-In with visible button and account selector bottom-sheet.
     */
    suspend fun signInWithGoogle(activityContext: Context) {
        if (auth == null) {
            _authError.value = "Cloud sign-in is unavailable in this build"
            return
        }
        val credManager = credentialManager
        if (credManager == null) {
            _authError.value = "Google Credential Manager is unavailable on this device"
            return
        }

        val activity = activityContext.findActivity()
        if (activity == null) {
            _authError.value = "Unable to locate Activity for sign-in"
            return
        }

        val webClientId = getWebClientId()
        if (webClientId == null) {
            _authError.value = "Google Web Client ID missing in config"
            return
        }

        _isLoading.value = true
        _authError.value = null

        try {
            val signInOption = GetSignInWithGoogleOption.Builder(webClientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()

            val result = credManager.getCredential(activity, request)
            handleCredential(result.credential)
        } catch (e: GetCredentialCancellationException) {
            Log.w("AuthManager", "User cancelled Google Sign-In")
            _authError.value = "Sign-in cancelled"
        } catch (e: NoCredentialException) {
            Log.w("AuthManager", "No Google credentials found on device: ${e.message}")
            _authError.value = "No Google account found on this device"
        } catch (e: GetCredentialException) {
            Log.e("AuthManager", "Credential Manager failure", e)
            _authError.value = e.localizedMessage ?: "Sign-in failed"
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.e("AuthManager", "Unexpected sign-in error", e)
            _authError.value = e.localizedMessage ?: "Authentication error"
        } finally {
            _isLoading.value = false
        }
    }

    /**
     * The Google Services Gradle plugin generates this resource when a Firebase
     * configuration file is present. Resolve it dynamically so builds without
     * google-services.json can still compile; Google sign-in reports a clear
     * configuration error at runtime in that case.
     */
    private fun getWebClientId(): String? {
        val resourceId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        if (resourceId == 0) return null
        return context.getString(resourceId).takeIf { it.isNotBlank() }
    }

    private suspend fun handleCredential(credential: Any) {
        val firebaseAuth = auth ?: return
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val idToken = googleIdTokenCredential.idToken
            val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = firebaseAuth.signInWithCredential(firebaseCredential).await()
            _currentUser.value = authResult.user
            _authError.value = null
        }
    }

    suspend fun signOut() {
        withContext(NonCancellable + Dispatchers.IO) {
            try {
                auth?.signOut()
                _currentUser.value = null
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("AuthManager", "Error during sign-out", e)
            }
        }
    }

    fun clearError() {
        _authError.value = null
    }
}
