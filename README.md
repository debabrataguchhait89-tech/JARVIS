# JARVIS AI Android app

## Included
- Android Java source project
- Gemini API integration (Gemini 2.5 Flash endpoint)
- Speech-to-text using Android SpeechRecognizer
- Spoken replies using Android TextToSpeech
- Bengali, Hindi and English: asks Gemini to reply in the user's language
- GitHub Actions workflow to build a debug APK

## Build on GitHub using your phone
1. Create a GitHub repository.
2. Upload all files and folders from this project to the repository.
3. Open the repository's Actions tab.
4. Select "Build JARVIS APK" and run the workflow (or push to `main`).
5. Open the completed workflow run and download the `JARVIS-debug-APK` artifact.
6. Extract the ZIP and install `app-debug.apk` on your Android phone.

## First launch
Tap Settings and paste your Gemini API key. Create/manage your key at https://aistudio.google.com/app/apikey.
The key is saved in the app's private preferences on your phone. Do not share the APK with a key embedded in it.

## Voice note
This starter uses the Android device's installed Text-to-Speech voice, set to an English India locale and a lower pitch. Actual male voice availability depends on the TTS engine installed on the phone. ElevenLabs is not connected in this starter; adding it requires an ElevenLabs API key and voice ID, and should be done in a later secured integration.

## Important
This project is a starter build, not a fully production-hardened assistant. Gemini API access, quotas and model availability depend on Google's current service and account settings. The Android speech recognizer may require an internet connection or an installed speech service.
