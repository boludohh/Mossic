# FILES.md

## Purpose

This document describes the repository structure and the responsibility of each project-owned file in the inspected archive. All paths are relative to the repository root (`./`). Descriptions are based on the files and directory organization present in this snapshot.

## Scope

- Only project-owned files are documented, including source code, Android resources, build configuration, native libraries and documentation.
- `.git/`, `third-party/` and `third_party/` are excluded, including their contents.
- Bundled native runtime libraries under `app/src/main/jniLibs/` are included because they are stored in the application module.
- Generated build outputs and files not present in the supplied archive are not listed.

## High-level structure

| Location | Responsibility |
|---|---|
| `.github/workflows/` | GitHub Actions workflows for Android and native builds. |
| `app/` | Android application module, Kotlin source, JNI bridge, native runtime libraries and resources. |
| `branding/` | Source vector artwork and raster exports for the Mossic isotype and horizontal lockups. |
| `app/src/main/kotlin/.../core/` | Shared application infrastructure: data repositories, database, preferences, design system, locale, models, permissions and utilities. |
| `app/src/main/kotlin/.../feature/` | Application features, playback, search, onboarding and library screens. |
| `app/src/main/jni/` | C/C++ JNI bridge between Kotlin and the embedded libmpv engine. |
| `third-party/` | Vendored upstream mpv source, Rubber Band Library source and Android build scripts; excluded from this project-owned file inventory. |
| `app/src/main/jniLibs/` | Prebuilt native shared libraries packaged for supported Android ABIs. |
| `app/src/main/res/` | Android drawable, font, launcher, string and theme resources. |
| `gradle/` | Gradle Wrapper files and centralized dependency version catalog. |

## Playback engine status

Mossic's active playback backend is **libmpv**, integrated through the project's JNI bridge. The previous BASS Audio Library playback backend has been migrated out of the active playback path.

The current integration is organized as follows:

- `app/src/main/kotlin/is/xyz/mpv/MPVLib.kt` exposes the Kotlin-facing JNI API and event/log observer interfaces.
- `app/src/main/jni/` implements native mpv lifecycle management, commands, property access/observation, event dispatch and logging.
- `app/src/main/kotlin/github/boludohh/mossic/feature/playback/engine/MpvPlayerAdapter.kt` adapts libmpv to the Media3 `Player` contract.
- `app/src/main/kotlin/github/boludohh/mossic/feature/playback/service/PlaybackService.kt` owns the Media3 media-library service/session and coordinates Android playback-service responsibilities.

The maintainer reports that the completed backend migration was validated with runtime tests on a physical Android device. This is a project-status statement supplied by the maintainer; the ZIP itself is a static source snapshot and does not contain those runtime test results.

**Migration completion does not mean full libmpv feature coverage.** The application currently integrates the functionality exposed by its own Kotlin/JNI adapter and playback flow; it does not claim to expose or implement every capability available in libmpv.

Tempo, independent pitch and vinyl-style processing are implemented at the engine/preference layer:

- `MpvPlayerAdapter` maps tempo to mpv's `speed` property, independent pitch to mpv's `pitch` property, and vinyl-style mode to disabling `audio-pitch-correction`.
- `AppPreferences` persists tempo, pitch in semitones and vinyl-mode values.
- `PlaybackService` forwards those persisted values to the engine.
- No user interface exposes these controls yet; functional audio validation is deferred until the playback-processing UI is implemented.

The native build workflow also builds vendored **Rubber Band Library 4.0.0** before mpv. mpv 0.42.0 detects Rubber Band through pkg-config and compiles its `af_rubberband.c` wrapper when the dependency is available. Rubber Band is built from the committed `third-party/rubberband-4.0.0/` source, not downloaded at build time. The current native prefix uses static dependencies, so no separate `librubberband.so` entry is expected in `app/src/main/jniLibs/`.

Rubber Band is available as native engine capability for the next phase, but the app still uses the scaletempo2-based path by default. An application-level equalizer is not implemented.

## Library indexing policy

`AudioRepository` indexes every file MediaStore classifies as music, without a container/codec allowlist. The only content gate is a minimum duration of 5 seconds, read from the MediaStore `DURATION` column. The previous `SupportedAudioFormats` allowlist and the TwedMediaInfo dependency were removed.

## File inventory

### `.github/workflows/`

