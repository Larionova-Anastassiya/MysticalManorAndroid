package com.anastassiya.mysticalmanor

import android.os.Bundle
import android.os.Build
import android.Manifest

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.PasswordVisualTransformation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.work.*

import com.anastassiya.mysticalmanor.data.local.ManorDatabase
import com.anastassiya.mysticalmanor.data.repository.*
import com.anastassiya.mysticalmanor.ui.theme.*
import com.anastassiya.mysticalmanor.viewmodel.ManorViewModel

import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.CancellationException

import java.util.concurrent.TimeUnit


class MainActivity : ComponentActivity() {

    // Notification permission
    private val permission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Firebase authentication
        val auth = FirebaseApp.initializeApp(this)?.let {
            FirebaseAuth.getInstance()
        }

        // Shared creature cache
        val cache = ManorDatabase.getDatabase(this)
        val repository = BestiaryRepository(cache)

        // Notifications
        ManorNotifications.channel(this)

        // Background bestiary refresh
        val work = PeriodicWorkRequestBuilder<BestiaryWorker>(
            12,
            TimeUnit.HOURS
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork(
                "bestiary-refresh",
                ExistingPeriodicWorkPolicy.KEEP,
                work
            )

        setContent {

            var user by remember {
                mutableStateOf(auth?.currentUser)
            }

            var account by remember {
                mutableStateOf(user == null)
            }

            // Observe authentication changes
            DisposableEffect(auth) {

                val listener = FirebaseAuth.AuthStateListener {
                    user = it.currentUser
                }

                auth?.addAuthStateListener(listener)

                onDispose {
                    auth?.removeAuthStateListener(listener)
                }
            }

            // Separate data for each account
            val uid = user?.uid ?: "guest"

            val db = remember(uid) {
                if (uid == "guest") {
                    cache
                } else {
                    ManorDatabase.accountDatabase(
                        applicationContext,
                        uid
                    )
                }
            }

            val journal = remember(db) {
                JournalRepository(db)
            }

            // Account-specific game ViewModel
            val vm: ManorViewModel = viewModel(
                key = "game-$uid",
                factory = remember(uid) {
                    object : ViewModelProvider.Factory {

                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(
                            modelClass: Class<T>
                        ): T {

                            return ManorViewModel(
                                repository,

                                if (uid == "guest") {
                                    null
                                } else {
                                    journal
                                },

                                { message ->
                                    ManorNotifications.send(
                                        applicationContext,
                                        message
                                    )
                                },

                                if (uid == "guest") {
                                    null
                                } else {
                                    getSharedPreferences(
                                        "hero_$uid",
                                        MODE_PRIVATE
                                    )
                                }
                            ) as T
                        }
                    }
                }
            )

            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = ManorGold,
                    background = ManorPurple,
                    surface = ManorSurface
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {

                    if (account) {

                        AccountScreen(
                            auth = auth,
                            email = user?.email,

                            // Enter the game
                            onEnter = {
                                user = auth?.currentUser
                                account = false
                            },

                            // Sign out and return to authentication
                            onLogout = {
                                auth?.signOut()
                                user = null
                                account = true
                            },

                            onNotifications = {
                                if (Build.VERSION.SDK_INT >= 33) {
                                    permission.launch(
                                        Manifest.permission.POST_NOTIFICATIONS
                                    )
                                }
                            }
                        )

                    } else {

                        key(uid) {
                            ManorApp(
                                journal,
                                vm,
                                repository,
                                uid != "guest",
                                {
                                    account = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun AccountScreen(
    auth: FirebaseAuth?,
    email: String?,
    onEnter: () -> Unit,
    onLogout: () -> Unit,
    onNotifications: () -> Unit
) {
    var address by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var message by remember {
        mutableStateOf("")
    }

    var busy by remember {
        mutableStateOf(false)
    }

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    // Registration and sign-in
    fun submit(register: Boolean) {

        if (busy) return

        if (auth == null) {
            message = "Firebase is not configured. Guest mode is available."
            return
        }

        val validEmail = android.util.Patterns.EMAIL_ADDRESS
            .matcher(address.trim())
            .matches()

        if (!validEmail || password.length < 6) {
            message = "Enter a valid email and at least six password characters."
            return
        }

        message = ""
        busy = true

        scope.launch {
            try {

                if (register) {
                    auth.createUserWithEmailAndPassword(
                        address.trim(),
                        password
                    ).await()
                } else {
                    auth.signInWithEmailAndPassword(
                        address.trim(),
                        password
                    ).await()
                }

                password = ""
                onEnter()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                message = e.localizedMessage
                    ?: "Authentication failed."

            } finally {
                busy = false
            }
        }
    }

    // Logout confirmation
    if (showLogoutDialog) {

        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },

            title = {
                Text(
                    text = "Leaving the Manor?",
                    color = ManorGold
                )
            },

            text = {
                Text(
                    "You can sign in again or continue " +
                            "your adventure with another account."
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        address = ""
                        password = ""
                        message = ""
                        onLogout()
                    }
                ) {
                    Text(
                        text = "Sign Out",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text("Stay in the Manor")
                }
            },

            containerColor = ManorSurface
        )
    }

    // Account screen
    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        MagicalParticles()

        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),

            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            PaintingWorld("starry", busy)

            ManorTitle(
                "Mystical Manor",
                "The Living Paintings · Explorer account"
            )

            if (email != null) {

                // Authenticated account
                var remote by remember(email) {
                    mutableStateOf("Checking account…")
                }

                LaunchedEffect(email) {
                    try {

                        auth?.currentUser?.reload()?.await()

                        remote = auth?.currentUser?.email
                            ?: email

                    } catch (e: CancellationException) {
                        throw e

                    } catch (e: Exception) {
                        remote = "$email (saved session; offline)"
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = ManorSurface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "✦ Authenticated Explorer",
                            color = ManorGold,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(remote)

                        Text(
                            "Your personal adventure account.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                ManorButton(
                    "RETURN TO MANOR",
                    onClick = onEnter
                )

                OutlinedButton(
                    onClick = {
                        showLogoutDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor =
                            MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Sign Out / Switch Account")
                }

            } else {

                // Sign-in and registration form
                OutlinedTextField(
                    value = address,
                    onValueChange = {
                        address = it
                        message = ""
                    },
                    label = {
                        Text("Email")
                    },
                    singleLine = true,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        message = ""
                    },
                    label = {
                        Text("Password")
                    },
                    visualTransformation =
                        PasswordVisualTransformation(),
                    singleLine = true,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                )

                ManorButton(
                    "SIGN IN",
                    enabled = !busy
                ) {
                    submit(false)
                }

                ManorButton(
                    "CREATE ACCOUNT",
                    enabled = !busy
                ) {
                    submit(true)
                }

                OutlinedButton(
                    onClick = onEnter,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Explore as guest")
                }
            }

            // Loading feedback
            if (busy) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Opening the gates of the manor...",
                    color = ManorGold
                )
            }

            // Error feedback
            if (message.isNotBlank()) {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            TextButton(
                onClick = onNotifications,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enable adventure notifications")
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}