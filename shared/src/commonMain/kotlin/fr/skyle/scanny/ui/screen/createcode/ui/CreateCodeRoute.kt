package fr.skyle.scanny.ui.screen.createcode.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.Lifecycle
import androidx.compose.ui.platform.LocalClipboard
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import fr.skyle.scanny.designsystem.core.snackbar.rememberSCSnackbarState
import fr.skyle.scanny.platform.clipboard.PastedText
import fr.skyle.scanny.platform.clipboard.pastedText
import fr.skyle.scanny.platform.gallery.rememberLogoPicker
import fr.skyle.scanny.resources.Res
import fr.skyle.scanny.resources.clipboard_not_allowed
import fr.skyle.scanny.resources.clipboard_pasted
import fr.skyle.scanny.resources.creation_not_saved
import fr.skyle.scanny.resources.customization_reset
import fr.skyle.scanny.resources.logo_not_read
import fr.skyle.scanny.resources.no_text_in_clipboard
import fr.skyle.scanny.resources.undo
import fr.skyle.scanny.ui.screen.createcode.ui.model.CreationSource
import fr.skyle.scanny.ui.screen.createcode.ui.model.CreationStep
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun CreateCodeRoute(
    source: CreationSource,
    navigateToCreationDetail: (creationId: Long) -> Unit,
    navigateBack: () -> Unit,
    viewModel: CreateCodeViewModel = koinViewModel(parameters = { parametersOf(source) }),
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val clipboard = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarState = rememberSCSnackbarState()

    val pickLogo = rememberLogoPicker(onResult = viewModel::onLogoPicked)

    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.event.collect { event ->
                when (event) {
                    is CreateCodeViewModel.CreateCodeEvent.OpenCreationDetail -> {
                        navigateToCreationDetail(event.creationId)
                    }

                    CreateCodeViewModel.CreateCodeEvent.CreationNotSaved -> launch {
                        snackbarState.show(message = getString(Res.string.creation_not_saved))
                    }

                    CreateCodeViewModel.CreateCodeEvent.LogoNotRead -> launch {
                        snackbarState.show(message = getString(Res.string.logo_not_read))
                    }

                    CreateCodeViewModel.CreateCodeEvent.ClipboardNotAllowed -> launch {
                        snackbarState.show(message = getString(Res.string.clipboard_not_allowed))
                    }

                    CreateCodeViewModel.CreateCodeEvent.ClipboardHasNoText -> launch {
                        snackbarState.show(message = getString(Res.string.no_text_in_clipboard))
                    }

                    // What was typed would be lost with it: the paste can be undone
                    CreateCodeViewModel.CreateCodeEvent.ClipboardPasted -> launch {
                        val isUndoClicked = snackbarState.show(
                            message = getString(Res.string.clipboard_pasted),
                            actionLabel = getString(Res.string.undo),
                        )
                        if (isUndoClicked) {
                            viewModel.onUndoPasteClicked()
                        }
                    }

                    // A logo picked would be lost with it: the reset can be undone
                    CreateCodeViewModel.CreateCodeEvent.StyleReset -> launch {
                        val isUndoClicked = snackbarState.show(
                            message = getString(Res.string.customization_reset),
                            actionLabel = getString(Res.string.undo),
                        )
                        if (isUndoClicked) {
                            viewModel.onUndoStyleResetClicked()
                        }
                    }
                }
            }
        }
    }

    // Back from the customization returns to the content, the editor kept: the system back too
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = uiState.step == CreationStep.STYLE,
        onBackCompleted = viewModel::onBackToContentClicked,
    )

    CreateCodeScreen(
        form = uiState.form,
        preview = uiState.preview,
        contentSize = uiState.contentSize,
        errorCorrectionChoices = uiState.errorCorrectionChoices,
        logoBlocker = uiState.logoBlocker,
        style = uiState.style,
        canResetStyle = uiState.canResetStyle,
        step = uiState.step,
        isCreating = uiState.isCreating,
        snackbarState = snackbarState,
        onBackClicked = {
            when (uiState.step) {
                CreationStep.CONTENT -> navigateBack()
                CreationStep.STYLE -> viewModel.onBackToContentClicked()
            }
        },
        onFormChanged = viewModel::onFormChanged,
        // Read only when asked: iOS asks the user to allow a paste
        onPasteClicked = {
            coroutineScope.launch {
                when (val pastedText = clipboard.getClipEntry()?.pastedText() ?: PastedText.None) {
                    is PastedText.Text -> viewModel.onClipboardRead(text = pastedText.text)
                    PastedText.None -> viewModel.onClipboardRead(text = null)
                    PastedText.NotAllowed -> viewModel.onClipboardNotAllowed()
                }
            }
        },
        onStyleChanged = viewModel::onStyleChanged,
        onResetStyleClicked = viewModel::onResetStyleClicked,
        onAddLogoClicked = pickLogo,
        onNextClicked = viewModel::onNextClicked,
        onCreateClicked = viewModel::onCreateClicked,
    )
}