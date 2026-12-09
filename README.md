<!-- Generated from readme.yml by LukeNeedham/ci-workflows (docs/readme.md). Edit readme.yml, not this file. -->
<p align="center">
  <img src="app-icon.png" width="128" alt="BikeMode icon">
</p>

# BikeMode

Hands-free voice control for music, maps and Signal while cycling with wired earphones.

## Description

BikeMode keeps a Pixel 5 awake, pure black and touch-proof in your pocket while you ride with wired USB-C earphones, so that voice
actions work without fighting the lock screen or shouting a wake word over the wind.

Press the button on your earphones once to start recording and again to stop. What you said is understood on the device: pause or
resume the music, play a song in Spotify, start bicycling directions in Google Maps to a place or a person from your own list of names,
or record a Signal voice message, listen to it and send it by voice. Anything else is sent as text to a language model of your choice,
and the answer is read aloud. Unplugging the earphones always ends Bike Mode at once.

## Screenshots

<img src="docs/screenshots/01-SettingsPage.png" width="240" alt="Settings Page">

## Getting started as a user

1. Install the latest build from the [AppHub](https://www.lukeneedham.com/apphub) app, or download the APK from the [Releases](https://github.com/LukeNeedham/BikeMode/releases) page.
2. Plug in wired USB-C earphones and open the app.
3. Grant the permissions listed on the first page: microphone, notification access (to control Spotify), the accessibility service and display over other apps (only for sending Signal voice messages) and unrestricted battery use.
4. Add your names and places, one per line, for example judith, judy = Judith Smith | 1 Example Road, Town.
5. Optionally add a chat completions endpoint, model and key for open questions.
6. Tap Start Bike Mode. To leave it, unplug the earphones, or hold two fingers on the screen for three seconds.

Requires Android 6.0 (API 23) or newer.

## Getting started as a developer

Requirements: JDK 17 and the Android SDK (platform 36), for example through Android Studio.

```
git clone https://github.com/LukeNeedham/BikeMode.git
cd BikeMode
./gradlew assembleDebug    # the APK is in app/build/outputs/apk/debug/
./gradlew test             # unit tests
```

Every pull request is built by CI, which comments on it with a link to install the APK.

Like all my apps, it follows the shared architecture and conventions (single activity, Jetpack Compose, Navigation 3, MVVM with every page split into a `Page` and a `PageContent`, Koin): see [ci-workflows](https://github.com/LukeNeedham/ci-workflows/blob/main/docs/new-app.md).

The accessibility service only works on Signal, and only while a voice message is being sent. Signal has no API for voice messages: the
recording is shared to Signal as an audio file and the service picks the contact and taps send, so it depends on the labels in Signal's
screens. On Android 13 and newer, a sideloaded build needs "Allow restricted settings" in the app info before the service can be enabled.
The headset button is read as a media key in the activity: every key pressed in Bike Mode is written to the debug logs.

## License

All rights reserved. See [LICENSE](LICENSE).
