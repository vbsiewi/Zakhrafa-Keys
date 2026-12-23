package com.example.ui.state

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiAction
import com.example.data.AiRepository
import com.example.data.ClipboardItem
import com.example.data.DecorationCategory
import com.example.data.FlagContinent
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardLayouts
import com.example.data.PreferencesRepository
import com.example.data.RephraseTone
import com.example.data.TargetLanguage
import com.example.data.UserPreferences
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.BackgroundPreset
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "KeyboardViewModel"

enum class MainTab(val index: Int) {
    KEYBOARD(0),
    DECORATION(1),
    FLAGS(2),
    AI(3)
}

enum class KeyboardPage {
    LETTERS,
    SYMBOLS_1,
    SYMBOLS_2
}

enum class ShiftMode {
    OFF,
    ONCE,
    LOCKED
}

enum class DecorationSubTab(val labelAr: String, val labelEn: String) {
    STYLES("الأنماط (40)", "Styles"),
    BADGES("بادجات جاهزة", "Badges"),
    SYMBOLS("رموز الجيمر", "Symbols"),
    BORDERS("إطارات ونصوص", "Borders")
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data class Loading(val action: AiAction) : AiUiState
    data class Streaming(val action: AiAction, val text: String) : AiUiState
    data class Success(val action: AiAction, val text: String) : AiUiState
    data class Error(val action: AiAction, val message: String) : AiUiState
}

data class KeyboardUiState(
    val editorValue: TextFieldValue = TextFieldValue(""),
    val activeTab: MainTab = MainTab.KEYBOARD,
    val activeLanguage: KeyboardLanguage = KeyboardLayouts.byId("ar"),
    val keyboardPage: KeyboardPage = KeyboardPage.LETTERS,
    val shiftMode: ShiftMode = ShiftMode.OFF,
    val showLanguagePicker: Boolean = false,
    val showThemeSheet: Boolean = false,
    val showClipboardSheet: Boolean = false,
    val isListeningVoice: Boolean = false,
    // Decoration tab
    val decorationInput: String = "",
    val decorationCategory: DecorationCategory = DecorationCategory.ALL,
    val decorationSubTab: DecorationSubTab = DecorationSubTab.STYLES,
    // Flags tab
    val flagSearchQuery: String = "",
    val selectedContinent: FlagContinent? = FlagContinent.ARAB,
    // AI tab
    val aiUiState: AiUiState = AiUiState.Idle,
    val selectedTone: RephraseTone = RephraseTone.FORMAL,
    val selectedTargetLanguage: TargetLanguage = TargetLanguage.ENGLISH,
    // Preferences
    val preferences: UserPreferences = UserPreferences()
) {
    val charCount: Int get() = editorValue.text.length
    val wordCount: Int
        get() {
            val trimmed = editorValue.text.trim()
            return if (trimmed.isEmpty()) 0 else trimmed.split(Regex("\\s+")).size
        }
}

class KeyboardViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)
    private val aiRepository = AiRepository()
    private val clipboardManager =
        application.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    private val _uiState = MutableStateFlow(KeyboardUiState())
    val uiState: StateFlow<KeyboardUiState> = _uiState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private var aiJob: Job? = null

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        preferences = prefs,
                        activeLanguage = KeyboardLayouts.byId(prefs.activeLanguageId)
                    )
                }
            }
        }
    }

    // === Navigation & Sheets ===

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setLanguagePickerVisible(visible: Boolean) {
        _uiState.update { it.copy(showLanguagePicker = visible) }
    }

    fun setThemeSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showThemeSheet = visible) }
    }

    fun setClipboardSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showClipboardSheet = visible) }
    }

    fun setVoiceListening(listening: Boolean) {
        _uiState.update { it.copy(isListeningVoice = listening) }
    }

    // === Editor Manipulation ===

    fun onEditorValueChange(value: TextFieldValue) {
        _uiState.update { it.copy(editorValue = value) }
    }

    fun insertText(text: String, notify: Boolean = false) {
        if (text.isEmpty()) return
        _uiState.update { state ->
            val current = state.editorValue
            val start = current.selection.min.coerceIn(0, current.text.length)
            val end = current.selection.max.coerceIn(0, current.text.length)
            val newText = buildString {
                append(current.text.substring(0, start))
                append(text)
                append(current.text.substring(end))
            }
            val newCursor = (start + text.length).coerceIn(0, newText.length)
            val nextShift = if (state.shiftMode == ShiftMode.ONCE && text.any { it.isLetter() }) {
                ShiftMode.OFF
            } else {
                state.shiftMode
            }
            state.copy(
                editorValue = TextFieldValue(text = newText, selection = TextRange(newCursor)),
                shiftMode = nextShift
            )
        }
        if (notify) {
            emitToast("تم الإدراج / Inserted")
        }
    }

    fun replaceEditorText(newText: String) {
        _uiState.update {
            it.copy(
                editorValue = TextFieldValue(
                    text = newText,
                    selection = TextRange(newText.length)
                )
            )
        }
        emitToast("تم الاستبدال / Replaced")
    }

    fun backspace() {
        _uiState.update { state ->
            val current = state.editorValue
            val text = current.text
            if (text.isEmpty()) return@update state
            val start = current.selection.min.coerceIn(0, text.length)
            val end = current.selection.max.coerceIn(0, text.length)
            val newText: String
            val newCursor: Int
            if (start != end) {
                newText = text.removeRange(start, end)
                newCursor = start
            } else if (start > 0) {
                val deleteStart = prevGraphemeIndex(text, start)
                newText = text.removeRange(deleteStart, start)
                newCursor = deleteStart
            } else {
                return@update state
            }
            state.copy(
                editorValue = TextFieldValue(text = newText, selection = TextRange(newCursor))
            )
        }
    }

    /**
     * Deletes a full surrogate pair (like a flag emoji pair or decorative math char)
     * in one clean tap rather than leaving a broken half-emoji.
     */
    private fun prevGraphemeIndex(text: String, index: Int): Int {
        if (index <= 0) return 0
        var pos = Character.offsetByCodePoints(text, index, -1)
        // If we deleted a regional indicator (flag), delete its paired indicator too.
        val deletedCodePoint = text.codePointAt(pos)
        if (deletedCodePoint in 0x1F1E6..0x1F1FF && pos > 0) {
            val prevPos = Character.offsetByCodePoints(text, pos, -1)
            val prevCodePoint = text.codePointAt(prevPos)
            if (prevCodePoint in 0x1F1E6..0x1F1FF) {
                pos = prevPos
            }
        }
        // Skip combining diacritics only if standing right on a base char? Leaving single codepoint delete for Arabic harakat feels more natural!
        return pos
    }

    fun clearEditor() {
        _uiState.update { it.copy(editorValue = TextFieldValue("")) }
    }

    fun copyToClipboard(text: String, label: String = "Zakhrafa Keys") {
        if (text.isEmpty()) return
        try {
            val clip = ClipData.newPlainText(label, text)
            clipboardManager.setPrimaryClip(clip)
        } catch (e: Exception) {
            Log.e(TAG, "Clipboard copy failed", e)
        }
        saveClipboardEntry(text)
        emitToast("تم النسخ وحفظه في الحافظة / Copied")
    }

    private fun saveClipboardEntry(text: String) {
        val current = _uiState.value.preferences.clipboardHistory
        val deduped = current.filterNot { it.text == text }
        val updated = listOf(
            ClipboardItem(
                id = UUID.randomUUID().toString(),
                text = text,
                timestampMs = System.currentTimeMillis()
            )
        ) + deduped
        val capped = updated.take(PreferencesRepository.MAX_CLIPBOARD_ITEMS)
        viewModelScope.launch {
            prefsRepo.saveClipboardHistory(capped)
        }
    }

    fun deleteClipboardItem(id: String) {
        val updated = _uiState.value.preferences.clipboardHistory.filterNot { it.id == id }
        viewModelScope.launch {
            prefsRepo.saveClipboardHistory(updated)
        }
    }

    fun clearClipboardHistory() {
        viewModelScope.launch {
            prefsRepo.saveClipboardHistory(emptyList())
        }
        emitToast("تم مسح سجل الحافظة / History cleared")
    }

    fun pasteFromSystemClipboard() {
        val clip = clipboardManager.primaryClip ?: return
        if (clip.itemCount > 0) {
            val pasted = clip.getItemAt(0).coerceToText(getApplication()).toString()
            if (pasted.isNotEmpty()) {
                insertText(pasted)
                saveClipboardEntry(pasted)
            }
        }
    }

    // === Keyboard Controls ===

    fun selectLanguage(languageId: String) {
        val lang = KeyboardLayouts.byId(languageId)
        _uiState.update {
            it.copy(
                activeLanguage = lang,
                keyboardPage = KeyboardPage.LETTERS,
                shiftMode = ShiftMode.OFF,
                showLanguagePicker = false
            )
        }
        viewModelScope.launch {
            prefsRepo.setActiveLanguage(languageId)
        }
    }

    fun toggleQuickArabicEnglish() {
        val next = if (_uiState.value.activeLanguage.id == "ar") "en" else "ar"
        selectLanguage(next)
    }

    fun cycleShift() {
        _uiState.update { state ->
            val next = when (state.shiftMode) {
                ShiftMode.OFF -> ShiftMode.ONCE
                ShiftMode.ONCE -> ShiftMode.LOCKED
                ShiftMode.LOCKED -> ShiftMode.OFF
            }
            state.copy(shiftMode = next)
        }
    }

    fun setKeyboardPage(page: KeyboardPage) {
        _uiState.update { it.copy(keyboardPage = page) }
    }

    // === Decoration Tab ===

    fun onDecorationInputChange(value: String) {
        _uiState.update { it.copy(decorationInput = value) }
    }

    fun selectDecorationCategory(category: DecorationCategory) {
        _uiState.update { it.copy(decorationCategory = category) }
    }

    fun selectDecorationSubTab(subTab: DecorationSubTab) {
        _uiState.update { it.copy(decorationSubTab = subTab) }
    }

    // === Flags Tab ===

    fun onFlagSearchChange(query: String) {
        _uiState.update { it.copy(flagSearchQuery = query) }
    }

    fun selectContinent(continent: FlagContinent?) {
        _uiState.update { it.copy(selectedContinent = continent) }
    }

    // === Theme Customizer Preferences ===

    fun selectAccentPreset(preset: AccentPreset) {
        viewModelScope.launch { prefsRepo.setAccentPreset(preset) }
    }

    fun selectBackgroundPreset(preset: BackgroundPreset) {
        viewModelScope.launch { prefsRepo.setBackgroundPreset(preset) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSoundEnabled(enabled) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHapticEnabled(enabled) }
    }

    // === AI Smart Typing (Firebase AI Logic) ===

    fun selectTone(tone: RephraseTone) {
        _uiState.update { it.copy(selectedTone = tone) }
    }

    fun selectTargetLanguage(language: TargetLanguage) {
        _uiState.update { it.copy(selectedTargetLanguage = language) }
    }

    fun clearAiResult() {
        aiJob?.cancel()
        _uiState.update { it.copy(aiUiState = AiUiState.Idle) }
    }

    fun runAiAction(action: AiAction) {
        val input = _uiState.value.editorValue.text.trim()
        if (input.isEmpty()) {
            _uiState.update {
                it.copy(
                    aiUiState = AiUiState.Error(
                        action,
                        "اكتب نصاً في مربع النص أعلاه أولاً · Please type some text first."
                    )
                )
            }
            return
        }

        val tone = _uiState.value.selectedTone
        val targetLang = _uiState.value.selectedTargetLanguage

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _uiState.update { it.copy(aiUiState = AiUiState.Loading(action)) }
            var finalText = ""
            try {
                aiRepository.streamAction(
                    action = action,
                    inputText = input,
                    tone = tone,
                    targetLanguage = targetLang
                ).collect { streamed ->
                    finalText = streamed
                    _uiState.update {
                        it.copy(aiUiState = AiUiState.Streaming(action, streamed))
                    }
                }
                if (finalText.isNotBlank()) {
                    _uiState.update {
                        it.copy(aiUiState = AiUiState.Success(action, finalText.trim()))
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            aiUiState = AiUiState.Error(
                                action,
                                "لم يُرجع النموذج نصاً. حاول مجدداً · Empty response from model."
                            )
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI action $action timed out", e)
                _uiState.update {
                    it.copy(
                        aiUiState = AiUiState.Error(
                            action,
                            "انتهت مهلة الطلب. تحقق من الاتصال وحاول مجدداً · Request timed out."
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI action $action failed", e)
                _uiState.update {
                    it.copy(
                        aiUiState = AiUiState.Error(
                            action,
                            e.localizedMessage ?: "حدث خطأ أثناء الاتصال بالذكاء الاصطناعي · AI error."
                        )
                    )
                }
            }
        }
    }

    private fun emitToast(message: String) {
        _toastEvents.tryEmit(message)
    }
}
