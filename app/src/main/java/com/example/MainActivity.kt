package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.People
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.i18n.LocalAppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.stringsFor
import com.example.data.local.JardinDatabase
import com.example.data.preferences.OwnerPreferences
import com.example.data.repository.JardinRepository
import com.example.ui.components.ForestSidebarContent
import com.example.ui.components.LanguageSwitchPill
import com.example.ui.screens.AppointmentsScreen
import com.example.ui.screens.BackupScreen
import com.example.ui.screens.CustomerProfileScreen
import com.example.ui.screens.CustomersScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GardensScreen
import com.example.ui.screens.InterventionsScreen
import com.example.ui.screens.OwnerGateScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestSidebar
import com.example.ui.theme.JardinProTheme
import com.example.ui.theme.MintSoft
import com.example.ui.viewmodel.JardinRoute
import com.example.ui.viewmodel.JardinViewModel
import com.example.ui.viewmodel.UiMessage
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = JardinDatabase.getInstance(applicationContext)
        val prefs = OwnerPreferences(applicationContext)
        val repository = JardinRepository(applicationContext, db.dao(), prefs)

        setContent {
            val vm: JardinViewModel = viewModel(factory = JardinViewModel.Factory(repository))
            JardinProApp(vm)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JardinProApp(vm: JardinViewModel) {
    val data by vm.dataState.collectAsStateWithLifecycle()
    val isUnlocked by vm.isUnlocked.collectAsStateWithLifecycle()
    val currentRoute by vm.currentRoute.collectAsStateWithLifecycle()
    val selectedCustomerId by vm.selectedCustomerId.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()

    val openCustomerSignal by vm.openCustomerFormSignal.collectAsStateWithLifecycle()
    val openInterventionSignal by vm.openInterventionFormSignal.collectAsStateWithLifecycle()
    val openAppointmentSignal by vm.openAppointmentFormSignal.collectAsStateWithLifecycle()

    val language = data.settings.language
    val strings = stringsFor(language)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.messages.collect { msg ->
            when (msg) {
                is UiMessage.Success -> snackbarHostState.showSnackbar(msg.text)
                is UiMessage.Error -> snackbarHostState.showSnackbar(msg.text)
            }
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalAppStrings provides strings,
    ) {
        JardinProTheme(isArabic = language.isRtl) {
            if (!data.isReady) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ForestDeep),
                ) {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else if (!isUnlocked) {
                OwnerGateScreen(
                    settings = data.settings,
                    onLanguageChange = vm::setLanguage,
                    onSetupPin = vm::setupOwnerPin,
                    onUnlock = vm::unlockOwner,
                )
            } else {
                BackHandler(enabled = currentRoute != JardinRoute.DASHBOARD) {
                    vm.navigateBack()
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isExpanded = maxWidth >= 840.dp
                    val drawerState = rememberDrawerState(DrawerValue.Closed)
                    val scope = rememberCoroutineScope()

                    val bottomItems = remember(strings) {
                        listOf(
                            Triple(JardinRoute.DASHBOARD, strings.navDashboard, Icons.Rounded.Dashboard to Icons.Outlined.Dashboard),
                            Triple(JardinRoute.CUSTOMERS, strings.navCustomers, Icons.Rounded.People to Icons.Outlined.People),
                            Triple(JardinRoute.GARDENS, strings.navGardens, Icons.Rounded.Eco to Icons.Outlined.Eco),
                            Triple(JardinRoute.INTERVENTIONS, strings.navInterventions, Icons.Rounded.Engineering to Icons.Outlined.Engineering),
                            Triple(JardinRoute.APPOINTMENTS, strings.navAppointments, Icons.Rounded.CalendarMonth to Icons.Outlined.CalendarMonth),
                        )
                    }

                    val mainContent: @Composable () -> Unit = {
                        Scaffold(
                            snackbarHost = {
                                SnackbarHost(hostState = snackbarHostState) { snackData ->
                                    Snackbar(
                                        snackbarData = snackData,
                                        containerColor = ForestDeep,
                                        contentColor = Color.White,
                                    )
                                }
                            },
                            topBar = {
                                TopAppBar(
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    navigationIcon = {
                                        if (!isExpanded) {
                                            IconButton(
                                                onClick = { scope.launch { drawerState.open() } },
                                                modifier = Modifier.testTag("open_drawer_button"),
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Menu,
                                                    contentDescription = strings.navMore,
                                                )
                                            }
                                        }
                                    },
                                    title = {
                                        Text(
                                            text = when (currentRoute) {
                                                JardinRoute.DASHBOARD -> data.settings.businessName
                                                JardinRoute.CUSTOMERS -> strings.customersTitle
                                                JardinRoute.CUSTOMER_PROFILE -> strings.viewProfile
                                                JardinRoute.GARDENS -> strings.gardensTitle
                                                JardinRoute.INTERVENTIONS -> strings.interventionsTitle
                                                JardinRoute.APPOINTMENTS -> strings.appointmentsTitle
                                                JardinRoute.BACKUP -> strings.backupTitle
                                                JardinRoute.SETTINGS -> strings.settingsTitle
                                            },
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    actions = {
                                        LanguageSwitchPill(
                                            onSelect = vm::setLanguage,
                                            modifier = Modifier.padding(end = 10.dp),
                                        )
                                    },
                                )
                            },
                            bottomBar = {
                                if (!isExpanded) {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        tonalElevation = 2.dp,
                                    ) {
                                        bottomItems.forEach { (route, label, icons) ->
                                            val selected = currentRoute == route ||
                                                (route == JardinRoute.CUSTOMERS && currentRoute == JardinRoute.CUSTOMER_PROFILE)
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { vm.navigateTo(route) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) icons.first else icons.second,
                                                        contentDescription = label,
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = label,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = ForestDeep,
                                                    selectedTextColor = ForestDeep,
                                                    indicatorColor = MintSoft,
                                                ),
                                                modifier = Modifier.testTag("nav_${route.name.lowercase()}"),
                                            )
                                        }
                                    }
                                }
                            },
                        ) { innerPadding ->
                            Box(
                                contentAlignment = Alignment.TopCenter,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 920.dp),
                                ) {
                                    when (currentRoute) {
                                        JardinRoute.DASHBOARD -> DashboardScreen(
                                            data = data,
                                            onNavigate = vm::navigateTo,
                                            onOpenCustomer = vm::openCustomerProfile,
                                            onQuickAddCustomer = vm::quickCreateCustomer,
                                            onQuickAddIntervention = vm::quickCreateIntervention,
                                            onQuickAddAppointment = vm::quickCreateAppointment,
                                            onLoadExamples = vm::loadTunisianExamples,
                                            onSuccessMessage = vm::notifySuccess,
                                            onErrorMessage = vm::notifyError,
                                        )

                                        JardinRoute.CUSTOMERS -> CustomersScreen(
                                            data = data,
                                            openCreateSignal = openCustomerSignal,
                                            onOpenProfile = vm::openCustomerProfile,
                                            onSaveCustomer = vm::saveCustomer,
                                            onDeleteCustomer = { vm.deleteCustomer(it, false) },
                                            onLoadExamples = vm::loadTunisianExamples,
                                            onFeedbackError = vm::notifyError,
                                        )

                                        JardinRoute.CUSTOMER_PROFILE -> {
                                            val customer = selectedCustomerId?.let { data.customerById(it) }
                                            if (customer != null) {
                                                CustomerProfileScreen(
                                                    customer = customer,
                                                    data = data,
                                                    onBack = vm::navigateBack,
                                                    onSaveCustomer = vm::saveCustomer,
                                                    onDeleteCustomer = { vm.deleteCustomer(it, true) },
                                                    onAddPhotos = { id, stage, uris ->
                                                        vm.addGardenPhotos(id, null, stage, "", uris)
                                                    },
                                                    onDownloadPhoto = vm::downloadSinglePhoto,
                                                    onDeletePhoto = vm::deletePhoto,
                                                    onFeedbackError = vm::notifyError,
                                                )
                                            } else {
                                                vm.navigateTo(JardinRoute.CUSTOMERS)
                                            }
                                        }

                                        JardinRoute.GARDENS -> GardensScreen(
                                            data = data,
                                            onSaveGardenEntry = vm::saveGardenEntry,
                                            onAddPhotos = { custId, entryId, stage, caption, uris ->
                                                vm.addGardenPhotos(custId, entryId, stage, caption, uris)
                                            },
                                            onDeleteGardenEntry = vm::deleteGardenEntry,
                                            onDownloadPhoto = vm::downloadSinglePhoto,
                                            onDeletePhoto = vm::deletePhoto,
                                            onAddPortfolioPhotos = vm::addPortfolioPhotos,
                                            onDownloadPortfolioPhoto = vm::downloadSinglePortfolioPhoto,
                                            onDeletePortfolioPhoto = vm::deletePortfolioPhoto,
                                            onQuickAddCustomer = vm::quickCreateCustomer,
                                        )

                                        JardinRoute.INTERVENTIONS -> InterventionsScreen(
                                            data = data,
                                            openCreateSignal = openInterventionSignal,
                                            onSaveIntervention = vm::saveIntervention,
                                            onToggleIntervention = vm::toggleIntervention,
                                            onDeleteIntervention = vm::deleteIntervention,
                                            onQuickAddCustomer = vm::quickCreateCustomer,
                                        )

                                        JardinRoute.APPOINTMENTS -> AppointmentsScreen(
                                            data = data,
                                            openCreateSignal = openAppointmentSignal,
                                            onSaveAppointment = vm::saveAppointment,
                                            onToggleDone = vm::toggleAppointmentDone,
                                            onDeleteAppointment = vm::deleteAppointment,
                                            onQuickAddCustomer = vm::quickCreateCustomer,
                                        )

                                        JardinRoute.BACKUP -> BackupScreen(
                                            data = data,
                                            generateCsv = vm::generateCsv,
                                            generateJson = vm::generateJson,
                                            onRestoreJson = vm::restoreBackupJson,
                                            onDownloadAllPhotos = vm::downloadAllPhotos,
                                            onExportDone = vm::notifyExportDone,
                                            onError = vm::notifyError,
                                        )

                                        JardinRoute.SETTINGS -> SettingsScreen(
                                            settings = data.settings,
                                            onLanguageChange = vm::setLanguage,
                                            onSaveBusinessName = vm::setBusinessName,
                                            onChangePin = vm::changePin,
                                            onLockLogout = vm::lockWorkspace,
                                            onSuccessMessage = vm::notifySuccess,
                                            onErrorMessage = vm::notifyError,
                                        )
                                    }

                                    if (isBusy) {
                                        LinearProgressIndicator(
                                            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (isExpanded) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            ForestSidebarContent(
                                currentRoute = currentRoute,
                                businessName = data.settings.businessName,
                                ownerEmail = data.settings.authorizedEmail,
                                onNavigate = vm::navigateTo,
                                onLanguageChange = vm::setLanguage,
                                onLock = vm::lockWorkspace,
                                modifier = Modifier
                                    .width(268.dp)
                                    .fillMaxHeight()
                                    .statusBarsPadding(),
                            )
                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                mainContent()
                            }
                        }
                    } else {
                        ModalNavigationDrawer(
                            drawerState = drawerState,
                            drawerContent = {
                                ModalDrawerSheet(
                                    drawerContainerColor = ForestSidebar,
                                    modifier = Modifier.width(284.dp),
                                ) {
                                    ForestSidebarContent(
                                        currentRoute = currentRoute,
                                        businessName = data.settings.businessName,
                                        ownerEmail = data.settings.authorizedEmail,
                                        onNavigate = { route ->
                                            scope.launch { drawerState.close() }
                                            vm.navigateTo(route)
                                        },
                                        onLanguageChange = vm::setLanguage,
                                        onLock = {
                                            scope.launch { drawerState.close() }
                                            vm.lockWorkspace()
                                        },
                                    )
                                }
                            },
                            content = mainContent,
                        )
                    }
                }
            }
        }
    }
}
