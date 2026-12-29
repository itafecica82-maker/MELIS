# MELIS 8.0 — Android starter project

Native Java Android project (`com.melis.app`), minimum SDK 26, compile/target SDK 35.

## Build with GitHub Actions
1. Upload the contents of this folder to the root of a GitHub repository.
2. Open the **Actions** tab.
3. Select **Build MELIS Android** and run the workflow, or push to `main`/`master`.
4. Download the `MELIS-8.0-debug-apk` artifact from the completed workflow.

## Current implementation
- Native Android app shell and five screens: Home, Chat, Voice, Code, Settings.
- Local SpeechRecognizer and Android TextToSpeech demo.
- Launches Android Settings.
- GitHub Actions debug APK workflow.

## Not implemented yet
- Cloud AI chat, realtime voice and code generation backend.
- Persistent Room memory / cross-engine synchronization.
- True always-on voice widget.
- Streaming audio and model/provider selection.
- Production-grade Saturn animation and final branded launcher icon.

No API keys are included. Keep provider credentials on a secure backend, never in the APK.
Compilation has not been verified in this environment.
