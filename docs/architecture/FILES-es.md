# FILES-es.md

## Propósito

Este documento describe la estructura del repositorio y la responsabilidad de cada archivo del proyecto en el archivo inspeccionado. Todas las rutas son relativas a la raíz del repositorio (`./`). Las descripciones se basan en los archivos y la organización de directorios presentes en esta versión.

## Alcance

- Se documentan los archivos propios del proyecto, incluidos código fuente, recursos Android, configuración de compilación, bibliotecas nativas y documentación.
- Se excluyen `.git/`, `third-party/` y `third_party/`, incluidos todos sus contenidos.
- Se incluyen las bibliotecas nativas de ejecución ubicadas en `app/src/main/jniLibs/` porque están almacenadas dentro del módulo de la aplicación.
- No se enumeran salidas de compilación generadas ni archivos que no estén presentes en el archivo ZIP proporcionado.

## Organización general

| Ubicación | Responsabilidad |
|---|---|
| `.github/workflows/` | Flujos de GitHub Actions para las compilaciones Android y nativas. |
| `app/` | Módulo Android: código Kotlin, puente JNI, bibliotecas nativas y recursos. |
| `branding/` | Archivos vectoriales fuente y exportaciones rasterizadas del isotipo y las composiciones horizontales de Mossic. |
| `app/src/main/kotlin/.../core/` | Infraestructura compartida: formatos de audio, repositorios, base de datos, preferencias, sistema de diseño, idioma, modelos, permisos y utilidades. |
| `app/src/main/kotlin/.../feature/` | Funciones de la aplicación, reproducción, búsqueda, onboarding y pantallas de biblioteca. |
| `app/src/main/jni/` | Puente JNI C/C++ entre Kotlin y el motor libmpv integrado. |
| `third-party/` | Código fuente upstream de mpv y scripts de compilación Android incorporados al repositorio; se excluyen del inventario de archivos propios del proyecto. |
| `app/src/main/jniLibs/` | Bibliotecas compartidas nativas precompiladas y empaquetadas para las ABI Android admitidas. |
| `app/src/main/res/` | Recursos Android de tipo drawable, fuentes, launcher, cadenas y temas. |
| `gradle/` | Archivos de Gradle Wrapper y catálogo centralizado de versiones de dependencias. |

## Estado del motor de reproducción

El backend de reproducción activo de Mossic es **libmpv**, integrado mediante el puente JNI del proyecto. La migración desde BASS Audio Library ya se completó y BASS dejó de formar parte de la ruta activa de reproducción.

La integración actual se organiza de la siguiente manera:

- `app/src/main/kotlin/is/xyz/mpv/MPVLib.kt` expone la API JNI desde Kotlin y las interfaces observadoras de eventos y registros.
- `app/src/main/jni/` implementa el ciclo de vida nativo de mpv, la ejecución de comandos, el acceso/observación de propiedades, el despacho de eventos y el registro de mensajes.
- `app/src/main/kotlin/github/boludohh/mossic/feature/playback/engine/MpvPlayerAdapter.kt` adapta libmpv al contrato `Player` de Media3.
- `app/src/main/kotlin/github/boludohh/mossic/feature/playback/service/PlaybackService.kt` aloja el servicio/sesión multimedia de Media3 y coordina las responsabilidades de reproducción de Android.

El responsable del proyecto informa que la migración completa del backend fue validada mediante pruebas de runtime en un dispositivo Android físico. Esta declaración describe el estado comunicado por el responsable; el ZIP es una instantánea estática del código fuente y no incluye los resultados de esas pruebas.

**Completar la migración no significa cubrir todas las funciones de libmpv.** La aplicación integra actualmente las capacidades expuestas por su propio adaptador Kotlin/JNI y por el flujo de reproducción; no afirma exponer ni implementar todas las posibilidades de libmpv. El procesamiento de tempo/tono (incluida la integración de `scaletempo2` y Rubber Band) y un ecualizador propio de la aplicación no se documentan como funciones implementadas en esta instantánea. Su implementación futura y su inclusión en una versión pública son trabajos independientes.

## Archivos

### `.github/workflows/`

