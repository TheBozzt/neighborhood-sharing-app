package com.neighborhoodsharing.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.neighborhoodsharing.app.ui.auth.LoginScreen
import com.neighborhoodsharing.app.ui.auth.RegisterScreen
import com.neighborhoodsharing.app.ui.home.HomeScreen
import com.neighborhoodsharing.app.ui.theme.NeighborhoodSharingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NeighborhoodSharingTheme {
                NeighborhoodSharingApp()
            }
        }
    }
}

private enum class AuthScreen { LOGIN, REGISTER }

@PreviewScreenSizes
@Composable
fun NeighborhoodSharingApp() {
    var isLoggedIn by rememberSaveable { mutableStateOf(false) }
    var authScreen by rememberSaveable { mutableStateOf(AuthScreen.LOGIN) }

    if (!isLoggedIn) {
        when (authScreen) {
            AuthScreen.LOGIN -> LoginScreen(
                onLoginClick = { _, _ ->
                    // Wywołanie POST /api/auth/login i zapis tokenu JWT
                    isLoggedIn = true
                },
                onGoToRegister = { authScreen = AuthScreen.REGISTER },
                onSkipLogin = { isLoggedIn = true },
            )

            AuthScreen.REGISTER -> RegisterScreen(
                onRegisterClick = { _, _, _, _, _ ->
                    // Wywołanie POST /api/auth/register i zapis tokenu JWT
                    isLoggedIn = true
                },
                onGoToLogin = { authScreen = AuthScreen.LOGIN },
            )
        }
        return
    }

    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.CATALOG) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            imageVector = it.icon,
                            contentDescription = it.label,
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it },
                )
            }
        },
    ) {
        when (currentDestination) {
            AppDestinations.CATALOG -> HomeScreen()
            AppDestinations.RENTALS -> PlaceholderScreen(title = "Wypożyczenia")
            AppDestinations.PROFILE -> PlaceholderScreen(
                title = "Profil",
                onLogoutClick = {
                    authScreen = AuthScreen.LOGIN
                    isLoggedIn = false
                },
            )
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    CATALOG("Katalog", Icons.Default.Home),
    RENTALS("Wypożyczenia", Icons.Default.DateRange),
    PROFILE("Profil", Icons.Default.Person),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceholderScreen(
    title: String,
    modifier: Modifier = Modifier,
    onLogoutClick: (() -> Unit)? = null,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(title) })
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Ekran „$title” — w przygotowaniu",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (onLogoutClick != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(onClick = onLogoutClick) {
                        Text("Wyloguj się")
                    }
                }
            }
        }
    }
}