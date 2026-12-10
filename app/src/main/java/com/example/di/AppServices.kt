package com.example.di

import android.content.Context
import com.example.BuildConfig
import com.example.core.ai.AiInterpreter
import com.example.core.ai.GeminiAIClient
import com.example.core.ai.GeminiConfig
import com.example.core.cache.ResultCache
import com.example.core.database.SlangDatabase
import com.example.core.database.SlangRepository
import com.example.core.decoder.MessageDecoder
import com.example.core.detection.CommonWords
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * One shared set of core objects per process, used by both the keyboard service and the app UI,
 * so they share the dictionary cache and result cache instead of each building their own.
 */
class AppServices private constructor(context: Context) {

    private val appContext = context.applicationContext

    val repository: SlangRepository = SlangRepository(SlangDatabase.getInstance(appContext).slangDao())

    val aiClient: AiInterpreter = GeminiAIClient(
        GeminiConfig(
            apiKey = BuildConfig.GEMINI_API_KEY,
            proxyUrl = BuildConfig.GENZ_AI_PROXY_URL,
            // A key baked into a release APK can be extracted, so release builds must use the proxy.
            allowDirectKey = BuildConfig.DEBUG
        )
    )

    val decoder: MessageDecoder = MessageDecoder(lookup = repository, aiClient = aiClient, cache = ResultCache.shared)

    private val warmUpMutex = Mutex()
    @Volatile private var warmedUp = false

    /** Seeds the database (once) and loads the common-word list. Call from a background coroutine. */
    suspend fun warmUp() {
        if (warmedUp) return
        warmUpMutex.withLock {
            if (warmedUp) return
            withContext(Dispatchers.IO) {
                repository.ensureSeeded()
                if (!CommonWords.isLoaded) {
                    runCatching {
                        appContext.assets.open("common_words_en.txt").bufferedReader().useLines { CommonWords.load(it) }
                    }
                }
                // Prime the phrase list so the first keystroke doesn't wait on it.
                repository.multiWordPhrases()
            }
            warmedUp = true
        }
    }

    companion object {
        @Volatile private var INSTANCE: AppServices? = null

        fun get(context: Context): AppServices =
            INSTANCE ?: synchronized(this) { INSTANCE ?: AppServices(context).also { INSTANCE = it } }
    }
}
