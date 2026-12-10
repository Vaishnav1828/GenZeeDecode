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
import android.text.InputType
import com.example.core.decoder.MessageDecoder
import com.example.core.model.DecodeResult
import com.example.core.model.DetectedTerm
import com.example.di.AppServices
import com.example.ui.keyboard.KeyboardView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    // SupervisorJob: one failed job doesn't kill the others. Cancelled in onDestroy.
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var services: AppServices
    private lateinit var messageDecoder: MessageDecoder

    /** Debounced live-detection job. Each keystroke cancels the previous one. */
    private var liveJob: Job? = null
    /** Explain job. A new Explain (or closing the keyboard) cancels the old one. */
    private var explainJob: Job? = null
    /** Incremented on every input change; results for an older generation are dropped. */
    private var inputGeneration = 0L
    /** False in password/OTP fields and fields that opt out of personalised learning. */
    private var interpretationAllowed = true

    private var liveTerms by mutableStateOf<List<DetectedTerm>>(emptyList())
    private var clipboardPreview by mutableStateOf<String?>(null)
    private var decodeResult by mutableStateOf<DecodeResult?>(null)
    private var isExplaining by mutableStateOf(false)
    private var showExplainSheet by mutableStateOf(false)

    private var vibrator: Vibrator? = null

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        services = AppServices.get(this)
        messageDecoder = services.decoder
        serviceScope.launch { runCatching { services.warmUp() } }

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
                    liveTerms = liveTerms,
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
                    onExplainClipboardClick = { _ -> handleExplainText(getClipboardText().orEmpty()) },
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

        interpretationAllowed = isInterpretationAllowed(info)
        showExplainSheet = false
        liveTerms = emptyList()
        if (interpretationAllowed) {
            checkClipboardForSlang()
            scheduleLiveDetection(immediate = true)
        } else {
            clipboardPreview = null
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        // Keyboard closed or field changed: stop work and clear anything tied to the old field.
        cancelPendingWork()
        liveTerms = emptyList()
        showExplainSheet = false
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
        // Fires after every commit, delete and cursor move, so this is the single trigger for live detection.
        scheduleLiveDetection()
    }

    // Ensure keyboard is always shown as compact bottom view in all apps (no full-screen extract view)
    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onEvaluateInputViewShown(): Boolean = true

    private fun handleKeyPress(key: String) {
        vibrateKey()
        currentInputConnection?.commitText(key, 1)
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

    /**
     * Tapping a suggestion explains it in the context of the sentence being typed.
     * It never edits the user's text; inserting text is a separate, explicit action in ExplainView.
     */
    private fun handleSuggestionClick(term: DetectedTerm) {
        vibrateKey()
        val sentence = currentSentenceText()
        handleExplainText(if (sentence.isNotBlank()) sentence else term.originalMatchedText)
    }

    private fun handleExplainTrigger() {
        vibrateKey()
        val fullInput = if (interpretationAllowed) {
            val connection = currentInputConnection
            val before = connection?.getTextBeforeCursor(MAX_EXPLAIN_BEFORE, 0)?.toString() ?: ""
            val after = connection?.getTextAfterCursor(MAX_EXPLAIN_AFTER, 0)?.toString() ?: ""
            (before + after).trim()
        } else ""

        val textToExplain = fullInput.ifBlank { getClipboardText() ?: "" }
        handleExplainText(textToExplain)
    }

    private fun handleExplainText(text: String) {
        explainJob?.cancel()
        showExplainSheet = true
        isExplaining = true
        decodeResult = null
        explainJob = serviceScope.launch {
            try {
                services.warmUp()
                // Explain is user-initiated, so AI may be used if local knowledge isn't enough.
                val result = withContext(Dispatchers.Default) { messageDecoder.decodeMessage(text, allowAiFallback = true) }
                decodeResult = result
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                decodeResult = DecodeResult(
                    originalText = text,
                    detectedTerms = emptyList(),
                    plainEnglish = "Something went wrong while explaining this message.",
                    overallConfidence = 0,
                    processingSource = "error_fallback"
                )
            } finally {
                isExplaining = false
            }
        }
    }

    /**
     * Debounced, cancellable, latest-result-only live detection. Never calls the network.
     */
    private fun scheduleLiveDetection(immediate: Boolean = false) {
        liveJob?.cancel()
        if (!interpretationAllowed) {
            liveTerms = emptyList()
            return
        }
        val generation = ++inputGeneration
        liveJob = serviceScope.launch {
            if (!immediate) delay(LIVE_DEBOUNCE_MS)
            val before = currentInputConnection?.getTextBeforeCursor(LIVE_CONTEXT_CHARS, 0)?.toString().orEmpty()
            if (before.isBlank()) {
                liveTerms = emptyList()
                return@launch
            }
            val terms = try {
                services.warmUp()
                withContext(Dispatchers.Default) { messageDecoder.detectLive(before) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emptyList()
            }
            // Drop stale results: only the newest input may update the bar.
            if (generation == inputGeneration) liveTerms = terms
        }
    }

    private fun currentSentenceText(): String {
        val before = currentInputConnection?.getTextBeforeCursor(LIVE_CONTEXT_CHARS, 0)?.toString().orEmpty()
        return com.example.core.detection.SlangDetector.currentSentence(before).orEmpty().trim()
    }

    /** Respect password/OTP fields and apps that ask keyboards not to learn from the field. */
    private fun isInterpretationAllowed(info: EditorInfo?): Boolean {
        if (info == null) return true
        val cls = info.inputType and InputType.TYPE_MASK_CLASS
        val variation = info.inputType and InputType.TYPE_MASK_VARIATION
        val isPassword = (cls == InputType.TYPE_CLASS_TEXT && (
            variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)) ||
            (cls == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
        val noLearning = (info.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0
        return !isPassword && !noLearning
    }

    private fun cancelPendingWork() {
        inputGeneration++
        liveJob?.cancel()
        liveJob = null
        explainJob?.cancel()
        explainJob = null
        isExplaining = false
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
        cancelPendingWork()
        serviceScope.cancel()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    companion object {
        private const val LIVE_DEBOUNCE_MS = 200L
        private const val LIVE_CONTEXT_CHARS = 200
        private const val MAX_EXPLAIN_BEFORE = 400
        private const val MAX_EXPLAIN_AFTER = 100
    }
}