- **`.github/workflows/build-native.yml`** — Builds the native mpv/FFmpeg runtime libraries, vendored Rubber Band Library dependency and the `libplayer` JNI bridge for the configured Android ABIs, using vendored sources and Android build scripts.
- **`.github/workflows/build.yml`** — Runs the Android application build workflow and publishes its configured CI artifacts.

### `branding/isotype/`

- **`branding/isotype/mossic-isotype.svg`** — Editable vector source for the Mossic standalone isotype.
- **`branding/isotype/mossic-isotype-p.png`** — Raster export of the standalone Mossic isotype.

### `branding/lockups-horizontal/`

- **`branding/lockups-horizontal/mossic-lockup-horizontal.svg`** — Editable vector source for the horizontal Mossic logo lockup.
- **`branding/lockups-horizontal/mossic-lockup-horizontal-p.png`** — Raster export of the horizontal Mossic logo lockup.
- **`branding/lockups-horizontal/mossic-lockup-horizontal-background.svg`** — Editable vector source for the horizontal lockup variant with its background treatment.
- **`branding/lockups-horizontal/mossic-lockup-horizontal-background-p.png`** — Raster export of the horizontal lockup variant with its background treatment.

### Repository root

- **`.gitignore`** — Lists files and directories that Git should leave untracked.
- **`LICENSE`** — Contains the project license terms.
- **`README.md`** — Introduces Mossic, explains its purpose, features, setup, build requirements and project usage.
- **`build.gradle.kts`** — Configures build gradle for the Gradle build, dependency catalog or project build environment.
- **`gradle.properties`** — Configures gradle for the Gradle build, dependency catalog or project build environment.
- **`gradlew`** — Gradle Wrapper launcher script for this operating system.
- **`gradlew.bat`** — Gradle Wrapper launcher script for this operating system.
- **`settings.gradle.kts`** — Configures settings gradle for the Gradle build, dependency catalog or project build environment.

### `app/`

- **`app/build.gradle.kts`** — Configures build gradle for the Gradle build, dependency catalog or project build environment.
- **`app/proguard-rules.pro`** — Contains R8/ProGuard rules applied during optimized Android builds.

### `app/keystore/`

- **`app/keystore/.gitkeep`** — Keeps this otherwise empty directory present in version control.

### `app/src/main/`

- **`app/src/main/AndroidManifest.xml`** — Declares the Android application, components, permissions, launcher configuration and media playback service.

### `app/src/main/jni/`

- **`app/src/main/jni/Android.mk`** — Defines the Android NDK module build configuration for the JNI/native sources.
- **`app/src/main/jni/Application.mk`** — Configures NDK application-wide build settings such as target ABIs and native toolchain options.
- **`app/src/main/jni/event.cpp`** — Runs the native mpv event loop and forwards property changes, mpv events and log messages to the Kotlin-facing `MPVLib` callbacks.
- **`app/src/main/jni/event.h`** — Declares interfaces and types used by the native mpv event handling implementation.
- **`app/src/main/jni/globals.h`** — Declares shared native state and global references used by the JNI bridge.
- **`app/src/main/jni/jni_utils.cpp`** — Implements JNI helper routines used to convert values and interact with the Java/Kotlin runtime.
- **`app/src/main/jni/jni_utils.h`** — Declares JNI helper routines shared by the native bridge source files.
- **`app/src/main/jni/log.cpp`** — Implements native logging helpers and forwards native diagnostics to Android logging.
- **`app/src/main/jni/log.h`** — Declares native logging helpers used by the JNI implementation.
- **`app/src/main/jni/main.cpp`** — Implements the main JNI entry points for creating, initializing, controlling and destroying the embedded mpv instance; it also prepares the Android/FFmpeg JNI environment.
- **`app/src/main/jni/property.cpp`** — Implements JNI accessors for typed mpv properties, string options, property observation and node-valued property retrieval.

### `app/src/main/jniLibs/arm64-v8a/`

