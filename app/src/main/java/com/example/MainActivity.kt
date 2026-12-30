package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.FirestoreVillageRepository
import com.example.data.local.LocalReadingPrefs
import com.example.ui.WartaDesaApp
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.signOutUser
import com.example.ui.theme.WartaDesaTheme
import com.example.ui.viewmodel.PortalViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            WartaDesaTheme {
                val auth = remember { Firebase.auth }
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                val credentialManager = remember(context) { CredentialManager.create(context) }
                val localPrefs = remember(context) { LocalReadingPrefs(context) }

                var currentUser by remember { mutableStateOf(auth.currentUser) }
                var isAuthLoading by remember { mutableStateOf(false) }
                var authError by remember { mutableStateOf<String?>(null) }

                DisposableEffect(auth) {
                    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                        currentUser = firebaseAuth.currentUser
                    }
                    auth.addAuthStateListener(listener)
                    onDispose { auth.removeAuthStateListener(listener) }
                }

                val user = currentUser
                val sessionKey = user?.uid ?: "guest"

                key(sessionKey) {
                    val portalViewModel: PortalViewModel = viewModel(
                        key = sessionKey,
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY]) {
                                    "APPLICATION_KEY missing from CreationExtras"
                                }
                                val databaseId = app.getString(R.string.firestore_database_id)
                                val db = FirebaseFirestore.getInstance(databaseId)
                                val repository = FirestoreVillageRepository(db, auth)
                                PortalViewModel(
                                    repository = repository,
                                    currentUserId = user?.uid,
                                    currentUserEmail = user?.email,
                                    currentUserDisplayName = user?.displayName,
                                    currentUserPhotoUrl = user?.photoUrl?.toString(),
                                    localPrefs = localPrefs
                                )
                            }
                        }
                    )
                    WartaDesaApp(
                        viewModel = portalViewModel,
                        isAuthLoading = isAuthLoading,
                        authError = authError,
                        onAdminSignIn = {
                            authError = null
                            isAuthLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = {
                                    isAuthLoading = false
                                    authError = null
                                    currentUser = auth.currentUser
                                },
                                onAuthError = { msg ->
                                    isAuthLoading = false
                                    authError = msg
                                },
                                onAuthCancelled = {
                                    isAuthLoading = false
                                }
                            )
                        },
                        onSignOut = {
                            authError = null
                            signOutUser(
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = { currentUser = null }
                            )
                        }
                    )
                }
            }
        }
    }
}
