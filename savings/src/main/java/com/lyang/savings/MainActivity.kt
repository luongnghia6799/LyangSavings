package com.lyang.savings

import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import com.lyang.savings.ui.viewmodel.MainViewModel
import com.lyang.savings.ui.screens.onboarding.OnboardingScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lyang.savings.ui.components.CustomBottomNavigation
import com.lyang.savings.ui.screens.accounts.AllAccountsScreen
import com.lyang.savings.ui.screens.addedit.AddEditAccountScreen
import com.lyang.savings.ui.screens.addedit.AddEditAccountViewModel
import com.lyang.savings.ui.screens.addedit.AddEditEvent
import com.lyang.savings.ui.screens.banklist.BankListScreen
import com.lyang.savings.ui.screens.dashboard.DashboardScreen
import com.lyang.savings.ui.screens.goals.GoalsScreen
import com.lyang.savings.ui.screens.profile.MeScreen
import com.lyang.savings.ui.screens.auth.LoginScreen
import com.lyang.savings.ui.screens.auth.AppLockScreen
import com.lyang.savings.ui.screens.splash.PreloadScreen
import androidx.compose.runtime.saveable.rememberSaveable
import com.lyang.savings.utils.BiometricPromptManager
import com.lyang.savings.ui.theme.LyangSavingsTheme
import com.lyang.savings.ui.theme.appBackgroundBrush
import dagger.hilt.android.AndroidEntryPoint
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.os.Build