- **`app/src/main/jniLibs/arm64-v8a/libavcodec.so`** — Bundled native shared library `libavcodec.so` for the `arm64-v8a` ABI; provides the avcodec runtime component used by the application.
- **`app/src/main/jniLibs/arm64-v8a/libavdevice.so`** — Bundled native shared library `libavdevice.so` for the `arm64-v8a` ABI; provides the avdevice runtime component used by the application.
- **`app/src/main/jniLibs/arm64-v8a/libavfilter.so`** — Bundled native shared library `libavfilter.so` for the `arm64-v8a` ABI; provides the avfilter runtime component used by the application.
- **`app/src/main/jniLibs/arm64-v8a/libavformat.so`** — Bundled native shared library `libavformat.so` for the `arm64-v8a` ABI; provides the avformat runtime component used by the application.
- **`app/src/main/jniLibs/arm64-v8a/libavutil.so`** — Bundled native shared library `libavutil.so` for the `arm64-v8a` ABI; provides the avutil runtime component used by the application.
- **`app/src/main/jniLibs/arm64-v8a/libc++_shared.so`** — Bundled native shared library `libc++_shared.so` for the `arm64-v8a` ABI; provides the c++_shared runtime component used by the application.
- **`app/src/main/jniLibs/arm64-v8a/libmpv.so`** — Bundled native shared library `libmpv.so` for the `arm64-v8a` ABI; provides the mpv runtime component used by the application.
- **`app/src/main/jniLibs/arm64-v8a/libplayer.so`** — Bundled native shared library `libplayer.so` for the `arm64-v8a` ABI; provides the player runtime component used by the application.
- **`app/src/main/jniLibs/arm64-v8a/libswresample.so`** — Bundled native shared library `libswresample.so` for the `arm64-v8a` ABI; provides the swresample runtime component used by the application.
- **`app/src/main/jniLibs/arm64-v8a/libswscale.so`** — Bundled native shared library `libswscale.so` for the `arm64-v8a` ABI; provides the swscale runtime component used by the application.

### `app/src/main/jniLibs/armeabi-v7a/`

- **`app/src/main/jniLibs/armeabi-v7a/libavcodec.so`** — Bundled native shared library `libavcodec.so` for the `armeabi-v7a` ABI; provides the avcodec runtime component used by the application.
- **`app/src/main/jniLibs/armeabi-v7a/libavdevice.so`** — Bundled native shared library `libavdevice.so` for the `armeabi-v7a` ABI; provides the avdevice runtime component used by the application.
- **`app/src/main/jniLibs/armeabi-v7a/libavfilter.so`** — Bundled native shared library `libavfilter.so` for the `armeabi-v7a` ABI; provides the avfilter runtime component used by the application.
- **`app/src/main/jniLibs/armeabi-v7a/libavformat.so`** — Bundled native shared library `libavformat.so` for the `armeabi-v7a` ABI; provides the avformat runtime component used by the application.
- **`app/src/main/jniLibs/armeabi-v7a/libavutil.so`** — Bundled native shared library `libavutil.so` for the `armeabi-v7a` ABI; provides the avutil runtime component used by the application.
- **`app/src/main/jniLibs/armeabi-v7a/libc++_shared.so`** — Bundled native shared library `libc++_shared.so` for the `armeabi-v7a` ABI; provides the c++_shared runtime component used by the application.
- **`app/src/main/jniLibs/armeabi-v7a/libmpv.so`** — Bundled native shared library `libmpv.so` for the `armeabi-v7a` ABI; provides the mpv runtime component used by the application.
- **`app/src/main/jniLibs/armeabi-v7a/libplayer.so`** — Bundled native shared library `libplayer.so` for the `armeabi-v7a` ABI; provides the player runtime component used by the application.
- **`app/src/main/jniLibs/armeabi-v7a/libswresample.so`** — Bundled native shared library `libswresample.so` for the `armeabi-v7a` ABI; provides the swresample runtime component used by the application.
- **`app/src/main/jniLibs/armeabi-v7a/libswscale.so`** — Bundled native shared library `libswscale.so` for the `armeabi-v7a` ABI; provides the swscale runtime component used by the application.

### `app/src/main/kotlin/github/boludohh/mossic/`

- **`app/src/main/kotlin/github/boludohh/mossic/TwedMusicApp.kt`** — Defines the Android Application entry point and process-level application initialization.

### `app/src/main/kotlin/github/boludohh/mossic/core/data/remote/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/data/remote/DeezerClient.kt`** — Encapsulates remote Deezer requests used to retrieve artist-related information.

