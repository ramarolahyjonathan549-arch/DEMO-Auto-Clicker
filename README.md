# DEMO Auto Clicker

Android Accessibility demo project. It opens a configured app component and, while the target app is visible, looks for an exact text/content-description match and clicks its clickable node after the configured delay.

## Build
GitHub Actions workflow builds a debug APK on pushes to `main` and via Actions > Build DEMO Auto Clicker APK > Run workflow.

## Use
1. Install the APK.
2. Open DEMO Auto Clicker and enable its Accessibility service in Android Settings.
3. Enter app component (example: `com.demo/.Main`), exact button text, and delay.
4. Tap START. Tap STOP to cancel.

Accessibility may not expose all app controls. The service only clicks a node whose text or content description exactly matches the configured value. Keep the target app visible while the service operates. Android requires enabling Accessibility separately on each phone.

## Notes
This is a starter project. It does not read Termux `.env` automatically; configure values in the app UI for this first build. Do not use it to bypass security prompts or automate actions without permission.
