package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.data.UserRole
import com.example.ui.ProTrackViewModel
import com.example.ui.theme.ProBlue
import com.example.ui.theme.ProNavyText
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthWebException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (name: String, email: String) -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    val existing = Firebase.auth.currentUser
    if (existing != null) {
        onAuthSuccess(existing.displayName ?: "", existing.email ?: "")
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                Firebase.auth.signInWithCredential(
                    GoogleAuthProvider.getCredential(googleCred.idToken, null)
                ).await()
                val user = Firebase.auth.currentUser
                onAuthSuccess(user?.displayName ?: googleCred.displayName.orEmpty(), user?.email ?: googleCred.id)
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (name: String, email: String) -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                Firebase.auth.signInWithCredential(
                    GoogleAuthProvider.getCredential(googleCred.idToken, null)
                ).await()
                val user = Firebase.auth.currentUser
                onAuthSuccess(
                    user?.displayName ?: googleCred.displayName.orEmpty(),
                    user?.email ?: googleCred.id
                )
            } else {
                onAuthError("Unexpected credential type")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: GetCredentialProviderConfigurationException) {
            Log.w(
                "Auth",
                "Credential Manager provider unavailable; trying web OAuth fallback: ${e.message}",
                e
            )
            launchGoogleWebOAuthFallback(activity, onAuthSuccess, onAuthError, onAuthCancelled)
        } catch (e: GetCredentialUnsupportedException) {
            Log.w(
                "Auth",
                "Credential Manager unsupported; trying web OAuth fallback: ${e.message}",
                e
            )
            launchGoogleWebOAuthFallback(activity, onAuthSuccess, onAuthError, onAuthCancelled)
        } catch (e: NoCredentialException) {
            Log.w(
                "Auth",
                "No saved Google credential via Credential Manager; trying web OAuth fallback: ${e.message}",
                e
            )
            launchGoogleWebOAuthFallback(activity, onAuthSuccess, onAuthError, onAuthCancelled)
        } catch (e: GetCredentialException) {
            Log.w(
                "Auth",
                "Credential Manager failed (${e.type}); trying web OAuth fallback: ${e.message}",
                e
            )
            launchGoogleWebOAuthFallback(activity, onAuthSuccess, onAuthError, onAuthCancelled)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Google Sign-In failed")
        }
    }
}

private suspend fun launchGoogleWebOAuthFallback(
    activity: Activity,
    onAuthSuccess: (name: String, email: String) -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit
) {
    try {
        val provider = OAuthProvider.newBuilder("google.com")
            .addCustomParameter("prompt", "select_account")
            .build()
        val auth = Firebase.auth
        val result = (auth.pendingAuthResult
            ?: auth.startActivityForSignInWithProvider(activity, provider)).await()
        val user = result.user ?: auth.currentUser
        val email = user?.email.orEmpty()
        if (user != null && email.isNotBlank()) {
            onAuthSuccess(user.displayName.orEmpty(), email)
        } else {
            onAuthError("Unable to read Gmail address from Google Sign-In.")
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: FirebaseAuthWebException) {
        if (e.errorCode.contains("CANCELED", ignoreCase = true) ||
            e.message?.contains("canceled", ignoreCase = true) == true
        ) {
            Log.w("Auth", "Google web OAuth cancelled: ${e.message}", e)
            onAuthCancelled()
        } else {
            Log.e("Auth", "Google web OAuth failed", e)
            onAuthError(
                "Gmail Sign-In could not complete on this emulator/device (${e.localizedMessage ?: e.errorCode}). Please try on a phone with Google Play Services."
            )
        }
    } catch (e: Exception) {
        Log.e("Auth", "Google web OAuth fallback failed", e)
        onAuthError(
            "Gmail Sign-In requires Google Play Services or a browser on this device/emulator. Install the APK on a real Android phone to sign in with Gmail."
        )
    }
}

fun signOutGoogle(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun rememberCloudRefreshAction(
    role: UserRole,
    viewModel: ProTrackViewModel
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    return remember(role, viewModel, context, credentialManager) {
        {
            if (Firebase.auth.currentUser != null) {
                viewModel.syncNow()
            } else {
                attemptAutoSignIn(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = { name, email ->
                        viewModel.onGoogleAuthenticated(role, name, email, navigateHome = false)
                    },
                    onUnauthenticated = {
                        viewModel.showBanner("Please Log in with Gmail once first to enable cloud refresh.")
                    },
                    scope = scope
                )
            }
        }
    }
}

@Composable
fun GoogleSignInButton(
    label: String = "Sign in with Google (Cloud Sync)",
    onAuthSuccess: (name: String, email: String) -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    compact: Boolean = false,
    preCheck: (() -> Boolean)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }

    val onClickAction: () -> Unit = {
        if (preCheck == null || preCheck()) {
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { name, email ->
                    isLoading = false
                    onAuthSuccess(name, email)
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = { isLoading = false }
            )
        }
    }

    if (filled) {
        androidx.compose.material3.Button(
            onClick = onClickAction,
            enabled = !isLoading,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = com.example.ui.theme.ProGreen,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
            modifier = modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("google_signin_button")
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.5.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = label,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }
    } else {
        OutlinedButton(
            onClick = onClickAction,
            enabled = !isLoading,
            shape = RoundedCornerShape(if (compact) 24.dp else 14.dp),
            border = BorderStroke(1.5.dp, ProBlue),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = ProNavyText
            ),
            contentPadding = if (compact) {
                androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 10.dp)
            } else {
                ButtonDefaults.ContentPadding
            },
            modifier = modifier
                .let { if (compact) it else it.fillMaxWidth() }
                .height(48.dp)
                .testTag("google_signin_button")
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = ProBlue,
                    strokeWidth = 2.5.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = label,
                        tint = ProBlue,
                        modifier = Modifier.size(if (compact) 18.dp else 20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = label,
                        style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