### `app/src/main/kotlin/github/boludohh/mossic/core/data/repository/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/data/repository/ArtistImageRepository.kt`** — Provides access to locally cached artist images and their retrieval/storage operations.
- **`app/src/main/kotlin/github/boludohh/mossic/core/data/repository/AudioRepository.kt`** — Coordinates access to the device audio library and synchronization of indexed tracks, applying the minimum-duration indexing policy.
- **`app/src/main/kotlin/github/boludohh/mossic/core/data/repository/CoverRepository.kt`** — Extracts and manages cached album/track cover artwork.
- **`app/src/main/kotlin/github/boludohh/mossic/core/data/repository/PlaybackHistoryRepository.kt`** — Provides persistence access for playback history and listening records.
- **`app/src/main/kotlin/github/boludohh/mossic/core/data/repository/PlaylistRepository.kt`** — Provides data operations for persisted playlists and their tracks.

### `app/src/main/kotlin/github/boludohh/mossic/core/database/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/database/AppDatabase.kt`** — Defines the Room database and registers its entities and DAOs.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/ArtistDao.kt`** — Implements the ArtistDao component in the database area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/ArtistEntity.kt`** — Implements the ArtistEntity component in the database area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/PlayStatsDao.kt`** — Implements the PlayStatsDao component in the database area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/PlayStatsEntity.kt`** — Implements the PlayStatsEntity component in the database area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/PlaylistDao.kt`** — Implements the PlaylistDao component in the database area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/PlaylistEntity.kt`** — Implements the PlaylistEntity component in the database area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/PlaylistSongEntity.kt`** — Implements the PlaylistSongEntity component in the database area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/SongDao.kt`** — Implements the SongDao component in the database area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/SongEntity.kt`** — Implements the SongEntity component in the database area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/core/datastore/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/datastore/AppPreferences.kt`** — Stores and exposes application preferences through DataStore, including setup state, theme, language, last-scan timestamp and playback audio-processing settings.

### `app/src/main/kotlin/github/boludohh/mossic/core/designsystem/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/EdgeToEdge.kt`** — Implements the EdgeToEdge component in the designsystem area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/core/designsystem/components/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/components/PlaylistRow.kt`** — Implements the PlaylistRow component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/components/TrackRow.kt`** — Implements the TrackRow component in the components area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/Color.kt`** — Implements the Color component in the theme area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/MossicColors.kt`** — Implements the MossicColors component in the theme area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/Theme.kt`** — Implements the Theme component in the theme area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/ThemeMode.kt`** — Implements the ThemeMode component in the theme area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/ThemeSwitcher.kt`** — Implements the ThemeSwitcher component in the theme area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/Type.kt`** — Implements the Type component in the theme area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/core/locale/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/locale/LocaleEntryPoint.kt`** — Implements the LocaleEntryPoint component in the locale area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/core/locale/LocaleManager.kt`** — Resolves the selected locale, applies Android configuration and handles RTL layout direction.

### `app/src/main/kotlin/github/boludohh/mossic/core/model/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/model/Album.kt`** — Defines the domain model representing a music album.
- **`app/src/main/kotlin/github/boludohh/mossic/core/model/Playlist.kt`** — Defines the domain model representing a playlist and its contents.
- **`app/src/main/kotlin/github/boludohh/mossic/core/model/Song.kt`** — Defines the domain model for a music track and its metadata.

### `app/src/main/kotlin/github/boludohh/mossic/core/permissions/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/permissions/PermissionHandler.kt`** — Centralizes checks and requests for the Android permissions required by Mossic.

### `app/src/main/kotlin/github/boludohh/mossic/core/util/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/util/FileDescriptorHelper.kt`** — Provides scoped helpers for opening files as file descriptors and safely using them.

### `app/src/main/kotlin/github/boludohh/mossic/di/`

- **`app/src/main/kotlin/github/boludohh/mossic/di/DatabaseModule.kt`** — Provides database dependencies to the dependency-injection graph.

### `app/src/main/kotlin/github/boludohh/mossic/feature/main/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/main/MainActivity.kt`** — Hosts the main application activity and its Compose content.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/main/MainScreen.kt`** — Composes the main app shell, navigation destinations and shared playback UI.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/main/NavTab.kt`** — Defines the main navigation destinations/tabs.

