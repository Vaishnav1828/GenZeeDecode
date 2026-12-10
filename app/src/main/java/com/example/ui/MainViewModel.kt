package com.example.ui

import android.app.Application
import android.content.Context
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.cache.ResultCache
import com.example.core.database.DefaultSlangData
import com.example.core.database.SlangEntry
import com.example.core.model.DecodeResult
import com.example.di.AppServices
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KeyboardSetupStatus(
    val isKeyboardEnabled: Boolean = false,
    val isDefaultKeyboard: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    // Shared with the keyboard service: one repository, one decoder, one cache.
    private val services = AppServices.get(application)
    private val repository = services.repository
    private val decoder = services.decoder

    private val _setupStatus = MutableStateFlow(KeyboardSetupStatus())
    val setupStatus: StateFlow<KeyboardSetupStatus> = _setupStatus.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("ALL")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _testInputText = MutableStateFlow("Bro ngl he cooked fr idk why he did that 💀")
    val testInputText: StateFlow<String> = _testInputText.asStateFlow()

    private val _testDecodeResult = MutableStateFlow<DecodeResult?>(null)
    val testDecodeResult: StateFlow<DecodeResult?> = _testDecodeResult.asStateFlow()

    private val _isDecoding = MutableStateFlow(false)
    val isDecoding: StateFlow<Boolean> = _isDecoding.asStateFlow()

    private val _cacheStats = MutableStateFlow(ResultCache.shared.getStats())
    val cacheStats: StateFlow<String> = _cacheStats.asStateFlow()

    val slangEntries: StateFlow<List<SlangEntry>> = combine(
        repository.allEntries,
        _searchQuery,
        _selectedCategory
    ) { entries, query, category ->
        entries.filter { entry ->
            val matchesQuery = query.isBlank() ||
                entry.term.contains(query, ignoreCase = true) ||
                (entry.fullForm?.contains(query, ignoreCase = true) == true) ||
                entry.genZMeaning.contains(query, ignoreCase = true)

            val matchesCategory = category == "ALL" || entry.category.equals(category, ignoreCase = true)

            matchesQuery && matchesCategory
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DefaultSlangData.getInitialEntries()
    )

    init {
        refreshSetupStatus()
        viewModelScope.launch { runCatching { services.warmUp() } }
        // Auto-decode the initial test text for immediate visual feedback
        decodeTestInput()
    }

    fun refreshSetupStatus() {
        val context = getApplication<Application>()
        val packageName = context.packageName

        // Check if enabled
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val enabledList = imm?.enabledInputMethodList ?: emptyList()
        val isEnabled = enabledList.any { it.packageName == packageName }

        // Check if default
        val defaultIme = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        ) ?: ""
        val isDefault = defaultIme.contains(packageName)

        _setupStatus.value = KeyboardSetupStatus(
            isKeyboardEnabled = isEnabled,
            isDefaultKeyboard = isDefault
        )
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setTestInputText(text: String) {
        _testInputText.value = text
    }

    fun decodeTestInput() {
        val text = _testInputText.value
        if (text.isBlank()) {
            _testDecodeResult.value = null
            return
        }

        viewModelScope.launch {
            _isDecoding.value = true
            try {
                services.warmUp()
                val result = decoder.decodeMessage(text)
                _testDecodeResult.value = result
                _cacheStats.value = ResultCache.shared.getStats()
            } catch (_: Exception) {
            } finally {
                _isDecoding.value = false
            }
        }
    }

    fun addCustomSlang(term: String, fullForm: String?, meaning: String, category: String) {
        viewModelScope.launch {
            repository.insert(
                SlangEntry(
                    term = term.trim(),
                    normalizedTerm = com.example.core.preprocessing.TextNormalizer.normalizeToken(term.trim()),
                    category = category.lowercase(),
                    fullForm = fullForm?.trim()?.ifBlank { null },
                    genZMeaning = meaning.trim(),
                    confidence = 0.95,
                    isCustom = true
                )
            )
        }
    }

    fun deleteSlang(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun clearCache() {
        ResultCache.shared.clear()
        _cacheStats.value = ResultCache.shared.getStats()
    }

    fun isAiConfigured(): Boolean = services.aiClient.isAvailable()
}