- **`.github/workflows/build-native.yml`** — Compila las bibliotecas nativas de mpv/FFmpeg y el puente JNI `libplayer` para las ABI Android configuradas, utilizando el código fuente de mpv y los scripts Android incorporados al repositorio.
- **`.github/workflows/build.yml`** — Ejecuta el flujo de compilación de la aplicación Android y publica los artefactos de CI configurados.

### `branding/isotype/`

- **`branding/isotype/mossic-isotype.svg`** — Archivo vectorial editable del isotipo independiente de Mossic.
- **`branding/isotype/mossic-isotype-p.png`** — Exportación rasterizada del isotipo independiente de Mossic.

### `branding/lockups-horizontal/`

- **`branding/lockups-horizontal/mossic-lockup-horizontal.svg`** — Archivo vectorial editable de la composición horizontal del logotipo de Mossic.
- **`branding/lockups-horizontal/mossic-lockup-horizontal-p.png`** — Exportación rasterizada de la composición horizontal del logotipo de Mossic.
- **`branding/lockups-horizontal/mossic-lockup-horizontal-background.svg`** — Archivo vectorial editable de la variante horizontal con tratamiento de fondo.
- **`branding/lockups-horizontal/mossic-lockup-horizontal-background-p.png`** — Exportación rasterizada de la variante horizontal con tratamiento de fondo.

### Raíz del repositorio

- **`.gitignore`** — Enumera los archivos y directorios que Git debe dejar fuera del seguimiento.
- **`LICENSE`** — Contiene los términos de licencia del proyecto.
- **`README.md`** — Presenta Mossic y describe su propósito, funciones, configuración, requisitos de compilación y uso del proyecto.
- **`build.gradle.kts`** — Configura build gradle para la compilación Gradle, el catálogo de dependencias o el entorno de construcción del proyecto.
- **`gradle.properties`** — Configura gradle para la compilación Gradle, el catálogo de dependencias o el entorno de construcción del proyecto.
- **`gradlew`** — Script de inicio de Gradle Wrapper para este sistema operativo.
- **`gradlew.bat`** — Script de inicio de Gradle Wrapper para este sistema operativo.
- **`settings.gradle.kts`** — Configura settings gradle para la compilación Gradle, el catálogo de dependencias o el entorno de construcción del proyecto.

### `app/`

- **`app/build.gradle.kts`** — Configura build gradle para la compilación Gradle, el catálogo de dependencias o el entorno de construcción del proyecto.
- **`app/proguard-rules.pro`** — Contiene reglas R8/ProGuard aplicadas durante las compilaciones Android optimizadas.

### `app/keystore/`

- **`app/keystore/.gitkeep`** — Mantiene este directorio, normalmente vacío, presente en el control de versiones.

### `app/src/main/`

- **`app/src/main/AndroidManifest.xml`** — Declara la aplicación Android, sus componentes, permisos, configuración de inicio y servicio de reproducción multimedia.

### `app/src/main/jni/`

- **`app/src/main/jni/Android.mk`** — Define la configuración de compilación del módulo NDK de Android para las fuentes JNI/nativas.
- **`app/src/main/jni/Application.mk`** — Configura opciones globales de compilación NDK, como las ABI objetivo y opciones de la cadena de herramientas nativa.
- **`app/src/main/jni/event.cpp`** — Ejecuta el bucle nativo de eventos de mpv y envía cambios de propiedades, eventos y mensajes de registro a los callbacks de `MPVLib` en Kotlin.
- **`app/src/main/jni/event.h`** — Declara interfaces y tipos utilizados por la implementación nativa de gestión de eventos de mpv.
- **`app/src/main/jni/globals.h`** — Declara el estado nativo compartido y las referencias globales utilizadas por el puente JNI.
- **`app/src/main/jni/jni_utils.cpp`** — Implementa utilidades JNI para convertir valores e interactuar con el entorno de ejecución Java/Kotlin.
- **`app/src/main/jni/jni_utils.h`** — Declara las utilidades JNI compartidas por los archivos fuente del puente nativo.
- **`app/src/main/jni/log.cpp`** — Implementa utilidades de registro nativo y envía diagnósticos a los registros de Android.
- **`app/src/main/jni/log.h`** — Declara las utilidades de registro nativo utilizadas por la implementación JNI.
- **`app/src/main/jni/main.cpp`** — Implementa los puntos de entrada JNI para crear, inicializar, controlar y destruir la instancia integrada de mpv; también prepara el entorno JNI de Android/FFmpeg.
- **`app/src/main/jni/property.cpp`** — Implementa mediante JNI el acceso a propiedades tipadas de mpv, las opciones de texto, la observación de propiedades y la obtención de propiedades de tipo node.