### `app/src/main/kotlin/github/boludohh/mossic/feature/main/components/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/main/components/BottomNavigationPanel.kt`** — Implements the BottomNavigationPanel component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/main/components/TopActionBar.kt`** — Implements the TopActionBar component in the components area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/LoadingScreen.kt`** — Implements the LoadingScreen component in the onboarding area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/LoadingViewModel.kt`** — Implements the LoadingViewModel component in the onboarding area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/OnboardingActivity.kt`** — Implements the OnboardingActivity component in the onboarding area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/SetupScreen.kt`** — Implements the SetupScreen component in the onboarding area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/SetupViewModel.kt`** — Implements the SetupViewModel component in the onboarding area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/WelcomeScreen.kt`** — Implements the WelcomeScreen component in the onboarding area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/components/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/components/CapsuleButton.kt`** — Implements the CapsuleButton component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/components/FloatingIconsBackground.kt`** — Implements the FloatingIconsBackground component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/components/SetupCard.kt`** — Implements the SetupCard component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/components/TypewriterText.kt`** — Implements the TypewriterText component in the components area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/feature/playback/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/PlaybackController.kt`** — Connects the app to the Media3 MediaController and exposes playback state and controls to the UI layer.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/SongMediaItems.kt`** — Converts Mossic song models into Media3 MediaItem instances and carries the metadata needed by the playback session.

### `app/src/main/kotlin/github/boludohh/mossic/feature/playback/engine/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/engine/MpvPlayerAdapter.kt`** — Adapts the native libmpv playback engine to Media3's `Player`/`SimpleBasePlayer` contract, translates engine state/events for the Android media session and maps audio-processing settings onto mpv properties.

### `app/src/main/kotlin/github/boludohh/mossic/feature/playback/service/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/service/PlaybackService.kt`** — Hosts the media playback session/service, owns the player adapter, coordinates playback-related service behavior and forwards persisted audio-processing settings to the engine.

### `app/src/main/kotlin/github/boludohh/mossic/feature/playback/ui/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/ui/MiniPlayer.kt`** — Implements the compact playback surface displayed within the main app navigation.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/ui/NowPlayingScreen.kt`** — Implements the full Now Playing interface and its playback controls and progress presentation.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/ui/PlayerViewModel.kt`** — Combines playback controller state and related data into the UI state consumed by playback screens.

### `app/src/main/kotlin/github/boludohh/mossic/feature/search/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/search/SearchScreen.kt`** — Implements the search interface for the local music library.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/search/SearchViewModel.kt`** — Manages search query state and search results for the search feature.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/AlbumDetailScreen.kt`** — Implements the AlbumDetailScreen component in the albums area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/AlbumsScreen.kt`** — Implements the AlbumsScreen component in the albums area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/AlbumsViewModel.kt`** — Implements the AlbumsViewModel component in the albums area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/components/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/components/AlbumCard.kt`** — Implements the AlbumCard component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/components/AlbumDetailTopBar.kt`** — Implements the AlbumDetailTopBar component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/components/AlbumDetailTrackRow.kt`** — Implements the AlbumDetailTrackRow component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/components/AlbumHeroCard.kt`** — Implements the AlbumHeroCard component in the components area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/artists/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/artists/ArtistsScreen.kt`** — Implements the ArtistsScreen component in the artists area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/artists/ArtistsViewModel.kt`** — Implements the ArtistsViewModel component in the artists area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/artists/components/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/artists/components/ArtistCircle.kt`** — Implements the ArtistCircle component in the components area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/HomeScreen.kt`** — Implements the HomeScreen component in the home area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/HomeViewModel.kt`** — Implements the HomeViewModel component in the home area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/HomeAlbumCard.kt`** — Implements the HomeAlbumCard component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/HomeArtistCard.kt`** — Implements the HomeArtistCard component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/HomeRecentTrackRow.kt`** — Implements the HomeRecentTrackRow component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/HomeSectionHeader.kt`** — Implements the HomeSectionHeader component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/HomeTrackCard.kt`** — Implements the HomeTrackCard component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/PlaylistCard.kt`** — Implements the PlaylistCard component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/ResumeCard.kt`** — Implements the ResumeCard component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/ShuffleAllButton.kt`** — Implements the ShuffleAllButton component in the components area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/StatsPanel.kt`** — Implements the StatsPanel component in the components area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/playlist/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/playlist/PlaylistScreen.kt`** — Implements the PlaylistScreen component in the playlist area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/playlist/PlaylistViewModel.kt`** — Implements the PlaylistViewModel component in the playlist area of the application.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/tracks/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/tracks/TracksScreen.kt`** — Implements the TracksScreen component in the tracks area of the application.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/tracks/TracksViewModel.kt`** — Implements the TracksViewModel component in the tracks area of the application.

