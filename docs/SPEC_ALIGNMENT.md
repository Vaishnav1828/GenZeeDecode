# GenzDecode: audit and spec-alignment changes

This document records the technical audit of the original AI Studio export and what was changed
to match the master specification (local-first, context-aware Android keyboard with Gemini fallback).

## 1. Existing architecture (before)

- One Gradle module, `:app` (the spec mentions `:core` and `:app`; in this code base "core" is a
  package, `com.example.core`, inside `:app`). Kept as is to avoid a risky module split.
- `GenzDecodeInputMethodService` (real `InputMethodService`, Compose UI) → `SlangDetector` /
  `MessageDecoder` → `SlangDao` (Room) directly. `SlangRepository` existed but only the app
  screens used it.
- `ContextResolver` had hand-written rules for cooked/cap/ate/tea/mid; every other dictionary
  word was always treated as slang.
- `GeminiAIClient` was a singleton calling Gemini with the key from `BuildConfig` in the URL.
- Unused: `ResultCache.getTerm/putTerm`, Firebase AI / App Check dependencies (no code uses them),
  `Tokenizer.KNOWN_MULTI_WORD_PHRASES` beyond 9 phrases.

## 2. Requirement comparison

| Requirement | Existing implementation | Problem | Change made | Status |
|---|---|---|---|---|
| InputMethodService keyboard, no Accessibility | `GenzDecodeInputMethodService` + manifest `BIND_INPUT_METHOD` | None | Kept | Already correct |
| 1. Gemini only when needed | `MessageDecoder` called AI if `finalTerms.isNotEmpty()` | Any known slang triggered an AI call; "unknown token" check flagged almost every short word | `AiFallbackPolicy`: AI only for AMBIGUOUS / low-confidence terms or real unknown words (checked against a ~30k common-word list) | Fixed, unit-tested |
| 2. Context-aware live detection | `checkActiveWord()` → `detectSingleTerm(word)` | Last word in isolation, always SLANG ("I cooked dinner" showed "performed well") | `detectLive()` analyses the whole current sentence with `ContextResolver`; literal uses are hidden; up to 3 chips | Fixed, unit-tested |
| 3. Repository architecture | Decoder/detector used `SlangDao` | Two separate in-memory caches, DAO spread around | `SlangLookup` interface; `SlangRepository` is the only DB entry point (cache + seeding) | Fixed |
| 4. ContextResolver accuracy | Substring keyword lists over the whole message | "at" counted as food context for "ate"; "bro" anywhere made "cooked" slang; tea without drink words = slang; fire/sick missing; other words (bet, fit, giving, period...) always slang | Scored rules per word: phrase patterns, nearby-token windows, per-sentence scope, explicit AMBIGUOUS when evidence is thin. Covers cooked, ate, tea, cap, fire, sick, mid + ~25 everyday words | Fixed, unit-tested |
| 5. Plain-English from context | Fixed replacement map ("cooked" → "performed extremely well" always) | Ignored context | Gloss comes from the resolved sense; ambiguous terms are explained in a note, not replaced | Fixed, unit-tested |
| 6. Preserve LITERAL/SLANG/AMBIGUOUS | AMBIGUOUS from Gemini mapped to SLANG; little validation | Wrong confident answers | `GeminiResponseParser`: strict classes (unknown → AMBIGUOUS), confidence 0-1 or 0-100, drops terms not in the message, rejects blocked/malformed answers | Fixed, unit-tested |
| 7. Typing performance | New coroutine per key, twice per key (key handler + `onUpdateSelection`), no cancel | Old results could overwrite newer ones | 200 ms debounce, previous job cancelled, generation check (latest result only), compiled regexes, per-sentence live cache, work on `Dispatchers.Default` | Fixed (needs device check) |
| 8. Database seeding | `onCreate` callback **and** REPLACE-insert on every `getInstance` | Raced with lookups, overwrote user edits, churned row ids | Single `ensureSeeded()` with INSERT OR IGNORE, once per process | Fixed, unit-tested |
| 9. Keyboard lifecycle | Scope never cancelled | Leaks / stale UI updates | `SupervisorJob` scope cancelled in `onDestroy`; jobs cancelled in `onFinishInputView` | Fixed (needs device check) |
| 10. API key security | Key in `BuildConfig`, sent in URL query | Extractable from APK; can leak in URL logs | Key sent in header; direct key only allowed in debug builds; `GENZ_AI_PROXY_URL` for release + sample proxy in `backend/gemini-proxy` | Partly fixed: you must deploy the proxy for release |
| Result cache by context | Keyed by full text (good) but unbounded-ish, no expiry | Offline/failed results cached forever | LRU + 30 min expiry, keys include normalized sentence + mode, failed/offline results not cached | Fixed, unit-tested |
| Multi-word expressions | Only 9 hard-coded phrases | "spill the tea", "i'm cooked", "lock in"... in the DB were never matched | Phrases loaded from the database | Fixed |
| Emoji interpretation | Fixed meanings | 💀 always "laughing", 😭 always "crying with laughter" | `EmojiProcessor.interpret()` reads the sentence (laughter / shock / praise / stress / cute / literal) | Fixed, unit-tested |
| No automatic replacement | Tapping a chip replaced the typed word with its full form | Edited the message without an explicit edit action | Tapping a chip now opens the explanation; inserting text stays an explicit button | Fixed |
| Privacy: password fields | Detection ran everywhere | Could read password fields | Disabled for password/OTP fields and `IME_FLAG_NO_PERSONALIZED_LEARNING` | Fixed (needs device check) |
| Honest AI / offline state | Not shown | User couldn't tell when text was sent | `AiStatus` shown in Explain view (used Gemini / offline / not configured / rate limited / failed) | Fixed |
| Clipboard chip | Explained the 30-char *preview* | Truncated text was explained | Explains the full clipboard text | Fixed |

