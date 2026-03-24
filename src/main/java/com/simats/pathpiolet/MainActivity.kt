package com.simats.pathpiolet

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.simats.pathpiolet.ui.theme.PathPioletTheme

import androidx.compose.runtime.*
import com.simats.pathpiolet.ui.AboutUsActivity
import com.simats.pathpiolet.ui.ActivityHistoryActivity
import com.simats.pathpiolet.ui.AddEventScreen
import com.simats.pathpiolet.ui.CalendarScreen
import com.simats.pathpiolet.ui.CheckEmailScreen
import com.simats.pathpiolet.ui.CollegesScreen
import com.simats.pathpiolet.ui.ContactUsActivity
import com.simats.pathpiolet.ui.EditProfileActivity
import com.simats.pathpiolet.ui.ForgotPasswordScreen
import com.simats.pathpiolet.ui.HomeScreen
import com.simats.pathpiolet.ui.LoginScreen
import com.simats.pathpiolet.ui.ProfileScreen
import com.simats.pathpiolet.ui.RoadmapScreen
import com.simats.pathpiolet.ui.SettingsActivity
import com.simats.pathpiolet.ui.SignUpScreen
import com.simats.pathpiolet.ui.SplashScreen
import kotlinx.coroutines.delay
import java.time.LocalDate
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Event(
    val id: Int = -1,
    val title: String,
    val description: String = "",
    val date: LocalDate,
    val time: String = ""
)

enum class Screen {
    Splash, Login, SignUp, ForgotPassword, VerifyOtp, SignUpVerifyOtp, ResetPassword, Home, Colleges, Roadmap, Calendar, Profile, AddEvent
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Force Light Mode globally
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = android.graphics.Color.parseColor("#F2F2F2")
        androidx.core.view.WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
        setContent {
            PathPioletTheme {
                val context = LocalContext.current
                val sessionManager = remember { com.simats.pathpiolet.utils.SessionManager(context) }
                val userId = sessionManager.getUserId()
                
                var currentScreen by remember { mutableStateOf(if (userId != -1) Screen.Home else Screen.Login) }
                
                var resetEmail by remember { mutableStateOf("") }
                var events by remember { mutableStateOf(listOf<Event>()) }
                var selectedDate by remember { mutableStateOf(LocalDate.now()) }

                val mainTabs = listOf(Screen.Home, Screen.Colleges, Screen.Roadmap, Screen.Calendar, Screen.Profile)

                
                // Add a refresh trigger to force recomposition when activity is resumed
                var refreshTrigger by remember { mutableIntStateOf(0) }
                
                // Handle external navigation (deep links)
                LaunchedEffect(intent) {
                    val navigateTo = intent.getStringExtra("navigate_to")
                    if (!navigateTo.isNullOrEmpty()) {
                        when (navigateTo) {
                            "calendar" -> currentScreen = Screen.Calendar
                            "home" -> currentScreen = Screen.Home
                        }
                        // Clear the extra so it doesn't navigate again on recomposition
                        intent.removeExtra("navigate_to")
                    }
                }

                // Show subscription screen on startup for already logged-in users
                LaunchedEffect(Unit) {
                    if (userId != -1) {
                        context.startActivity(Intent(context, SubscriptionActivity::class.java))
                    }
                }

                DisposableEffect(Unit) {
                    val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                        if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                            refreshTrigger++
                        }
                    }
                    val lifecycle = (context as androidx.activity.ComponentActivity).lifecycle
                    lifecycle.addObserver(observer)
                    onDispose {
                        lifecycle.removeObserver(observer)
                    }
                }

                val showBottomBar = currentScreen in mainTabs