### `app/src/main/jniLibs/arm64-v8a/`

- **`app/src/main/jniLibs/arm64-v8a/libavcodec.so`** — Biblioteca compartida nativa `libavcodec.so` incluida para la ABI `arm64-v8a`; proporciona el componente de ejecución avcodec utilizado por la aplicación.
- **`app/src/main/jniLibs/arm64-v8a/libavdevice.so`** — Biblioteca compartida nativa `libavdevice.so` incluida para la ABI `arm64-v8a`; proporciona el componente de ejecución avdevice utilizado por la aplicación.
- **`app/src/main/jniLibs/arm64-v8a/libavfilter.so`** — Biblioteca compartida nativa `libavfilter.so` incluida para la ABI `arm64-v8a`; proporciona el componente de ejecución avfilter utilizado por la aplicación.
- **`app/src/main/jniLibs/arm64-v8a/libavformat.so`** — Biblioteca compartida nativa `libavformat.so` incluida para la ABI `arm64-v8a`; proporciona el componente de ejecución avformat utilizado por la aplicación.
- **`app/src/main/jniLibs/arm64-v8a/libavutil.so`** — Biblioteca compartida nativa `libavutil.so` incluida para la ABI `arm64-v8a`; proporciona el componente de ejecución avutil utilizado por la aplicación.
- **`app/src/main/jniLibs/arm64-v8a/libc++_shared.so`** — Biblioteca compartida nativa `libc++_shared.so` incluida para la ABI `arm64-v8a`; proporciona el componente de ejecución c++_shared utilizado por la aplicación.
- **`app/src/main/jniLibs/arm64-v8a/libmpv.so`** — Biblioteca compartida nativa `libmpv.so` incluida para la ABI `arm64-v8a`; proporciona el componente de ejecución mpv utilizado por la aplicación.
- **`app/src/main/jniLibs/arm64-v8a/libplayer.so`** — Biblioteca compartida nativa `libplayer.so` incluida para la ABI `arm64-v8a`; proporciona el componente de ejecución player utilizado por la aplicación.
- **`app/src/main/jniLibs/arm64-v8a/libswresample.so`** — Biblioteca compartida nativa `libswresample.so` incluida para la ABI `arm64-v8a`; proporciona el componente de ejecución swresample utilizado por la aplicación.
- **`app/src/main/jniLibs/arm64-v8a/libswscale.so`** — Biblioteca compartida nativa `libswscale.so` incluida para la ABI `arm64-v8a`; proporciona el componente de ejecución swscale utilizado por la aplicación.

### `app/src/main/jniLibs/armeabi-v7a/`

