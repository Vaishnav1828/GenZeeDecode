<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Run and deploy your AI Studio app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/66de526f-3425-47e2-a0c2-c7e93f013769

## Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)


1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device
7. If you have already published your app in AI Studio, please [request upload key reset](https://support.google.com/googleplay/android-developer/answer/9842756#zippy=%2Crequest-an-upload-key-reset) in Google Play Console.

## How GenzDecode decides what a word means

GenzDecode is local-first. While you type, the keyboard looks at the sentence you are writing
(not just the last word) and uses on-device rules to tell literal from slang uses
("I cooked dinner" vs "Bro cooked in that match"). Gemini is only asked when a word is genuinely
unclear or unknown, and only when you press **✨ Explain**. Details, the audit and what still needs
device testing: [docs/SPEC_ALIGNMENT.md](docs/SPEC_ALIGNMENT.md).

### AI setup (optional; the keyboard works offline without it)

- **Debug builds:** put `GEMINI_API_KEY=...` in `.env` (git-ignored). Never commit it.
- **Release builds:** the key is ignored. Deploy the proxy in `backend/gemini-proxy/` and set
  `GENZ_AI_PROXY_URL` in `.env`, so the key stays on your server and is not inside the APK.

### Tests

`./gradlew testDebugUnitTest` runs the unit tests, including context tests for cooked, ate, tea,
cap, fire, sick, mid and emoji, and tests that known slang never triggers a Gemini call.

The common-word list in `app/src/main/assets/common_words_en.txt` comes from
[wordfreq](https://github.com/rspeer/wordfreq) (data licensed CC BY-SA 4.0).
