# Expressive starter

A minimal Compose app that boots into the component gallery - the fastest way
to see every component in `../components/` running on your own theme, and the
skeleton to copy when starting a new app.

## Layout

```
starter/
  app/build.gradle.kts   # adds ../../components as a source dir (one copy)
  app/src/main/java/com/lordreset/fnb58/MainActivity.kt  # gallery host
  app/src/main/java/com/lordreset/fnb58/{data,protocol,ui/theme}/  # support code
  app/src/main/res/      # drawables + fonts the components use
  app/src/test/          # AdaptiveLayoutTest (reflow rules)
```

The component library is NOT copied into the starter: the app module adds
`../../components` as a Kotlin source dir, so there is exactly one copy of
every component in the repo and the starter always builds the latest.

## Use

```sh
# open in Android Studio, or:
ANDROID_HOME=$HOME/Android/Sdk ./gradlew :app:assembleDebug
ANDROID_HOME=$HOME/Android/Sdk ./gradlew :app:testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Scaffold a new app

1. Copy this folder, rename `applicationId`/`namespace` (all component
   packages are `com.lordreset.fnb58.*` - rename them too, or keep the
   namespace and only change `applicationId`).
2. Keep `../../components` as a srcDir (or vendor the folder if the new repo
   is standalone).
3. Replace `MainActivity` with your first screen; keep the gallery behind a
   debug flag (`BuildConfig.DEBUG` or a 7-tap version row) while you build.

## Verified

- `:app:assembleDebug` - BUILD SUCCESSFUL
- `:app:testDebugUnitTest` - 4 tests, 0 failures (AdaptiveLayoutTest)
- Installed and launched on a Pixel 9 (`com.lordreset.starter`): the gallery
  is on screen (dark theme, dynamic color), no crash in logcat