### `app/src/main/kotlin/is/xyz/mpv/`

- **`app/src/main/kotlin/is/xyz/mpv/MPVLib.kt`** — Loads the `mpv` and `player` native libraries and declares the Kotlin-facing JNI API for mpv lifecycle, commands, typed properties, property observation, events and log callbacks.

### `app/src/main/res/drawable/`

- **`app/src/main/res/drawable/ic_album_filled.xml`** — Android vector/adaptive icon resource used for the album filled visual asset.
- **`app/src/main/res/drawable/ic_album_outline.xml`** — Android vector/adaptive icon resource used for the album outline visual asset.
- **`app/src/main/res/drawable/ic_app_logo.xml`** — Android vector/adaptive icon resource used for the app logo visual asset.
- **`app/src/main/res/drawable/ic_arrow_back_ios.xml`** — Android vector/adaptive icon resource used for the arrow back ios visual asset.
- **`app/src/main/res/drawable/ic_arrow_forward_ios.xml`** — Android vector/adaptive icon resource used for the arrow forward ios visual asset.
- **`app/src/main/res/drawable/ic_artist_filled.xml`** — Android vector/adaptive icon resource used for the artist filled visual asset.
- **`app/src/main/res/drawable/ic_artist_outline.xml`** — Android vector/adaptive icon resource used for the artist outline visual asset.
- **`app/src/main/res/drawable/ic_battery_full.xml`** — Android vector/adaptive icon resource used for the battery full visual asset.
- **`app/src/main/res/drawable/ic_block_outline.xml`** — Android vector/adaptive icon resource used for the block outline visual asset.
- **`app/src/main/res/drawable/ic_bluetooth.xml`** — Android vector/adaptive icon resource used for the bluetooth visual asset.
- **`app/src/main/res/drawable/ic_brightness3_filled.xml`** — Android vector/adaptive icon resource used for the brightness3 filled visual asset.
- **`app/src/main/res/drawable/ic_cancel_filled.xml`** — Android vector/adaptive icon resource used for the cancel filled visual asset.
- **`app/src/main/res/drawable/ic_check.xml`** — Android vector/adaptive icon resource used for the check visual asset.
- **`app/src/main/res/drawable/ic_check_circle_filled.xml`** — Android vector/adaptive icon resource used for the check circle filled visual asset.
- **`app/src/main/res/drawable/ic_chevron_left.xml`** — Android vector/adaptive icon resource used for the chevron left visual asset.
- **`app/src/main/res/drawable/ic_chevron_right.xml`** — Android vector/adaptive icon resource used for the chevron right visual asset.
- **`app/src/main/res/drawable/ic_circle_filled.xml`** — Android vector/adaptive icon resource used for the circle filled visual asset.
- **`app/src/main/res/drawable/ic_code.xml`** — Android vector/adaptive icon resource used for the code visual asset.
- **`app/src/main/res/drawable/ic_dark_mode_filled.xml`** — Android vector/adaptive icon resource used for the dark mode filled visual asset.
- **`app/src/main/res/drawable/ic_earbud2_filled.xml`** — Android vector/adaptive icon resource used for the earbud2 filled visual asset.
- **`app/src/main/res/drawable/ic_edit_audio.xml`** — Android vector/adaptive icon resource used for the edit audio visual asset.
- **`app/src/main/res/drawable/ic_equalizer.xml`** — Android vector/adaptive icon resource used for the equalizer visual asset.
- **`app/src/main/res/drawable/ic_favorite_filled.xml`** — Android vector/adaptive icon resource used for the favorite filled visual asset.
- **`app/src/main/res/drawable/ic_favorite_outline.xml`** — Android vector/adaptive icon resource used for the favorite outline visual asset.
- **`app/src/main/res/drawable/ic_folder_filled.xml`** — Android vector/adaptive icon resource used for the folder filled visual asset.
- **`app/src/main/res/drawable/ic_headphones_filled.xml`** — Android vector/adaptive icon resource used for the headphones filled visual asset.
- **`app/src/main/res/drawable/ic_home_filled.xml`** — Android vector/adaptive icon resource used for the home filled visual asset.
- **`app/src/main/res/drawable/ic_home_outline.xml`** — Android vector/adaptive icon resource used for the home outline visual asset.
- **`app/src/main/res/drawable/ic_info_filled.xml`** — Android vector/adaptive icon resource used for the info filled visual asset.
- **`app/src/main/res/drawable/ic_language.xml`** — Android vector/adaptive icon resource used for the language visual asset.
- **`app/src/main/res/drawable/ic_launcher_background.xml`** — Android vector/adaptive icon resource used for the launcher background visual asset.
- **`app/src/main/res/drawable/ic_launcher_foreground.xml`** — Android vector/adaptive icon resource used for the launcher foreground visual asset.
- **`app/src/main/res/drawable/ic_light_mode_filled.xml`** — Android vector/adaptive icon resource used for the light mode filled visual asset.
- **`app/src/main/res/drawable/ic_lyrics_filled.xml`** — Android vector/adaptive icon resource used for the lyrics filled visual asset.
- **`app/src/main/res/drawable/ic_lyrics_outline.xml`** — Android vector/adaptive icon resource used for the lyrics outline visual asset.
- **`app/src/main/res/drawable/ic_menu.xml`** — Android vector/adaptive icon resource used for the menu visual asset.
- **`app/src/main/res/drawable/ic_mode_night_filled.xml`** — Android vector/adaptive icon resource used for the mode night filled visual asset.
- **`app/src/main/res/drawable/ic_more_horiz.xml`** — Android vector/adaptive icon resource used for the more horiz visual asset.
- **`app/src/main/res/drawable/ic_more_vert.xml`** — Android vector/adaptive icon resource used for the more vert visual asset.
- **`app/src/main/res/drawable/ic_music_note2.xml`** — Android vector/adaptive icon resource used for the musnote2 visual asset.
- **`app/src/main/res/drawable/ic_music_note_filled.xml`** — Android vector/adaptive icon resource used for the musnote filled visual asset.
- **`app/src/main/res/drawable/ic_music_note_outline.xml`** — Android vector/adaptive icon resource used for the musnote outline visual asset.
- **`app/src/main/res/drawable/ic_notifications_filled.xml`** — Android vector/adaptive icon resource used for the notifications filled visual asset.
- **`app/src/main/res/drawable/ic_pause_circle_filled.xml`** — Android vector/adaptive icon resource used for the pause circle filled visual asset.
- **`app/src/main/res/drawable/ic_pause_filled.xml`** — Android vector/adaptive icon resource used for the pause filled visual asset.
- **`app/src/main/res/drawable/ic_play_arrow_filled.xml`** — Android vector/adaptive icon resource used for the play arrow filled visual asset.
- **`app/src/main/res/drawable/ic_play_circle_filled.xml`** — Android vector/adaptive icon resource used for the play circle filled visual asset.
- **`app/src/main/res/drawable/ic_playlist_play.xml`** — Android vector/adaptive icon resource used for the playlist play visual asset.
- **`app/src/main/res/drawable/ic_queue_music.xml`** — Android vector/adaptive icon resource used for the queue music visual asset.
- **`app/src/main/res/drawable/ic_repeat.xml`** — Android vector/adaptive icon resource used for the repeat visual asset.
- **`app/src/main/res/drawable/ic_repeat_one.xml`** — Android vector/adaptive icon resource used for the repeat one visual asset.
- **`app/src/main/res/drawable/ic_search.xml`** — Android vector/adaptive icon resource used for the search visual asset.
- **`app/src/main/res/drawable/ic_security.xml`** — Android vector/adaptive icon resource used for the security visual asset.
- **`app/src/main/res/drawable/ic_settings_filled.xml`** — Android vector/adaptive icon resource used for the settings filled visual asset.
- **`app/src/main/res/drawable/ic_shuffle.xml`** — Android vector/adaptive icon resource used for the shuffle visual asset.
- **`app/src/main/res/drawable/ic_skip_next_filled.xml`** — Android vector/adaptive icon resource used for the skip next filled visual asset.
- **`app/src/main/res/drawable/ic_skip_previous_filled.xml`** — Android vector/adaptive icon resource used for the skip previous filled visual asset.
- **`app/src/main/res/drawable/ic_timer_filled.xml`** — Android vector/adaptive icon resource used for the timer filled visual asset.
- **`app/src/main/res/drawable/media3_notification_small_icon.xml`** — Android vector/adaptive icon resource used for the media3 notification small icon visual asset.