- **`app/src/main/jniLibs/armeabi-v7a/libavcodec.so`** — Biblioteca compartida nativa `libavcodec.so` incluida para la ABI `armeabi-v7a`; proporciona el componente de ejecución avcodec utilizado por la aplicación.
- **`app/src/main/jniLibs/armeabi-v7a/libavdevice.so`** — Biblioteca compartida nativa `libavdevice.so` incluida para la ABI `armeabi-v7a`; proporciona el componente de ejecución avdevice utilizado por la aplicación.
- **`app/src/main/jniLibs/armeabi-v7a/libavfilter.so`** — Biblioteca compartida nativa `libavfilter.so` incluida para la ABI `armeabi-v7a`; proporciona el componente de ejecución avfilter utilizado por la aplicación.
- **`app/src/main/jniLibs/armeabi-v7a/libavformat.so`** — Biblioteca compartida nativa `libavformat.so` incluida para la ABI `armeabi-v7a`; proporciona el componente de ejecución avformat utilizado por la aplicación.
- **`app/src/main/jniLibs/armeabi-v7a/libavutil.so`** — Biblioteca compartida nativa `libavutil.so` incluida para la ABI `armeabi-v7a`; proporciona el componente de ejecución avutil utilizado por la aplicación.
- **`app/src/main/jniLibs/armeabi-v7a/libc++_shared.so`** — Biblioteca compartida nativa `libc++_shared.so` incluida para la ABI `armeabi-v7a`; proporciona el componente de ejecución c++_shared utilizado por la aplicación.
- **`app/src/main/jniLibs/armeabi-v7a/libmpv.so`** — Biblioteca compartida nativa `libmpv.so` incluida para la ABI `armeabi-v7a`; proporciona el componente de ejecución mpv utilizado por la aplicación.
- **`app/src/main/jniLibs/armeabi-v7a/libplayer.so`** — Biblioteca compartida nativa `libplayer.so` incluida para la ABI `armeabi-v7a`; proporciona el componente de ejecución player utilizado por la aplicación.
- **`app/src/main/jniLibs/armeabi-v7a/libswresample.so`** — Biblioteca compartida nativa `libswresample.so` incluida para la ABI `armeabi-v7a`; proporciona el componente de ejecución swresample utilizado por la aplicación.
- **`app/src/main/jniLibs/armeabi-v7a/libswscale.so`** — Biblioteca compartida nativa `libswscale.so` incluida para la ABI `armeabi-v7a`; proporciona el componente de ejecución swscale utilizado por la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/`

- **`app/src/main/kotlin/github/boludohh/mossic/TwedMusicApp.kt`** — Define el punto de entrada Android Application y la inicialización de la aplicación a nivel de proceso.

### `app/src/main/kotlin/github/boludohh/mossic/core/audio/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/audio/SupportedAudioFormats.kt`** — Define los formatos de contenedor/códec de audio que Mossic reconoce al validar archivos reproducibles.

### `app/src/main/kotlin/github/boludohh/mossic/core/data/remote/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/data/remote/DeezerClient.kt`** — Encapsula las solicitudes remotas a Deezer utilizadas para obtener información relacionada con artistas.

### `app/src/main/kotlin/github/boludohh/mossic/core/data/repository/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/data/repository/ArtistImageRepository.kt`** — Proporciona acceso a imágenes de artistas almacenadas localmente y sus operaciones de obtención/guardado.
- **`app/src/main/kotlin/github/boludohh/mossic/core/data/repository/AudioRepository.kt`** — Coordina el acceso a la biblioteca de audio del dispositivo y la sincronización de las pistas indexadas.
- **`app/src/main/kotlin/github/boludohh/mossic/core/data/repository/CoverRepository.kt`** — Extrae y administra la caché de portadas de álbumes y pistas.
- **`app/src/main/kotlin/github/boludohh/mossic/core/data/repository/PlaybackHistoryRepository.kt`** — Proporciona acceso a la persistencia del historial y los registros de reproducción.
- **`app/src/main/kotlin/github/boludohh/mossic/core/data/repository/PlaylistRepository.kt`** — Proporciona operaciones de datos para las listas de reproducción persistidas y sus pistas.

### `app/src/main/kotlin/github/boludohh/mossic/core/database/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/database/AppDatabase.kt`** — Define la base de datos Room y registra sus entidades y DAO.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/ArtistDao.kt`** — Implementa el componente ArtistDao dentro del área database de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/ArtistEntity.kt`** — Implementa el componente ArtistEntity dentro del área database de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/PlayStatsDao.kt`** — Implementa el componente PlayStatsDao dentro del área database de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/PlayStatsEntity.kt`** — Implementa el componente PlayStatsEntity dentro del área database de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/PlaylistDao.kt`** — Implementa el componente PlaylistDao dentro del área database de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/PlaylistEntity.kt`** — Implementa el componente PlaylistEntity dentro del área database de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/PlaylistSongEntity.kt`** — Implementa el componente PlaylistSongEntity dentro del área database de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/SongDao.kt`** — Implementa el componente SongDao dentro del área database de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/database/SongEntity.kt`** — Implementa el componente SongEntity dentro del área database de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/core/datastore/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/datastore/AppPreferences.kt`** — Almacena y expone las preferencias de la aplicación mediante DataStore.

### `app/src/main/kotlin/github/boludohh/mossic/core/designsystem/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/EdgeToEdge.kt`** — Implementa el componente EdgeToEdge dentro del área designsystem de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/core/designsystem/components/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/components/PlaylistRow.kt`** — Implementa el componente PlaylistRow dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/components/TrackRow.kt`** — Implementa el componente TrackRow dentro del área components de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/Color.kt`** — Implementa el componente Color dentro del área theme de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/MossicColors.kt`** — Implementa el componente MossicColors dentro del área theme de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/Theme.kt`** — Implementa el componente Theme dentro del área theme de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/ThemeMode.kt`** — Implementa el componente ThemeMode dentro del área theme de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/ThemeSwitcher.kt`** — Implementa el componente ThemeSwitcher dentro del área theme de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/designsystem/theme/Type.kt`** — Implementa el componente Type dentro del área theme de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/core/locale/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/locale/LocaleEntryPoint.kt`** — Implementa el componente LocaleEntryPoint dentro del área locale de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/core/locale/LocaleManager.kt`** — Resuelve el idioma seleccionado, aplica la configuración Android y gestiona la dirección RTL.

### `app/src/main/kotlin/github/boludohh/mossic/core/model/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/model/Album.kt`** — Define el modelo de dominio que representa un álbum musical.
- **`app/src/main/kotlin/github/boludohh/mossic/core/model/Playlist.kt`** — Define el modelo de dominio que representa una lista de reproducción y su contenido.
- **`app/src/main/kotlin/github/boludohh/mossic/core/model/Song.kt`** — Define el modelo de dominio de una pista musical y sus metadatos.

### `app/src/main/kotlin/github/boludohh/mossic/core/permissions/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/permissions/PermissionHandler.kt`** — Centraliza la comprobación y solicitud de los permisos Android necesarios para Mossic.

### `app/src/main/kotlin/github/boludohh/mossic/core/util/`

- **`app/src/main/kotlin/github/boludohh/mossic/core/util/FileDescriptorHelper.kt`** — Proporciona utilidades con ámbito para abrir archivos como descriptores y utilizarlos de forma controlada.

### `app/src/main/kotlin/github/boludohh/mossic/di/`

- **`app/src/main/kotlin/github/boludohh/mossic/di/DatabaseModule.kt`** — Proporciona las dependencias de base de datos al grafo de inyección de dependencias.

### `app/src/main/kotlin/github/boludohh/mossic/feature/main/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/main/MainActivity.kt`** — Aloja la actividad principal de la aplicación y su contenido Compose.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/main/MainScreen.kt`** — Compone la estructura principal de la aplicación, sus destinos de navegación y la interfaz de reproducción compartida.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/main/NavTab.kt`** — Define los destinos o pestañas principales de navegación.

### `app/src/main/kotlin/github/boludohh/mossic/feature/main/components/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/main/components/BottomNavigationPanel.kt`** — Implementa el componente BottomNavigationPanel dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/main/components/TopActionBar.kt`** — Implementa el componente TopActionBar dentro del área components de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/LoadingScreen.kt`** — Implementa el componente LoadingScreen dentro del área onboarding de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/LoadingViewModel.kt`** — Implementa el componente LoadingViewModel dentro del área onboarding de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/OnboardingActivity.kt`** — Implementa el componente OnboardingActivity dentro del área onboarding de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/SetupScreen.kt`** — Implementa el componente SetupScreen dentro del área onboarding de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/SetupViewModel.kt`** — Implementa el componente SetupViewModel dentro del área onboarding de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/WelcomeScreen.kt`** — Implementa el componente WelcomeScreen dentro del área onboarding de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/components/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/components/CapsuleButton.kt`** — Implementa el componente CapsuleButton dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/components/FloatingIconsBackground.kt`** — Implementa el componente FloatingIconsBackground dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/components/SetupCard.kt`** — Implementa el componente SetupCard dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/onboarding/components/TypewriterText.kt`** — Implementa el componente TypewriterText dentro del área components de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/feature/playback/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/PlaybackController.kt`** — Conecta la aplicación con Media3 MediaController y expone el estado y los controles de reproducción a la interfaz.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/SongMediaItems.kt`** — Convierte los modelos Song de Mossic en instancias MediaItem de Media3 y transporta los metadatos necesarios para la sesión de reproducción.

