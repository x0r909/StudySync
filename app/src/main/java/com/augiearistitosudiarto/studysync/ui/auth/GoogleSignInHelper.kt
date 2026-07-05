package com.augiearistitosudiarto.studysync.ui.auth

import android.util.Log
import androidx.activity.ComponentActivity
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.augiearistitosudiarto.studysync.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleSignInHelper @Inject constructor() {

    suspend fun signIn(activity: ComponentActivity): Result<String> {
        return try {
            val webClientId = activity.getString(R.string.default_web_client_id)
            if (webClientId.isBlank()) {
                return Result.failure(
                    IllegalStateException("Web client ID Google tidak ditemukan di google-services.json"),
                )
            }
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val credential = GoogleIdTokenCredential.createFrom(result.credential.data)
            val idToken = credential.idToken
            if (idToken.isNullOrBlank()) {
                Result.failure(IllegalStateException("Token Google kosong"))
            } else {
                Result.success(idToken)
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(e)
        } catch (e: GetCredentialException) {
            Log.w(TAG, "Google credential error: ${e.type} ${e.errorMessage}", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.w(TAG, "Google sign-in error", e)
            Result.failure(e)
        }
    }

    private companion object {
        const val TAG = "GoogleSignInHelper"
    }
}