## 3. Processing flow (after)

```text
Live typing (every keystroke)                         ✨ Explain (user tap)
  onUpdateSelection                                      text before + after cursor (≤500 chars)
    → cancel previous job, debounce 200 ms                 → ResultCache (key = normalized text + mode)
    → current sentence before cursor (≤200 chars)          → SlangDetector.detect (per sentence)
    → live cache (per sentence)                            → ContextResolver / EmojiProcessor
    → SlangDetector.detect → ContextResolver                → AiFallbackPolicy
    → drop LITERAL, show ≤3 chips (never network)              confident  → local plain English
                                                               uncertain/unknown
                                                                 → AI configured? → Gemini (proxy or debug key)
                                                                     → GeminiResponseParser (validate)
                                                                     → merge (confident local meanings win)
                                                                 → not configured / offline → local result + honest note
                                                           → cache (stable results only) → ExplainView
```

Database: `MessageDecoder → SlangLookup (SlangRepository) → SlangDao → SlangDatabase (Room)`.

## 4. Files

New: `core/database/SlangLookup.kt`, `core/decoder/AiFallbackPolicy.kt`, `core/detection/CommonWords.kt`,
`core/detection/InlineGlosses.kt`, `core/ai/AiInterpreter.kt`, `core/ai/GeminiResponseParser.kt`,
`di/AppServices.kt`, `assets/common_words_en.txt`, `backend/gemini-proxy/*`, unit tests in `app/src/test/java/com/example/core/`.

Changed: `ContextResolver`, `SlangDetector`, `MessageDecoder`, `GeminiAIClient`, `ResultCache`,
`EmojiProcessor`, `Tokenizer`, `SlangRepository`, `SlangDatabase`, `SlangDao`, `DefaultSlangData`
(+ fire, sick, 🥶), `DetectedTerm`, `DecodeResult`, `GenzDecodeInputMethodService`, `MainViewModel`,
`KeyboardView`, `SuggestionBar`, `ExplainView`, `GreetingScreenshotTest`, `.env.example`, `.gitignore`,
`app/build.gradle.kts`, `gradle/libs.versions.toml`.

## 5. Verification done

- The decoding logic (`com.example.core`, everything except `SlangDatabase`) was compiled with Kotlin
  2.2.10 on the JVM, with Room annotations stubbed, and the unit tests were run: **41 tests, 0 failures**
  (the 36 new tests plus the existing `TextProcessingUnitTest`).
- The full Android build (`./gradlew assembleDebug`) could **not** be run in the environment used for
  these changes, because Google's Maven repository and the Android SDK download were blocked. The
  keyboard service, Compose UI and Room wiring were reviewed by hand but not compiled.

## 6. Still needs testing on a real device

1. `./gradlew assembleDebug testDebugUnitTest` in Android Studio (first full compile of the UI changes).
2. Enable the keyboard and type in WhatsApp / Instagram / Telegram / Discord.
3. Rapid typing: chips must never flicker to an older sentence's result.
4. Password and OTP fields: no chips, Explain doesn't read the field.
5. Switching apps / fields, closing and reopening the keyboard: no stale chips or explanation.
6. Explain with AI configured (debug key), without it, and in airplane mode.
7. Memory use after long sessions (Android Studio profiler).
8. Measure real response times (none are claimed here).