### `app/src/main/kotlin/github/boludohh/mossic/feature/playback/engine/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/engine/MpvPlayerAdapter.kt`** — Adapta el motor de reproducción nativo libmpv al contrato `Player`/`SimpleBasePlayer` de Media3 y traduce el estado/eventos del motor para la sesión multimedia Android.

### `app/src/main/kotlin/github/boludohh/mossic/feature/playback/service/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/service/PlaybackService.kt`** — Aloja el servicio/sesión multimedia de Media3, posee `MpvPlayerAdapter` y coordina el foco de audio, la reproducción en segundo plano, la sincronización de la cola y el seguimiento del historial.

### `app/src/main/kotlin/github/boludohh/mossic/feature/playback/ui/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/ui/MiniPlayer.kt`** — Implementa la superficie compacta de reproducción que aparece dentro de la navegación principal.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/ui/NowPlayingScreen.kt`** — Implementa la interfaz completa de reproducción actual, sus controles y la presentación del progreso.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/playback/ui/PlayerViewModel.kt`** — Combina el estado del controlador de reproducción y los datos relacionados en el estado de UI utilizado por las pantallas del reproductor.

### `app/src/main/kotlin/github/boludohh/mossic/feature/search/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/search/SearchScreen.kt`** — Implementa la interfaz de búsqueda de la biblioteca musical local.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/search/SearchViewModel.kt`** — Gestiona el estado de la consulta y los resultados de la función de búsqueda.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/AlbumDetailScreen.kt`** — Implementa el componente AlbumDetailScreen dentro del área albums de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/AlbumsScreen.kt`** — Implementa el componente AlbumsScreen dentro del área albums de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/AlbumsViewModel.kt`** — Implementa el componente AlbumsViewModel dentro del área albums de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/components/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/components/AlbumCard.kt`** — Implementa el componente AlbumCard dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/components/AlbumDetailTopBar.kt`** — Implementa el componente AlbumDetailTopBar dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/components/AlbumDetailTrackRow.kt`** — Implementa el componente AlbumDetailTrackRow dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/albums/components/AlbumHeroCard.kt`** — Implementa el componente AlbumHeroCard dentro del área components de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/artists/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/artists/ArtistsScreen.kt`** — Implementa el componente ArtistsScreen dentro del área artists de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/artists/ArtistsViewModel.kt`** — Implementa el componente ArtistsViewModel dentro del área artists de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/artists/components/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/artists/components/ArtistCircle.kt`** — Implementa el componente ArtistCircle dentro del área components de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/HomeScreen.kt`** — Implementa el componente HomeScreen dentro del área home de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/HomeViewModel.kt`** — Implementa el componente HomeViewModel dentro del área home de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/HomeAlbumCard.kt`** — Implementa el componente HomeAlbumCard dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/HomeArtistCard.kt`** — Implementa el componente HomeArtistCard dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/HomeRecentTrackRow.kt`** — Implementa el componente HomeRecentTrackRow dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/HomeSectionHeader.kt`** — Implementa el componente HomeSectionHeader dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/HomeTrackCard.kt`** — Implementa el componente HomeTrackCard dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/PlaylistCard.kt`** — Implementa el componente PlaylistCard dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/ResumeCard.kt`** — Implementa el componente ResumeCard dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/ShuffleAllButton.kt`** — Implementa el componente ShuffleAllButton dentro del área components de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/home/components/StatsPanel.kt`** — Implementa el componente StatsPanel dentro del área components de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/playlist/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/playlist/PlaylistScreen.kt`** — Implementa el componente PlaylistScreen dentro del área playlist de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/playlist/PlaylistViewModel.kt`** — Implementa el componente PlaylistViewModel dentro del área playlist de la aplicación.

