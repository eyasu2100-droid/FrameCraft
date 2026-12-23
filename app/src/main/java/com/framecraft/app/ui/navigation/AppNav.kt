package com.framecraft.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.framecraft.app.ui.screens.CustomersScreen
import com.framecraft.app.ui.screens.DashboardScreen
import com.framecraft.app.ui.screens.DesignerScreen
import com.framecraft.app.ui.screens.ProjectDetailScreen
import com.framecraft.app.ui.screens.ProjectsScreen
import com.framecraft.app.ui.screens.SettingsScreen
import com.framecraft.app.ui.viewmodel.MainViewModel

sealed class AppRoute(val route: String) {
    data object Dashboard : AppRoute("dashboard")
    data object Projects : AppRoute("projects")
    data object Designer : AppRoute("designer")
    data object Customers : AppRoute("customers")
    data object Settings : AppRoute("settings")
    data object ProjectDetail : AppRoute("project/{projectId}") {
        fun create(projectId: Long) = "project/$projectId"
    }
}

private data class BottomTab(val route: AppRoute, val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    BottomTab(AppRoute.Dashboard, "Home", Icons.Rounded.Dashboard),
    BottomTab(AppRoute.Projects, "Projects", Icons.Rounded.FolderOpen),
    BottomTab(AppRoute.Designer, "Designer", Icons.Rounded.GridView),
    BottomTab(AppRoute.Customers, "Clients", Icons.Rounded.People),
    BottomTab(AppRoute.Settings, "Catalog", Icons.Rounded.Settings),
)

@Composable
fun FrameCraftNavHost(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val draft by viewModel.designerDraft.collectAsStateWithLifecycle()
    val selectedCell by viewModel.selectedCell.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var openNewProjectDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navBackStack by navController.currentBackStackEntryAsState()
    val currentDest = navBackStack?.destination
    val showBottomBar = currentDest?.route in bottomTabs.map { it.route.route } &&
        currentDest?.route != AppRoute.Designer.route

    fun switchTab(route: AppRoute) {
        navController.navigate(route.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = currentDest?.hierarchy?.any { it.route == tab.route.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (tab.route == AppRoute.Designer) {
                                    viewModel.startNewDesign(state.projects.firstOrNull()?.id ?: 0L)
                                    navController.navigate(AppRoute.Designer.route)
                                } else {
                                    switchTab(tab.route)
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.Dashboard.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(AppRoute.Dashboard.route) {
                DashboardScreen(
                    state = state,
                    onOpenProject = { id -> navController.navigate(AppRoute.ProjectDetail.create(id)) },
                    onNewProject = {
                        openNewProjectDialog = true
                        switchTab(AppRoute.Projects)
                    },
                    onQuickDesigner = {
                        viewModel.startNewDesign(state.projects.firstOrNull()?.id ?: 0L)
                        navController.navigate(AppRoute.Designer.route)
                    },
                    onEditDesign = { design ->
                        viewModel.editExistingDesign(design)
                        navController.navigate(AppRoute.Designer.route)
                    },
                    onOpenCustomers = { switchTab(AppRoute.Customers) },
                    onOpenCatalog = { switchTab(AppRoute.Settings) },
                    onSeeAllProjects = { switchTab(AppRoute.Projects) },
                )
            }

            composable(AppRoute.Projects.route) {
                ProjectsScreen(
                    state = state,
                    showCreateDialogInitially = openNewProjectDialog,
                    onDismissInitialDialog = { openNewProjectDialog = false },
                    onOpenProject = { id -> navController.navigate(AppRoute.ProjectDetail.create(id)) },
                    onCreateProject = { name, custId, building, notes ->
                        viewModel.createProject(name, custId, building, notes) { newId ->
                            navController.navigate(AppRoute.ProjectDetail.create(newId))
                        }
                    },
                )
            }

            composable(
                route = AppRoute.ProjectDetail.route,
                arguments = listOf(navArgument("projectId") { type = NavType.LongType }),
            ) { entry ->
                val projectId = entry.arguments?.getLong("projectId") ?: return@composable
                ProjectDetailScreen(
                    projectId = projectId,
                    state = state,
                    onBack = { navController.popBackStack() },
                    onAddDesign = { pid ->
                        viewModel.startNewDesign(pid)
                        navController.navigate(AppRoute.Designer.route)
                    },
                    onEditDesign = { design ->
                        viewModel.editExistingDesign(design)
                        navController.navigate(AppRoute.Designer.route)
                    },
                    onDuplicateDesign = viewModel::duplicateDesign,
                    onDeleteDesign = viewModel::deleteDesign,
                    onUpdateProject = viewModel::updateProject,
                    onToggleDocumentType = viewModel::toggleDocumentType,
                    onDeleteProject = viewModel::deleteProject,
                    onExportPdf = viewModel::generateAndSharePdf,
                )
            }

            composable(AppRoute.Designer.route) {
                DesignerScreen(
                    design = draft,
                    selectedCell = selectedCell,
                    state = state,
                    onUpdateDraft = viewModel::updateDraft,
                    onSelectCell = viewModel::selectCell,
                    onSave = {
                        viewModel.saveDraftDesign { targetProjectId ->
                            val targetRoute = AppRoute.ProjectDetail.create(targetProjectId)
                            navController.popBackStack()
                            if (navController.currentDestination?.route != targetRoute) {
                                navController.navigate(targetRoute) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    },
                    onBack = { navController.popBackStack() },
                )
            }

            composable(AppRoute.Customers.route) {
                CustomersScreen(
                    state = state,
                    onSaveCustomer = viewModel::saveCustomer,
                    onDeleteCustomer = viewModel::deleteCustomer,
                )
            }

            composable(AppRoute.Settings.route) {
                SettingsScreen(
                    state = state,
                    onSaveCatalog = viewModel::savePricingCatalog,
                    onSaveCompany = viewModel::saveCompanyProfile,
                    onExportBackup = viewModel::exportBackupAndShare,
                    onResetDemoData = viewModel::resetSampleData,
                )
            }
        }
    }
}
