package com.example.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.core.database.SlangDatabase
import com.example.core.decoder.MessageDecoder
import com.example.core.detection.SlangDetector
import com.example.core.model.DecodeResult
import com.example.core.model.DetectedTerm
import com.example.ui.keyboard.KeyboardView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class GenzDecodeInputMethodService : InputMethodService(),
    LifecycleOwner,
    SavedStateRegistryOwner,
    ViewModelStoreOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry

    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private val store = ViewModelStore()
    override val viewModelStore: ViewModelStore get() = store

    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())

    private lateinit var slangDatabase: SlangDatabase
    private lateinit var slangDetector: SlangDetector
    private lateinit var messageDecoder: MessageDecoder

    private var activeDetectedTerm by mutableStateOf<DetectedTerm?>(null)
    private var clipboardPreview by mutableStateOf<String?>(null)
    private var decodeResult by mutableStateOf<DecodeResult?>(null)
    private var isExplaining by mutableStateOf(false)
    private var showExplainSheet by mutableStateOf(false)

    private var vibrator: Vibrator? = null

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        slangDatabase = SlangDatabase.getInstance(this)
        val dao = slangDatabase.slangDao()
        slangDetector = SlangDetector(dao)
        messageDecoder = MessageDecoder(dao, slangDetector)

        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun ensureWindowDecorViewOwners() {
        try {
            val decorView = window?.window?.decorView ?: return
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
            decorView.setViewTreeViewModelStoreOwner(this)
        } catch (_: Exception) {}
    }

    override fun onCreateInputView(): View {
        ensureWindowDecorViewOwners()

        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.CREATED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }

        val composeView = ComposeView(this).apply {
            // Set view tree owners directly on the ComposeView
            setViewTreeLifecycleOwner(this@GenzDecodeInputMethodService)
            setViewTreeSavedStateRegistryOwner(this@GenzDecodeInputMethodService)
            setViewTreeViewModelStoreOwner(this@GenzDecodeInputMethodService)

            // Critical: Don't dispose composition when detached from window (e.g. keyboard hidden/shown across apps)
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnLifecycleDestroyed(this@GenzDecodeInputMethodService.lifecycle)
            )

            setContent {
                KeyboardView(
                    activeDetectedTerm = activeDetectedTerm,
                    clipboardPreview = clipboardPreview,
                    decodeResult = decodeResult,
                    isExplaining = isExplaining,
                    showExplainSheet = showExplainSheet,
                    onKeyPress = { key -> handleKeyPress(key) },
                    onBackspace = { handleBackspace() },
                    onEnter = { handleEnter() },
                    onSwitchIme = { handleSwitchIme() },
                    onSuggestionClick = { term -> handleSuggestionClick(term) },
                    onExplainClick = { handleExplainTrigger() },
                    onExplainClipboardClick = { text -> handleExplainText(text) },
                    onCloseExplain = { showExplainSheet = false },
                    onCopyPlainEnglish = { text -> copyToClipboard(text) },
                    onInsertText = { text -> insertTextIntoInput(text) }
                )
            }
        }
        return composeView
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        ensureWindowDecorViewOwners()

        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.CREATED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }

        showExplainSheet = false
        activeDetectedTerm = null
        checkClipboardForSlang()
        checkActiveWord()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        }
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        checkActiveWord()
    }

    // Ensure keyboard is always shown as compact bottom view in all apps (no full-screen extract view)
    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onEvaluateInputViewShown(): Boolean = true

    private fun handleKeyPress(key: String) {
        vibrateKey()
        currentInputConnection?.commitText(key, 1)
        checkActiveWord()
    }

    private fun handleBackspace() {
        vibrateKey()
        val connection = currentInputConnection ?: return
        val selectedText = connection.getSelectedText(0)
        if (selectedText.isNullOrEmpty()) {
            connection.deleteSurroundingText(1, 0)
        } else {
            connection.commitText("", 1)
        }
        checkActiveWord()
    }

    private fun handleEnter() {
        vibrateKey()
        val connection = currentInputConnection ?: return
        val info = currentInputEditorInfo
        val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        val hasNoEnterAction = info?.imeOptions?.let { (it and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0 } ?: false

        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED && !hasNoEnterAction) {
            connection.performEditorAction(action)
        } else {
            // In messaging apps like WhatsApp, direct commitText("\n", 1) is universally supported
            connection.commitText("\n", 1)
        }
    }

    private fun handleSwitchIme() {
        vibrateKey()
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            if (!switchToNextInputMethod(false)) {
                imm?.showInputMethodPicker()
            }
        } else {
            imm?.showInputMethodPicker()
        }
    }

    private fun handleSuggestionClick(term: DetectedTerm) {
        vibrateKey()
        val fullForm = term.fullForm
        if (fullForm != null) {
            val connection = currentInputConnection ?: return
            val lastWord = getLastWordBeforeCursor()
            if (lastWord.isNotBlank()) {
                connection.deleteSurroundingText(lastWord.length, 0)
                connection.commitText(fullForm, 1)
                activeDetectedTerm = null
                return
            }
        }
        handleExplainText(term.originalMatchedText)
    }

    private fun handleExplainTrigger() {
        vibrateKey()
        val connection = currentInputConnection
        val before = connection?.getTextBeforeCursor(300, 0)?.toString() ?: ""
        val after = connection?.getTextAfterCursor(100, 0)?.toString() ?: ""
        val fullInput = (before + after).trim()

        val textToExplain = if (fullInput.isNotBlank()) {
            fullInput
        } else {
            getClipboardText() ?: ""
        }

        handleExplainText(textToExplain)
    }

    private fun handleExplainText(text: String) {
        showExplainSheet = true
        isExplaining = true
        serviceScope.launch {
            try {
                val result = messageDecoder.decodeMessage(text)
                decodeResult = result
            } catch (e: Exception) {
                decodeResult = DecodeResult(
                    originalText = text,
                    detectedTerms = emptyList(),
                    plainEnglish = text,
                    overallConfidence = 50,
                    processingSource = "error_fallback"
                )
            } finally {
                isExplaining = false
            }
        }
    }

    private fun checkActiveWord() {
        val word = getLastWordBeforeCursor()
        if (word.isBlank()) {
            activeDetectedTerm = null
            return
        }

        serviceScope.launch {
            val detected = slangDetector.detectSingleTerm(word)
            activeDetectedTerm = detected
        }
    }

    private fun getLastWordBeforeCursor(): String {
        val text = currentInputConnection?.getTextBeforeCursor(50, 0)?.toString() ?: return ""
        val match = Regex("([a-zA-Z0-9'💀😭🤡🫠🗿🧢🔥🐐💅✨]+)$").find(text)
        return match?.value ?: ""
    }

    private fun checkClipboardForSlang() {
        val clipText = getClipboardText() ?: return
        if (clipText.length in 3..250) {
            clipboardPreview = clipText.take(30) + if (clipText.length > 30) "..." else ""
        } else {
            clipboardPreview = null
        }
    }

    private fun getClipboardText(): String? {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val item = clipboard?.primaryClip?.getItemAt(0)
        return item?.text?.toString()?.trim()
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = ClipData.newPlainText("Plain English", text)
        clipboard?.setPrimaryClip(clip)
    }

    private fun insertTextIntoInput(text: String) {
        currentInputConnection?.commitText(text, 1)
    }

    private fun vibrateKey() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(15)
            }
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }
}