### `app/src/main/kotlin/github/boludohh/mossic/feature/tabs/tracks/`

- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/tracks/TracksScreen.kt`** — Implementa el componente TracksScreen dentro del área tracks de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic/feature/tabs/tracks/TracksViewModel.kt`** — Implementa el componente TracksViewModel dentro del área tracks de la aplicación.

### `app/src/main/kotlin/is/xyz/mpv/`

- **`app/src/main/kotlin/is/xyz/mpv/MPVLib.kt`** — Carga las bibliotecas nativas `mpv` y `player` y declara la API JNI desde Kotlin para el ciclo de vida de mpv, comandos, propiedades tipadas, observación de propiedades, eventos y callbacks de registros.

### `app/src/main/res/drawable/`

- **`app/src/main/res/drawable/ic_album_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual album filled.
- **`app/src/main/res/drawable/ic_album_outline.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual album outline.
- **`app/src/main/res/drawable/ic_app_logo.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual app logo.
- **`app/src/main/res/drawable/ic_arrow_back_ios.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual arrow back ios.
- **`app/src/main/res/drawable/ic_arrow_forward_ios.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual arrow forward ios.
- **`app/src/main/res/drawable/ic_artist_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual artist filled.
- **`app/src/main/res/drawable/ic_artist_outline.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual artist outline.
- **`app/src/main/res/drawable/ic_battery_full.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual battery full.
- **`app/src/main/res/drawable/ic_block_outline.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual block outline.
- **`app/src/main/res/drawable/ic_bluetooth.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual bluetooth.
- **`app/src/main/res/drawable/ic_brightness3_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual brightness3 filled.
- **`app/src/main/res/drawable/ic_cancel_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual cancel filled.
- **`app/src/main/res/drawable/ic_check.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual check.
- **`app/src/main/res/drawable/ic_check_circle_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual check circle filled.
- **`app/src/main/res/drawable/ic_chevron_left.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual chevron left.
- **`app/src/main/res/drawable/ic_chevron_right.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual chevron right.
- **`app/src/main/res/drawable/ic_circle_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual circle filled.
- **`app/src/main/res/drawable/ic_code.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual code.
- **`app/src/main/res/drawable/ic_dark_mode_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual dark mode filled.
- **`app/src/main/res/drawable/ic_earbud2_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual earbud2 filled.
- **`app/src/main/res/drawable/ic_edit_audio.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual edit audio.
- **`app/src/main/res/drawable/ic_equalizer.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual equalizer.
- **`app/src/main/res/drawable/ic_favorite_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual favorite filled.
- **`app/src/main/res/drawable/ic_favorite_outline.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual favorite outline.
- **`app/src/main/res/drawable/ic_folder_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual folder filled.
- **`app/src/main/res/drawable/ic_headphones_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual headphones filled.
- **`app/src/main/res/drawable/ic_home_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual home filled.
- **`app/src/main/res/drawable/ic_home_outline.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual home outline.
- **`app/src/main/res/drawable/ic_info_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual info filled.
- **`app/src/main/res/drawable/ic_language.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual language.
- **`app/src/main/res/drawable/ic_launcher_background.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual launcher background.
- **`app/src/main/res/drawable/ic_launcher_foreground.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual launcher foreground.
- **`app/src/main/res/drawable/ic_light_mode_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual light mode filled.
- **`app/src/main/res/drawable/ic_lyrics_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual lyrics filled.
- **`app/src/main/res/drawable/ic_lyrics_outline.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual lyrics outline.
- **`app/src/main/res/drawable/ic_menu.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual menu.
- **`app/src/main/res/drawable/ic_mode_night_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual mode night filled.
- **`app/src/main/res/drawable/ic_more_horiz.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual more horiz.
- **`app/src/main/res/drawable/ic_more_vert.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual more vert.
- **`app/src/main/res/drawable/ic_music_note2.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual musnote2.
- **`app/src/main/res/drawable/ic_music_note_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual musnote filled.
- **`app/src/main/res/drawable/ic_music_note_outline.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual musnote outline.
- **`app/src/main/res/drawable/ic_notifications_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual notifications filled.
- **`app/src/main/res/drawable/ic_pause_circle_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual pause circle filled.
- **`app/src/main/res/drawable/ic_pause_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual pause filled.
- **`app/src/main/res/drawable/ic_play_arrow_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual play arrow filled.
- **`app/src/main/res/drawable/ic_play_circle_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual play circle filled.
- **`app/src/main/res/drawable/ic_playlist_play.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual playlist play.
- **`app/src/main/res/drawable/ic_queue_music.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual queue music.
- **`app/src/main/res/drawable/ic_repeat.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual repeat.
- **`app/src/main/res/drawable/ic_repeat_one.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual repeat one.
- **`app/src/main/res/drawable/ic_search.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual search.
- **`app/src/main/res/drawable/ic_security.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual security.
- **`app/src/main/res/drawable/ic_settings_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual settings filled.
- **`app/src/main/res/drawable/ic_shuffle.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual shuffle.
- **`app/src/main/res/drawable/ic_skip_next_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual skip next filled.
- **`app/src/main/res/drawable/ic_skip_previous_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual skip previous filled.
- **`app/src/main/res/drawable/ic_timer_filled.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual timer filled.
- **`app/src/main/res/drawable/media3_notification_small_icon.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual media3 notification small icon.

### `app/src/main/res/font/`

- **`app/src/main/res/font/ibmplexsans_bold.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sans bold.
- **`app/src/main/res/font/ibmplexsans_bold_italic.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sans bold italic.
- **`app/src/main/res/font/ibmplexsans_medium.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sans medium.
- **`app/src/main/res/font/ibmplexsans_medium_italic.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sans medium italic.
- **`app/src/main/res/font/ibmplexsans_regular.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sans regular.
- **`app/src/main/res/font/ibmplexsans_regular_italic.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sans regular italic.
- **`app/src/main/res/font/ibmplexsans_semibold.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sans semibold.
- **`app/src/main/res/font/ibmplexsans_semibold_italic.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sans semibold italic.
- **`app/src/main/res/font/ibmplexsans_text.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sans text.
- **`app/src/main/res/font/ibmplexsans_text_italic.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sans text italic.
- **`app/src/main/res/font/ibmplexsansarabic_bold.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sansarabic bold.
- **`app/src/main/res/font/ibmplexsansarabic_medium.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sansarabic medium.
- **`app/src/main/res/font/ibmplexsansarabic_regular.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sansarabic regular.
- **`app/src/main/res/font/ibmplexsansarabic_semibold.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sansarabic semibold.
- **`app/src/main/res/font/ibmplexsansarabic_text.otf`** — Archivo de fuente incluido que proporciona el estilo tipográfico o la cobertura de escritura IBM Plex Sansarabic text.

### `app/src/main/res/mipmap-anydpi-v26/`

- **`app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual launcher.
- **`app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`** — Recurso de icono vectorial/adaptable de Android utilizado para el elemento visual launcher round.

