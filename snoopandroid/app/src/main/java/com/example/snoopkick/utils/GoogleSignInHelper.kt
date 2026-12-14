package com.example.snoopkick.utils

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Helper class for Google Sign-In using Credential Manager API
 */
class GoogleSignInHelper(private val context: Context) {
    
    companion object {
        private const val TAG = "GoogleSignInHelper"
        
        // Web Client ID from Google Cloud Console
        // You need to create OAuth 2.0 credentials at https://console.cloud.google.com/
        // Create a Web Application type credential and use the Client ID here
        const val WEB_CLIENT_ID = "864177225580-4j9lb0r9qqgk8nmtni09hj69frqdv8t9.apps.googleusercontent.com"
    }
    
    private val credentialManager = CredentialManager.create(context)
    
    /**
     * Data class to hold Google Sign-In result
     */
    data class GoogleSignInResult(
        val idToken: String,
        val email: String,
        val displayName: String?,
        val profilePictureUrl: String?
    )
    
    /**
     * Initiates Google Sign-In flow
     * @return GoogleSignInResult on success, null on failure
     */
    suspend fun signIn(): Result<GoogleSignInResult> = withContext(Dispatchers.IO) {
        try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false) // Allow any Google account
                .setServerClientId(WEB_CLIENT_ID)
                .setAutoSelectEnabled(false) // Let user choose account
                .build()
            
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            
            val result = credentialManager.getCredential(
                request = request,
                context = context
            )
            
            handleSignInResult(result)
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Google Sign-In failed: ${e.message}", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error during Google Sign-In: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    private fun handleSignInResult(result: GetCredentialResponse): Result<GoogleSignInResult> {
        val credential = result.credential
        
        return when (credential) {
            is CustomCredential -> {
                if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    try {
                        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                        
                        val email = googleIdTokenCredential.id
                            .takeIf { it.contains("@") }
                            ?: googleIdTokenCredential.displayName
                            ?: "google_user@example.com"
                        
                        val signInResult = GoogleSignInResult(
                            idToken = googleIdTokenCredential.idToken,
                            email = email,
                            displayName = googleIdTokenCredential.displayName,
                            profilePictureUrl = googleIdTokenCredential.profilePictureUri?.toString()
                        )
                        
                        Log.d(TAG, "Google Sign-In successful for: ${signInResult.email}")
                        Result.success(signInResult)
                    } catch (e: GoogleIdTokenParsingException) {
                        Log.e(TAG, "Invalid Google ID Token: ${e.message}", e)
                        Result.failure(e)
                    }
                } else {
                    Log.e(TAG, "Unexpected credential type: ${credential.type}")
                    Result.failure(Exception("Unexpected credential type"))
                }
            }
            else -> {
                Log.e(TAG, "Unexpected credential class: ${credential.javaClass.name}")
                Result.failure(Exception("Unexpected credential type"))
            }
        }
    }
}