import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.runtime.DisposableEffect
import com.lyang.savings.ui.screens.profile.ProfileViewModel
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    @OptIn(ExperimentalFoundationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
        )

        setContent {
            val viewModel: MainViewModel = hiltViewModel()
            val themeMode by viewModel.themeMode.collectAsState()
            val fontFamily by viewModel.fontFamily.collectAsState()
            val useBiometrics by viewModel.useBiometrics.collectAsState()
            var showPreload by rememberSaveable { androidx.compose.runtime.mutableStateOf(true) }

            // Notification Permission Request (after preload finishes)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { }
                
                LaunchedEffect(showPreload) {
                    if (!showPreload) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            LyangSavingsTheme(themeMode = themeMode, fontFamily = fontFamily) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val mainRoutes = listOf("dashboard", "goals", "all_accounts", "profile")
                val showBottomBar = (currentRoute in mainRoutes) || (currentRoute == "main")

                val biometricManager = remember { BiometricPromptManager(this) }
                
                val isAppLocked = remember { androidx.compose.runtime.mutableStateOf(value = false) }
                val pendingUpdate = remember { androidx.compose.runtime.mutableStateOf<com.lyang.savings.utils.UpdateInfo?>(null) }

                // Handle cold start & automatic SHA-256 update check
                LaunchedEffect(Unit) {
                    val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                    if (user != null) {
                        isAppLocked.value = true
                    }
                    com.lyang.savings.utils.GitHubUpdateChecker
                        .checkForUpdate(this@MainActivity)
                        .onSuccess { info ->
                            if (info.hasUpdate && !com.lyang.savings.utils.GitHubUpdateChecker.isUpdateDismissed(this@MainActivity, info)) {
                                pendingUpdate.value = info
                            }
                        }
                }

                // Handle app resume from background
                val currentUseBiometrics by androidx.compose.runtime.rememberUpdatedState(useBiometrics)
                val processLifecycleOwner = ProcessLifecycleOwner.get()
                DisposableEffect(processLifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_START) {
                            val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                            if (user != null && currentUseBiometrics) {
                                isAppLocked.value = true
                            }
                        }
                    }
                    processLifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        processLifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                val startDest = remember {
                    if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser != null) "main" else "login"
                }

                // Handle deep link from Home Screen Widget (e.g., Quick Add '+' button)
                val widgetRoute = remember {
                    intent?.getStringExtra(com.lyang.savings.widget.SavingsSummaryWidget.EXTRA_OPEN_ROUTE)
                }
                var handledWidgetRoute by remember { androidx.compose.runtime.mutableStateOf(false) }
                LaunchedEffect(showPreload, isAppLocked.value, widgetRoute) {
                    if (!showPreload && !isAppLocked.value && !handledWidgetRoute && !widgetRoute.isNullOrBlank()) {
                        if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser != null) {
                            handledWidgetRoute = true
                            intent?.removeExtra(com.lyang.savings.widget.SavingsSummaryWidget.EXTRA_OPEN_ROUTE)
                            navController.navigate(widgetRoute)
                        }
                    }
                }

                // Pager State for swiping between tabs
                val pagerState = rememberPagerState { 4 }
                val scope = rememberCoroutineScope()

                // Sync NavController with Pager when swiping
                LaunchedEffect(pagerState.currentPage) {
                    // Just stay on "main" and update state if needed
                }

                val contentScale by animateFloatAsState(
                    targetValue = if (isAppLocked.value) 0.93f else 1f,
                    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                    label = "unlockContentScale"
                )
                val contentAlpha by animateFloatAsState(
                    targetValue = if (isAppLocked.value) 0.3f else 1f,
                    animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                    label = "unlockContentAlpha"
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(appBackgroundBrush())
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = contentScale
                                scaleY = contentScale
                                alpha = contentAlpha
                            },
                        color = androidx.compose.ui.graphics.Color.Transparent,
                    ) {
                        NavHost(
                            navController = navController, 
                            startDestination = startDest,
                            enterTransition = { fadeIn(tween(240, easing = FastOutSlowInEasing)) + slideInHorizontally(initialOffsetX = { it / 12 }, animationSpec = tween(240, easing = FastOutSlowInEasing)) },
                            exitTransition = { fadeOut(tween(200, easing = FastOutSlowInEasing)) },
                            popEnterTransition = { fadeIn(tween(240, easing = FastOutSlowInEasing)) },
                            popExitTransition = { fadeOut(tween(220, easing = FastOutSlowInEasing)) + slideOutHorizontally(targetOffsetX = { it / 12 }, animationSpec = tween(220, easing = FastOutSlowInEasing)) }
                        ) {
                            composable("main") {
                                HorizontalPager(
                                    state = pagerState,
                                    beyondBoundsPageCount = 0,
                                    modifier = Modifier.fillMaxSize(),
                                    userScrollEnabled = true
                                ) { page ->
                                    when (page) {
                                        0 -> DashboardScreen(
                                            onSeeAllClick = { 
                                                scope.launch {
                                                    pagerState.animateScrollToPage(
                                                        page = 2,
                                                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                                                    )
                                                }
                                            },
                                            onGoalsClick = {
                                                scope.launch {
                                                    pagerState.animateScrollToPage(
                                                        page = 1,
                                                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                                                    )
                                                }
                                            },
                                            onAddAccountClick = { navController.navigate("add_edit?accountId=-1") },
                                            onAccountClick = { id -> navController.navigate("add_edit?accountId=$id") }
                                        )
                                        1 -> GoalsScreen()
                                        2 -> AllAccountsScreen(
                                            onAccountClick = { id -> navController.navigate("add_edit?accountId=$id") }
                                        )
                                        3 -> MeScreen(
                                            onLoginClick = { navController.navigate("login") }
                                        )
                                    }
                                }
                            }
                            
                            composable(
                                "add_edit?accountId={accountId}",
                                arguments = listOf(
                                    androidx.navigation.navArgument("accountId") {
                                        type = androidx.navigation.NavType.StringType
                                        defaultValue = "-1"
                                    }
                                )
                            ) { backStackEntry ->
                                val viewModel: AddEditAccountViewModel = hiltViewModel(backStackEntry)
                                val savedStateHandle = backStackEntry.savedStateHandle
                                val selectedBankId = savedStateHandle.get<Long>("selectedBankId")
                                val selectedBankName = savedStateHandle.get<String>("selectedBankName")
                                val selectedBankLogo = savedStateHandle.get<String>("selectedBankLogo")
                                
                                LaunchedEffect(selectedBankId) {
                                    if ((selectedBankId != null) && (selectedBankName != null)) {
                                        viewModel.onEvent(
                                            AddEditEvent.BankSelected(
                                                selectedBankId,
                                                selectedBankName,
                                                selectedBankLogo,
                                            ),
                                        )
                                        savedStateHandle.remove<Long>("selectedBankId")
                                    }
                                }
                                
                                AddEditAccountScreen(
                                    viewModel = viewModel,
                                    onBackClick = { navController.popBackStack() },
                                ) {
                                    navController.navigate("bank_list")
                                }
                            }
                            composable("bank_list") {
                                BankListScreen(
                                    onBackClick = { navController.popBackStack() },
                                ) { bank ->
                                    navController.previousBackStackEntry?.savedStateHandle?.set("selectedBankId", bank.id)
                                    navController.previousBackStackEntry?.savedStateHandle?.set("selectedBankName", bank.shortName)
                                    navController.previousBackStackEntry?.savedStateHandle?.set("selectedBankLogo", bank.logoUrl)
                                    navController.popBackStack()
                                }
                            }
                            composable("login") {
                                LoginScreen(
                                    onBack = { navController.popBackStack() },
                                    onLoginSuccess = { 
                                        navController.navigate("main") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    }
                                )
                            }
                        }
                    }

                    if (showBottomBar) {
                        Box(modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)) {
                            CustomBottomNavigation(
                                currentRoute = if (currentRoute == "main") mainRoutes[pagerState.targetPage] else currentRoute,
                                onNavigate = { route ->
                                    val index = mainRoutes.indexOf(route)
                                    if (index >= 0 && index != pagerState.currentPage) {
                                        scope.launch {
                                            pagerState.animateScrollToPage(
                                                page = index,
                                                animationSpec = tween(260, easing = FastOutSlowInEasing)
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                    
                    AnimatedVisibility(
                        visible = isAppLocked.value && !showPreload,
                        enter = fadeIn(tween(220)),
                        exit = fadeOut(tween(360, easing = FastOutSlowInEasing)) +
                            scaleOut(targetScale = 1.12f, animationSpec = tween(360, easing = FastOutSlowInEasing))
                    ) {
                        AppLockScreen(
                            biometricManager = biometricManager,
                            onUnlockSuccess = {
                                isAppLocked.value = false
                            },
                            onLogoutClick = {
                                isAppLocked.value = false
                                com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
                                navController.navigate("login") {
                                    popUpTo(0)
                                }
                            }
                        )
                    }
                    val updateToShow = pendingUpdate.value
                    if (!showPreload && !isAppLocked.value && updateToShow != null) {
                        com.lyang.savings.ui.components.AutoUpdateDialog(
                            updateInfo = updateToShow,
                            onDismiss = { pendingUpdate.value = null },
                            onSkipRelease = {
                                com.lyang.savings.utils.GitHubUpdateChecker.dismissUpdate(this@MainActivity, updateToShow)
                                pendingUpdate.value = null
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = showPreload,
                        enter = EnterTransition.None,
                        exit = fadeOut(tween(340, easing = FastOutSlowInEasing)) +
                            scaleOut(targetScale = 1.04f, animationSpec = tween(340, easing = FastOutSlowInEasing))
                    ) {
                        PreloadScreen(
                            onFinished = { showPreload = false }
                        )
                    }
                }
            }
        }
    }
}
