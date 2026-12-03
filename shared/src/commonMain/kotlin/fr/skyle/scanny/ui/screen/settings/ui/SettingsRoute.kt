package fr.skyle.scanny.ui.screen.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import fr.skyle.scanny.designsystem.core.snackbar.rememberSCSnackbarState
import fr.skyle.scanny.platform.app.isSupportMeAvailable
import fr.skyle.scanny.platform.app.rateAppLinks
import fr.skyle.scanny.resources.Res
import fr.skyle.scanny.resources.no_app_to_open
import fr.skyle.scanny.resources.setting_not_saved
import fr.skyle.scanny.ui.core.link.ScannyLinks
import fr.skyle.scanny.ui.core.link.openLink
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsRoute(
    navigateToFeedback: () -> Unit,
    navigateToFormats: () -> Unit,
    navigateBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val uriHandler = LocalUriHandler.current
    val coroutineScope = rememberCoroutineScope()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarState = rememberSCSnackbarState()

    val openLinks: (List<String>) -> Unit = { links ->
        // The first link the device opens: the store app, else its website
        if (links.none { link -> uriHandler.openLink(link = link) }) {
            coroutineScope.launch {
                snackbarState.show(message = getString(Res.string.no_app_to_open))
            }
        }
    }

    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.event.collect { event ->
                when (event) {
                    SettingsViewModel.SettingsEvent.SettingNotSaved -> launch {
                        snackbarState.show(message = getString(Res.string.setting_not_saved))
                    }
                }
            }
        }
    }

    SettingsScreen(
        settings = uiState.settings,
        historySettings = uiState.historySettings,
        versionName = uiState.versionName,
        build = uiState.build,
        isRateAppAvailable = rateAppLinks.isNotEmpty(),
        isSupportMeAvailable = isSupportMeAvailable,
        snackbarState = snackbarState,
        onBackClicked = navigateBack,
        onSettingChanged = viewModel::onSettingChanged,
        onHistorySettingChanged = viewModel::onHistorySettingChanged,
        onHistoryRetentionChanged = viewModel::onHistoryRetentionChanged,
        onSupportMeClicked = { openLinks(listOf(ScannyLinks.BUY_ME_A_COFFEE)) },
        onStarProjectClicked = { openLinks(listOf(ScannyLinks.GITHUB)) },
        onFeedbackClicked = navigateToFeedback,
        onFormatsClicked = navigateToFormats,
        onRateAppClicked = { openLinks(rateAppLinks) },
        onPrivacyPolicyClicked = { openLinks(listOf(ScannyLinks.PRIVACY_POLICY)) },
        onOpeniumClicked = { openLinks(listOf(ScannyLinks.OPENIUM)) },
    )
}