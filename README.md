# REVL v1.0.0 — Native Android

REVL is a Kotlin + Jetpack Compose Android utility hub with a black / neon-red interface and an animated splash screen.

## Platform
- Minimum Android: 12 (API 31)
- Compile / target SDK: 36 (Android 16)
- Java: 17
- Kotlin + Jetpack Compose + Material 3

## Included modules (50)
AI Repair, Ghost Screen, Pixel Studio, AI Assistant, Live Monitor, Theme Engine, Animation Lab, Icon Forge, App Analyzer, Storage Visualizer, Battery Insight, RAM Monitor, Network Radar, File Converter, Color Extractor, Font Preview, Icon Pack Maker, Wallpaper Lab, QR Scanner, QR Generator, Clipboard Manager, Screenshot Editor, Mini Code Editor, Widget Builder, Privacy Dashboard, Notification Hub, Gesture Lab, Device Benchmark, Sensor Dashboard, Holo Dashboard, AI Command Center, Live Universe, Password Generator, Unit Converter, Text Tools, Stopwatch, Timer, Flashlight, Level Meter, Sound Recorder, Quick Notes, Todo List, Calculator, Calendar, Contacts, Share Hub, Web Launcher, System Info, App Settings, Backup Guide.

## Build
Open the project in Android Studio with JDK 17 and Android SDK 36, or push to GitHub. `.github/workflows/android.yml` builds a debug APK on every push to `main` and on manual workflow dispatch. The APK is uploaded as a workflow artifact.

## Functional scope and permissions
The app includes working local utilities and Android system integrations where public Android APIs allow them: device/RAM/storage/battery/network information, sensor inventory, text tools, clipboard copy/paste, password generation, CPU micro-benchmark, animated visual panels, theme switching, share sheet, file/image picker, and shortcuts to relevant Android settings.

Some modules are intentionally limited by Android platform boundaries or require a companion app / additional implementation: a real QR camera scanner/generator, live notification contents, global gesture/overlay control, system flashlight toggle, full image editing/export, full backup, full calculator expression engine, and hosted AI responses. The current AI assistant is local command routing; no cloud AI key is bundled. Ghost Screen and Holo Dashboard are in-app visual simulations, not system overlays. No module silently bypasses Android permissions.

## Notes
- This is a development baseline, not a claim that every advanced feature is production-complete.
- Test on a physical Android 12–16 device before release.
