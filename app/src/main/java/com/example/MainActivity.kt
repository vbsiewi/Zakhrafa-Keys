package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.ClipboardHistorySheet
import com.example.ui.components.TextEditorHeader
import com.example.ui.components.ThemeCustomizerSheet
import com.example.ui.state.KeyboardViewModel
import com.example.ui.state.MainTab
import com.example.ui.tabs.AiFeaturesTab
import com.example.ui.tabs.DecorationTab
import com.example.ui.tabs.FlagsTab
import com.example.ui.tabs.KeyboardTab
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.DecorationGold
import com.example.ui.theme.LocalZakhrafaPalette
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ZakhrafaKeysTheme
import com.example.util.KeyFeedbackManager
import com.example.util.configureAppCheck
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI or ViewModels.
        configureAppCheck(this, intent)

        // STEP 2: Enable full edge-to-edge rendering.
        enableEdgeToEdge()

        setContent {
            ZakhrafaKeysApp()
        }
    }
}

private data class NavTabItem(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun ZakhrafaKeysApp(viewModel: KeyboardViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val feedbackManager = remember(context) { KeyFeedbackManager(context) }

    val navItems = remember {
        listOf(
            NavTabItem(
                MainTab.KEYBOARD,
                R.string.tab_keyboard,
                Icons.Filled.Keyboard,
                Icons.Outlined.Keyboard,
                "nav_tab_keyboard"
            ),
            NavTabItem(
                MainTab.DECORATION,
                R.string.tab_decoration,
                Icons.Filled.AutoFixHigh,
                Icons.Outlined.AutoFixHigh,
                "nav_tab_decoration"
            ),
            NavTabItem(
                MainTab.FLAGS,
                R.string.tab_flags,
                Icons.Filled.Flag,
                Icons.Outlined.Flag,
                "nav_tab_flags"
            ),
            NavTabItem(
                MainTab.AI,
                R.string.tab_ai,
                Icons.Filled.AutoAwesome,
                Icons.Outlined.AutoAwesome,
                "nav_tab_ai"
            )
        )
    }

    // Toast/snackbar event collector
    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    // SpeechRecognizer setup for real voice-to-text dictation
    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                viewModel.setVoiceListening(true)
            }

            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() {
                viewModel.setVoiceListening(false)
            }

            override fun onError(error: Int) {
                viewModel.setVoiceListening(false)
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "تعذّر التعرف على الصوت. حاول مجدداً · Speech error ($error)",
                        duration = SnackbarDuration.Short
                    )
                }
            }

            override fun onResults(results: Bundle?) {
                viewModel.setVoiceListening(false)
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = matches?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) {
                    val prefix = if (viewModel.uiState.value.editorValue.text.let { it.isNotEmpty() && !it.endsWith(" ") }) " " else ""
                    viewModel.insertText(prefix + spoken)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    val startVoiceListening: () -> Unit = {
        if (speechRecognizer == null) {
            scope.launch {
                snackbarHostState.showSnackbar(context.getString(R.string.voice_unavailable))
            }
        } else if (state.isListeningVoice) {
            speechRecognizer.stopListening()
            viewModel.setVoiceListening(false)
        } else {
            val langTag = if (state.activeLanguage.id == "ar") "ar-SA" else "en-US"
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
            }
            speechRecognizer.startListening(intent)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceListening()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar(context.getString(R.string.mic_permission_needed))
            }
        }
    }

    val onVoiceClick: () -> Unit = {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            startVoiceListening()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val onFeedback: (android.view.View?, Boolean) -> Unit = { view, isSpecial ->
        feedbackManager.playKeyFeedback(
            view = view,
            soundEnabled = state.preferences.soundEnabled,
            hapticEnabled = state.preferences.hapticEnabled,
            isSpecial = isSpecial
        )
    }

    ZakhrafaKeysTheme(
        accentPreset = state.preferences.accentPreset,
        backgroundPreset = state.preferences.backgroundPreset
    ) {
        val palette = LocalZakhrafaPalette.current

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.bg),
            containerColor = palette.bg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = palette.surfaceElevated,
                        contentColor = TextPrimary,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = palette.border.copy(alpha = 0.5f), thickness = 0.7.dp)
                    NavigationBar(
                        containerColor = palette.surface,
                        tonalElevation = 0.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = item.tab == state.activeTab
                            val accentColor = if (item.tab == MainTab.DECORATION) DecorationGold else palette.primary
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    onFeedback(null, true)
                                    viewModel.selectTab(item.tab)
                                },
                                modifier = Modifier.testTag(item.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes),
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = accentColor,
                                    selectedTextColor = accentColor,
                                    indicatorColor = accentColor.copy(alpha = 0.16f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                palette.primary.copy(alpha = 0.08f),
                                Color.Transparent,
                                palette.bg
                            )
                        )
                    )
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .imePadding()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Persistent Large Text Output & Utility Header
                    TextEditorHeader(
                        value = state.editorValue,
                        charCount = state.charCount,
                        wordCount = state.wordCount,
                        clipboardCount = state.preferences.clipboardHistory.size,
                        isRtlLanguage = state.activeLanguage.isRtl,
                        isListeningVoice = state.isListeningVoice,
                        onValueChange = viewModel::onEditorValueChange,
                        onClear = viewModel::clearEditor,
                        onCopyAll = { viewModel.copyToClipboard(state.editorValue.text) },
                        onShare = {
                            val text = state.editorValue.text
                            if (text.isNotEmpty()) {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share text"))
                            }
                        },
                        onVoiceClick = onVoiceClick,
                        onOpenClipboard = { viewModel.setClipboardSheetVisible(true) },
                        onOpenTheme = { viewModel.setThemeSheetVisible(true) }
                    )

                    // Active Tab Body
                    Crossfade(
                        targetState = state.activeTab,
                        animationSpec = tween(durationMillis = 180),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        label = "tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            MainTab.KEYBOARD -> KeyboardTab(
                                activeLanguage = state.activeLanguage,
                                keyboardPage = state.keyboardPage,
                                shiftMode = state.shiftMode,
                                soundEnabled = state.preferences.soundEnabled,
                                hapticEnabled = state.preferences.hapticEnabled,
                                showLanguagePicker = state.showLanguagePicker,
                                clipboardCount = state.preferences.clipboardHistory.size,
                                isListeningVoice = state.isListeningVoice,
                                onKeyPress = { viewModel.insertText(it) },
                                onBackspace = viewModel::backspace,
                                onEnter = { viewModel.insertText("\n") },
                                onCycleShift = viewModel::cycleShift,
                                onSetPage = viewModel::setKeyboardPage,
                                onToggleArEn = viewModel::toggleQuickArabicEnglish,
                                onOpenLanguagePicker = { viewModel.setLanguagePickerVisible(true) },
                                onDismissLanguagePicker = { viewModel.setLanguagePickerVisible(false) },
                                onSelectLanguage = viewModel::selectLanguage,
                                onOpenClipboard = { viewModel.setClipboardSheetVisible(true) },
                                onOpenTheme = { viewModel.setThemeSheetVisible(true) },
                                onVoiceClick = onVoiceClick,
                                onQuickDecorationClick = { viewModel.selectTab(MainTab.DECORATION) },
                                onQuickAiClick = { viewModel.selectTab(MainTab.AI) },
                                onFeedback = onFeedback
                            )

                            MainTab.DECORATION -> DecorationTab(
                                nameInput = state.decorationInput,
                                selectedCategory = state.decorationCategory,
                                selectedSubTab = state.decorationSubTab,
                                onNameChange = viewModel::onDecorationInputChange,
                                onSelectCategory = viewModel::selectDecorationCategory,
                                onSelectSubTab = viewModel::selectDecorationSubTab,
                                onCopy = { viewModel.copyToClipboard(it, "Decorated Name") },
                                onInsert = { viewModel.insertText(it, notify = true) }
                            )

                            MainTab.FLAGS -> FlagsTab(
                                searchQuery = state.flagSearchQuery,
                                selectedContinent = state.selectedContinent,
                                onSearchChange = viewModel::onFlagSearchChange,
                                onSelectContinent = viewModel::selectContinent,
                                onInsertFlag = { viewModel.insertText(it) },
                                onFeedback = onFeedback
                            )

                            MainTab.AI -> AiFeaturesTab(
                                editorTextEmpty = state.editorValue.text.isBlank(),
                                aiUiState = state.aiUiState,
                                selectedTone = state.selectedTone,
                                selectedTargetLanguage = state.selectedTargetLanguage,
                                onSelectTone = viewModel::selectTone,
                                onSelectTargetLanguage = viewModel::selectTargetLanguage,
                                onRunAction = viewModel::runAiAction,
                                onClearResult = viewModel::clearAiResult,
                                onInsertResult = { viewModel.insertText(it, notify = true) },
                                onReplaceWithResult = viewModel::replaceEditorText,
                                onCopyResult = { viewModel.copyToClipboard(it, "AI Output") }
                            )
                        }
                    }
                }
            }
        }

        // Theme Customizer Bottom Sheet
        if (state.showThemeSheet) {
            ThemeCustomizerSheet(
                selectedAccent = state.preferences.accentPreset,
                selectedBackground = state.preferences.backgroundPreset,
                soundEnabled = state.preferences.soundEnabled,
                hapticEnabled = state.preferences.hapticEnabled,
                onSelectAccent = viewModel::selectAccentPreset,
                onSelectBackground = viewModel::selectBackgroundPreset,
                onSoundToggle = viewModel::setSoundEnabled,
                onHapticToggle = viewModel::setHapticEnabled,
                onDismiss = { viewModel.setThemeSheetVisible(false) }
            )
        }

        // Clipboard History Bottom Sheet (last 10 copied items)
        if (state.showClipboardSheet) {
            ClipboardHistorySheet(
                items = state.preferences.clipboardHistory,
                onInsert = { viewModel.insertText(it, notify = true) },
                onCopy = { viewModel.copyToClipboard(it, "Clipboard Item") },
                onDelete = viewModel::deleteClipboardItem,
                onClearAll = viewModel::clearClipboardHistory,
                onDismiss = { viewModel.setClipboardSheetVisible(false) }
            )
        }
    }
}