### `app/src/main/res/values-ar/`

- **`app/src/main/res/values-ar/strings.xml`** — Define los recursos de texto de Android para el idioma árabe.

### `app/src/main/res/values-en/`

- **`app/src/main/res/values-en/strings.xml`** — Define los recursos de texto de Android para el idioma inglés.

### `app/src/main/res/values-night-v29/`

- **`app/src/main/res/values-night-v29/themes.xml`** — Define los recursos de tema de Android para esta configuración de calificadores de recursos.

### `app/src/main/res/values-night/`

- **`app/src/main/res/values-night/themes.xml`** — Define los recursos de tema de Android para esta configuración de calificadores de recursos.

### `app/src/main/res/values-v29/`

- **`app/src/main/res/values-v29/themes.xml`** — Define los recursos de tema de Android para esta configuración de calificadores de recursos.

### `app/src/main/res/values/`

- **`app/src/main/res/values/strings.xml`** — Define los recursos de texto de Android para el idioma predeterminado/de respaldo.
- **`app/src/main/res/values/themes.xml`** — Define los recursos de tema de Android para esta configuración de calificadores de recursos.

### `docs/architecture/`

- **`docs/architecture/FILES-es.md`** — Archivo del proyecto asociado con docs/architecture.

### `gradle/`

- **`gradle/libs.versions.toml`** — Configura libs versions para la compilación Gradle, el catálogo de dependencias o el entorno de construcción del proyecto.

### `gradle/wrapper/`

- **`gradle/wrapper/gradle-wrapper.jar`** — JAR de Gradle Wrapper utilizado por los scripts para iniciar la distribución Gradle configurada.
- **`gradle/wrapper/gradle-wrapper.properties`** — Configura gradle-wrapper para la compilación Gradle, el catálogo de dependencias o el entorno de construcción del proyecto.

## Mantenimiento

Este inventario corresponde a la versión incluida en el ZIP proporcionado. Debe actualizarse cuando se agreguen, eliminen o muevan archivos.