### `app/src/main/res/font/`

- **`app/src/main/res/font/ibmplexsans_bold.otf`** — Bundled font file providing the IBM Plex Sans bold font face or script coverage.
- **`app/src/main/res/font/ibmplexsans_bold_italic.otf`** — Bundled font file providing the IBM Plex Sans bold italic font face or script coverage.
- **`app/src/main/res/font/ibmplexsans_medium.otf`** — Bundled font file providing the IBM Plex Sans medium font face or script coverage.
- **`app/src/main/res/font/ibmplexsans_medium_italic.otf`** — Bundled font file providing the IBM Plex Sans medium italic font face or script coverage.
- **`app/src/main/res/font/ibmplexsans_regular.otf`** — Bundled font file providing the IBM Plex Sans regular font face or script coverage.
- **`app/src/main/res/font/ibmplexsans_regular_italic.otf`** — Bundled font file providing the IBM Plex Sans regular italic font face or script coverage.
- **`app/src/main/res/font/ibmplexsans_semibold.otf`** — Bundled font file providing the IBM Plex Sans semibold font face or script coverage.
- **`app/src/main/res/font/ibmplexsans_semibold_italic.otf`** — Bundled font file providing the IBM Plex Sans semibold italic font face or script coverage.
- **`app/src/main/res/font/ibmplexsans_text.otf`** — Bundled font file providing the IBM Plex Sans text font face or script coverage.
- **`app/src/main/res/font/ibmplexsans_text_italic.otf`** — Bundled font file providing the IBM Plex Sans text italic font face or script coverage.
- **`app/src/main/res/font/ibmplexsansarabic_bold.otf`** — Bundled font file providing the IBM Plex Sansarabic bold font face or script coverage.
- **`app/src/main/res/font/ibmplexsansarabic_medium.otf`** — Bundled font file providing the IBM Plex Sansarabic medium font face or script coverage.
- **`app/src/main/res/font/ibmplexsansarabic_regular.otf`** — Bundled font file providing the IBM Plex Sansarabic regular font face or script coverage.
- **`app/src/main/res/font/ibmplexsansarabic_semibold.otf`** — Bundled font file providing the IBM Plex Sansarabic semibold font face or script coverage.
- **`app/src/main/res/font/ibmplexsansarabic_text.otf`** — Bundled font file providing the IBM Plex Sansarabic text font face or script coverage.

