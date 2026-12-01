package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ValidateScreen
import com.example.util.CsvExporter
import kotlinx.coroutines.launch

private enum class AppDestination {
    VALIDATE,
    HISTORY
}

@Composable
fun GanadoresApp(viewModel: GanadoresViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val digitsInput by viewModel.digitsInput.collectAsStateWithLifecycle()
    val validationState by viewModel.validationState.collectAsStateWithLifecycle()
    val allWinners by viewModel.allWinners.collectAsStateWithLifecycle()
    val filteredWinners by viewModel.filteredWinners.collectAsStateWithLifecycle()
    val totalCount by viewModel.totalCount.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val focusRequestTrigger by viewModel.focusRequestTrigger.collectAsStateWithLifecycle()

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.VALIDATE) }

    BackHandler(enabled = currentDestination != AppDestination.VALIDATE) {
        currentDestination = AppDestination.VALIDATE
    }

    val emptyExportMessage = stringResource(R.string.empty_export_error)
    val exportSuccessMessage = stringResource(R.string.export_success)
    val exportErrorMessage = stringResource(R.string.export_error)

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            val result = CsvExporter.writeCsvToUri(context, uri, allWinners)
            scope.launch {
                snackbarHostState.showSnackbar(
                    if (result.isSuccess) exportSuccessMessage else exportErrorMessage
                )
            }
        }
    }

    val handleDownloadCsv: () -> Unit = {
        if (allWinners.isEmpty()) {
            scope.launch { snackbarHostState.showSnackbar(emptyExportMessage) }
        } else {
            createCsvLauncher.launch(CsvExporter.DEFAULT_FILE_NAME)
        }
    }

    val handleShareCsv: () -> Unit = {
        if (allWinners.isEmpty()) {
            scope.launch { snackbarHostState.showSnackbar(emptyExportMessage) }
        } else {
            val intentResult = CsvExporter.createShareCsvIntent(context, allWinners)
            intentResult.onSuccess { chooserIntent ->
                runCatching { context.startActivity(chooserIntent) }
                    .onFailure {
                        scope.launch { snackbarHostState.showSnackbar(exportErrorMessage) }
                    }
            }.onFailure {
                scope.launch { snackbarHostState.showSnackbar(exportErrorMessage) }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.VALIDATE,
                            onClick = { currentDestination = AppDestination.VALIDATE },
                            icon = {
                                Icon(
                                    imageVector = if (currentDestination == AppDestination.VALIDATE) {
                                        Icons.Rounded.Verified
                                    } else {
                                        Icons.Outlined.Verified
                                    },
                                    contentDescription = stringResource(R.string.nav_validate)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_validate)) },
                            modifier = Modifier.testTag("nav_validate_tab")
                        )
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.HISTORY,
                            onClick = { currentDestination = AppDestination.HISTORY },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (totalCount > 0) {
                                            Badge { Text(totalCount.toString()) }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (currentDestination == AppDestination.HISTORY) {
                                            Icons.Rounded.FormatListNumbered
                                        } else {
                                            Icons.Outlined.FormatListNumbered
                                        },
                                        contentDescription = stringResource(R.string.nav_history)
                                    )
                                }
                            },
                            label = { Text(stringResource(R.string.nav_history)) },
                            modifier = Modifier.testTag("nav_history_tab")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationRailItem(
                            selected = currentDestination == AppDestination.VALIDATE,
                            onClick = { currentDestination = AppDestination.VALIDATE },
                            icon = {
                                Icon(
                                    imageVector = if (currentDestination == AppDestination.VALIDATE) {
                                        Icons.Rounded.Verified
                                    } else {
                                        Icons.Outlined.Verified
                                    },
                                    contentDescription = stringResource(R.string.nav_validate)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_validate)) },
                            modifier = Modifier.testTag("nav_validate_rail")
                        )
                        NavigationRailItem(
                            selected = currentDestination == AppDestination.HISTORY,
                            onClick = { currentDestination = AppDestination.HISTORY },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (totalCount > 0) {
                                            Badge { Text(totalCount.toString()) }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (currentDestination == AppDestination.HISTORY) {
                                            Icons.Rounded.FormatListNumbered
                                        } else {
                                            Icons.Outlined.FormatListNumbered
                                        },
                                        contentDescription = stringResource(R.string.nav_history)
                                    )
                                }
                            },
                            label = { Text(stringResource(R.string.nav_history)) },
                            modifier = Modifier.testTag("nav_history_rail")
                        )
                    }
                }

                when (currentDestination) {
                    AppDestination.VALIDATE -> {
                        ValidateScreen(
                            digitsInput = digitsInput,
                            validationState = validationState,
                            totalCount = totalCount,
                            focusRequestTrigger = focusRequestTrigger,
                            onDigitsChanged = viewModel::onDigitsChanged,
                            onClearScreen = viewModel::clearScreen,
                            onDownloadCsv = handleDownloadCsv,
                            onShareCsv = handleShareCsv,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    AppDestination.HISTORY -> {
                        HistoryScreen(
                            winners = filteredWinners,
                            totalCount = totalCount,
                            searchQuery = searchQuery,
                            onSearchQueryChanged = viewModel::onSearchQueryChanged,
                            onDeleteWinner = viewModel::deleteWinner,
                            onClearAllWinners = viewModel::clearAllWinners,
                            onDownloadCsv = handleDownloadCsv,
                            onShareCsv = handleShareCsv,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
