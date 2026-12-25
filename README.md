# BikeShare

![kotlin-version](https://img.shields.io/badge/dynamic/toml?url=https%3A%2F%2Fraw.githubusercontent.com%2Fjoreilly%2FBikeShare%2Fmain%2Fgradle%2Flibs.versions.toml&query=%24.versions.kotlin&label=kotlin&logo=kotlin&color=blue)

Compose Multiplatform and SwiftUI based Kotlin Multiplatform sample project (based on [CityBikes API](http://api.citybik.es/v2/)).  Uses [Circuit](https://github.com/slackhq/circuit) and [kotlin-inject](https://github.com/evant/kotlin-inject).

Running on
* iOS (SwiftUI)
* Android (Jetpack Compose)
* Desktop (Compose for Desktop)
* Web (Wasm based Compose for Web)
* Swift Executable Package

Related posts:
* [Using Kodein-DB NoSQL database in a Kotlin Multiplatform project](https://johnoreilly.dev/posts/kodein-db-multiplatform/)
* [Exploring use of StateFlow in a Kotlin Multiplatform project](https://johnoreilly.dev/posts/state-flow-multiplatform/)
* [Creating SwiftUI Multiplatform project (iOS and macOS) that consumes shared Kotlin Multiplatform non-UI code!](https://johnoreilly.dev/posts/swiftui-multiplatform-kotlin-multiplatform/)
* [Using SwiftUI and Compose to develop App Widgets on iOS and Android](https://johnoreilly.dev/posts/ios-android-widget-kmp/)
* [Bridging the gap between Swift 5.5 concurrency and Kotlin Coroutines with KMP-NativeCoroutines](https://johnoreilly.dev/posts/kmp-native-coroutines/)
* [Creating a Swift command line app that consumes Kotlin Multiplatform code - Part 2](https://johnoreilly.dev/posts/swift-command-line-kotlin-multiplatform-part2/)
* [Using kotlin-inject in a Kotlin/Compose Multiplatform project](https://johnoreilly.dev/posts/kotlin-inject-kmp/)
* [Using Circuit with kotlin-inject in a Kotlin/Compose Multiplatform project](https://johnoreilly.dev/posts/circuit-cmp-kmp/)

## Building and running

Requires JDK 17+ and a recent Android Studio release with AGP 9.x support (the project uses the new `com.android.kotlin.multiplatform.library` plugin).

* Android: `./gradlew :androidApp:installDebug` (or run the `androidApp` configuration in Android Studio)
* Desktop: `./gradlew :compose-desktop:run`
* Web: `./gradlew :compose-web:wasmJsBrowserDevelopmentRun`
* iOS: open `ios/BikeShare/BikeShare.xcodeproj` in Xcode and run

### Android (Jetpack Compose)

<p>
<img src="/fastlane/metadata/android/en-GB/images/phoneScreenshots/1_stations.png?raw=true" width="24%" alt="Bike stations in Galway, with favourites first" />
<img src="/fastlane/metadata/android/en-GB/images/phoneScreenshots/2_map.png?raw=true" width="24%" alt="Stations on a map" />
<img src="/fastlane/metadata/android/en-GB/images/phoneScreenshots/3_favourites.png?raw=true" width="24%" alt="Favourite networks above the list of countries" />
<img src="/fastlane/metadata/android/en-GB/images/phoneScreenshots/4_dark.png?raw=true" width="24%" alt="Stations in dark mode" />
</p>

### iOS (SwiftUI)

<img src="/art/screenshot_ios_swiftui.png?raw=true" width="75%" alt="BikeShare on iOS: list of countries, bike stations in Galway, and the stations on a map" />

### Desktop (Compose for Desktop)

![BikeShare running on desktop (Compose for Desktop)](/art/screenshot_desktop.png?raw=true )

### Web (Wasm based Compose for Web)

![BikeShare running in the browser (Wasm based Compose for Web)](/art/screenshot_web.png?raw=true )

Note that this makes use of https://github.com/Shusshu/android-flags for flag images shown.


### UI tests

There's a [Maestro](https://maestro.mobile.dev/) UI test flow shared by the Android and iOS clients, run by CI on
an emulator and a simulator (e.g. `maestro test -e APP_ID=dev.johnoreilly.bikeshare maestro/BikeShare.flow`).

## Full set of Kotlin Multiplatform/Compose/SwiftUI samples

*  PeopleInSpace (https://github.com/joreilly/PeopleInSpace)
*  GalwayBus (https://github.com/joreilly/GalwayBus)
*  Confetti (https://github.com/joreilly/Confetti)
*  BikeShare (https://github.com/joreilly/BikeShare)
*  FantasyPremierLeague (https://github.com/joreilly/FantasyPremierLeague)
*  ClimateTrace (https://github.com/joreilly/ClimateTraceKMP)
*  GeminiKMP (https://github.com/joreilly/GeminiKMP)
*  MortyComposeKMM (https://github.com/joreilly/MortyComposeKMM)
*  StarWars (https://github.com/joreilly/StarWars)
*  WordMasterKMP (https://github.com/joreilly/WordMasterKMP)
*  Chip-8 (https://github.com/joreilly/chip-8)