### `app/src/main/res/mipmap-anydpi-v26/`

- **`app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`** — Android vector/adaptive icon resource used for the launcher visual asset.
- **`app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`** — Android vector/adaptive icon resource used for the launcher round visual asset.

### `app/src/main/res/values-ar/`

- **`app/src/main/res/values-ar/strings.xml`** — Defines Android string resources for the Arabic locale.

### `app/src/main/res/values-en/`

- **`app/src/main/res/values-en/strings.xml`** — Defines Android string resources for the English locale.

### `app/src/main/res/values-night-v29/`

- **`app/src/main/res/values-night-v29/themes.xml`** — Defines Android platform theme resources for this resource-qualifier configuration.

### `app/src/main/res/values-night/`

- **`app/src/main/res/values-night/themes.xml`** — Defines Android platform theme resources for this resource-qualifier configuration.

### `app/src/main/res/values-v29/`

- **`app/src/main/res/values-v29/themes.xml`** — Defines Android platform theme resources for this resource-qualifier configuration.

### `app/src/main/res/values/`

- **`app/src/main/res/values/strings.xml`** — Defines Android string resources for the default/fallback locale.
- **`app/src/main/res/values/themes.xml`** — Defines Android platform theme resources for this resource-qualifier configuration.

### `docs/architecture/`

- **`docs/architecture/FILES-es.md`** — Spanish-language companion to this repository file inventory; pending synchronization with the latest English inventory.

### `gradle/`

- **`gradle/libs.versions.toml`** — Configures libs versions for the Gradle build, dependency catalog or project build environment.

### `gradle/wrapper/`

- **`gradle/wrapper/gradle-wrapper.jar`** — Gradle Wrapper JAR used by the wrapper scripts to bootstrap the configured Gradle distribution.
- **`gradle/wrapper/gradle-wrapper.properties`** — Configures gradle-wrapper for the Gradle build, dependency catalog or project build environment.

## Maintenance

This inventory reflects the supplied ZIP snapshot. Update it when files are added, removed or moved.