                // Handle system back button
                androidx.activity.compose.BackHandler(enabled = currentScreen != Screen.Home && currentScreen != Screen.Login) {
                    when (currentScreen) {
                        Screen.Colleges, Screen.Roadmap, Screen.Calendar, Screen.Profile -> currentScreen = Screen.Home
                        Screen.AddEvent -> currentScreen = Screen.Calendar
                        Screen.VerifyOtp -> currentScreen = Screen.ForgotPassword
                        Screen.SignUpVerifyOtp -> currentScreen = Screen.SignUp
                        Screen.ForgotPassword -> currentScreen = Screen.Login
                        Screen.SignUp -> currentScreen = Screen.Login
                        Screen.ResetPassword -> currentScreen = Screen.Login
                        else -> {
                            // Default behavior or finish activity if at root
                        }
                    }
                }





                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .navigationBarsPadding(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    color = Color(0xFF1E3A8A), // Deep Blue
                                    shadowElevation = 8.dp
                                ) {
                                    NavigationBar(
                                        modifier = Modifier.height(64.dp),
                                        containerColor = Color.Transparent,
                                        tonalElevation = 0.dp
                                    ) {
                                        val activeColor = Color.White
                                        val inactiveColor = Color.White.copy(alpha = 0.6f)

                                        NavigationBarItem(
                                            selected = currentScreen == Screen.Home,
                                            onClick = { currentScreen = Screen.Home },
                                            icon = { 
                                                Icon(
                                                    Icons.Default.Home, 
                                                    contentDescription = "Home",
                                                    modifier = Modifier.size(24.dp)
                                                ) 
                                            },
                                            label = { Text("Home", fontSize = 11.sp) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = activeColor,
                                                selectedTextColor = activeColor,
                                                unselectedIconColor = inactiveColor,
                                                unselectedTextColor = inactiveColor,
                                                indicatorColor = Color.White.copy(alpha = 0.2f)
                                            )
                                        )
                                        NavigationBarItem(
                                            selected = currentScreen == Screen.Colleges,
                                            onClick = { currentScreen = Screen.Colleges },
                                            icon = { 
                                                Icon(
                                                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_school),
                                                    contentDescription = "Colleges",
                                                    modifier = Modifier.size(24.dp)
                                                ) 
                                            },
                                            label = { Text("Colleges", fontSize = 11.sp) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = activeColor,
                                                selectedTextColor = activeColor,
                                                unselectedIconColor = inactiveColor,
                                                unselectedTextColor = inactiveColor,
                                                indicatorColor = Color.White.copy(alpha = 0.2f)
                                            )
                                        )
                                        NavigationBarItem(
                                            selected = currentScreen == Screen.Roadmap,
                                            onClick = { currentScreen = Screen.Roadmap },
                                            icon = { 
                                                Icon(
                                                    Icons.Outlined.Place, 
                                                    contentDescription = "Roadmap",
                                                    modifier = Modifier.size(22.dp)
                                                ) 
                                            },
                                            label = { Text("Roadmap", fontSize = 11.sp) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = activeColor,
                                                selectedTextColor = activeColor,
                                                unselectedIconColor = inactiveColor,
                                                unselectedTextColor = inactiveColor,
                                                indicatorColor = Color.White.copy(alpha = 0.2f)
                                            )
                                        )
                                        NavigationBarItem(
                                            selected = currentScreen == Screen.Calendar,
                                            onClick = { currentScreen = Screen.Calendar },
                                            icon = {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (currentScreen == Screen.Calendar) activeColor.copy(alpha = 0.2f) else inactiveColor.copy(alpha = 0.1f),
                                                    modifier = Modifier.size(24.dp),
                                                    border = androidx.compose.foundation.BorderStroke(1.5.dp, if (currentScreen == Screen.Calendar) activeColor else inactiveColor)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            LocalDate.now().dayOfMonth.toString(),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = if (currentScreen == Screen.Calendar) activeColor else inactiveColor
                                                        )
                                                    }
                                                }
                                            },
                                            label = { Text("Calendar", fontSize = 11.sp) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedTextColor = activeColor,
                                                unselectedTextColor = inactiveColor,
                                                indicatorColor = Color.Transparent
                                            )
                                        )
                                        NavigationBarItem(
                                            selected = currentScreen == Screen.Profile,
                                            onClick = { currentScreen = Screen.Profile },
                                            icon = { 
                                                Icon(
                                                    Icons.Outlined.Person, 
                                                    contentDescription = "Profile",
                                                    modifier = Modifier.size(24.dp)
                                                ) 
                                            },
                                            label = { Text("Profile", fontSize = 11.sp) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = activeColor,
                                                selectedTextColor = activeColor,
                                                unselectedIconColor = inactiveColor,
                                                unselectedTextColor = inactiveColor,
                                                indicatorColor = Color.White.copy(alpha = 0.2f)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = innerPadding.calculateStartPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                                end = innerPadding.calculateEndPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                                bottom = innerPadding.calculateBottomPadding()
                                // top = 0 — allows content backgrounds to flow behind status bar / camera
                            ),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        when (currentScreen) {
                            Screen.Splash -> SplashScreen()

                            Screen.Login -> LoginScreen(
                                onSignUpClick = { currentScreen = Screen.SignUp },
                                onForgotPasswordClick = { currentScreen = Screen.ForgotPassword },
                                onLoginSuccess = { 
                                    currentScreen = Screen.Home
                                    context.startActivity(Intent(context, SubscriptionActivity::class.java))
                                }
                            )
                            Screen.SignUp -> SignUpScreen(
                                onLoginClick = { currentScreen = Screen.Login },
                                onSignUpSuccess = { email ->
                                    resetEmail = email 
                                    currentScreen = Screen.SignUpVerifyOtp
                                }
                            )
                            Screen.ForgotPassword -> com.simats.pathpiolet.ui.ForgotPasswordScreen(
                                onBackToLogin = { currentScreen = Screen.Login },
                                onOtpSent = { email ->
                                    resetEmail = email
                                    currentScreen = Screen.VerifyOtp
                                }
                            )
                            Screen.VerifyOtp -> com.simats.pathpiolet.ui.VerifyOtpScreen(
                                email = resetEmail,
                                isFromSignUp = false,
                                onBack = { currentScreen = Screen.ForgotPassword },
                                onOtpVerified = { currentScreen = Screen.ResetPassword }
                            )
                            Screen.SignUpVerifyOtp -> com.simats.pathpiolet.ui.VerifyOtpScreen(
                                email = resetEmail,
                                isFromSignUp = true,
                                onBack = { currentScreen = Screen.SignUp },
                                onOtpVerified = {},
                                onSignUpSuccess = { 
                                    currentScreen = Screen.Home 
                                    context.startActivity(Intent(context, SubscriptionActivity::class.java))
                                }
                            )
                            Screen.ResetPassword -> com.simats.pathpiolet.ui.ResetPasswordScreen(
                                email = resetEmail,
                                onPasswordReset = { currentScreen = Screen.Login }
                            )
                            Screen.Home -> HomeScreen(
                                modifier = Modifier
                            )
                            Screen.Colleges -> CollegesScreen(onBack = { currentScreen = Screen.Home })
                            Screen.Roadmap -> RoadmapScreen(onBack = { currentScreen = Screen.Home })
                            Screen.Profile -> ProfileScreen(
                                refreshTrigger = refreshTrigger,
                                onLogout = {
                                    sessionManager.clearSession()
                                    currentScreen = Screen.Login
                                }
                            )
                            Screen.Calendar -> com.simats.pathpiolet.ui.CalendarScreen(
                                events = events,
                                userId = userId,
                                onBack = { currentScreen = Screen.Home },
                                onAddEventClick = { date ->
                                    selectedDate = date
                                     currentScreen = Screen.AddEvent
                                },
                                onEventsUpdated = { updatedEvents ->
                                    events = updatedEvents
                                }
                            )
                            Screen.AddEvent -> com.simats.pathpiolet.ui.AddEventScreen(
                                selectedDate = selectedDate,
                                userId = userId,
                                onBack = { currentScreen = Screen.Calendar },
                                onSaveSuccess = { 
                                    currentScreen = Screen.Calendar
                                }
                            )
                            else -> {}
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PathPioletTheme {
        Greeting("Android")
    }
}