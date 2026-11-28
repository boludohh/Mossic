# FILES.md

## Propósito

Este documento describe la estructura de archivos del repositorio y la responsabilidad de cada archivo presente en el proyecto al momento de generar esta documentación. Las rutas son relativas a la raíz del repositorio (`./`). La descripción se basa en el contenido y la organización del código incluido en esta copia del proyecto.

## Alcance

- Se documentan los archivos propios del proyecto, incluidos código fuente, recursos Android, configuración de Gradle, automatización y documentación.
- Se excluyen por completo `.git/` y `third-party/` (incluidas las fuentes de mpv y sus archivos internos), tal como se solicitó.
- No se enumeran dependencias descargadas por Gradle ni archivos generados que no forman parte de esta copia del repositorio.
- Los binarios BASS ubicados en `app/src/main/jniLibs/` y sus bindings Java sí se documentan porque están almacenados directamente dentro del módulo de la aplicación.

## Organización general

| Ubicación | Responsabilidad |
|---|---|
| `.github/workflows/` | Automatización de compilación mediante GitHub Actions. |
| `app/` | Módulo Android: configuración, código Kotlin/Java, bibliotecas nativas y recursos. |
| `app/src/main/kotlin/.../core/` | Componentes compartidos: datos, base de datos, preferencias, diseño, idioma, modelos y permisos. |
| `app/src/main/kotlin/.../feature/` | Funcionalidades y pantallas de la aplicación, organizadas por área. |
| `app/src/main/res/` | Recursos Android: drawables, fuentes, iconos de launcher, traducciones y temas. |
| `gradle/` | Wrapper y catálogo centralizado de dependencias. |

## Archivos

### Raíz del proyecto

- **`.gitignore`** — Declara archivos y directorios que Git debe ignorar, como salidas de compilación, configuraciones locales y otros elementos generados o sensibles.
- **`LICENSE`** — Contiene los términos legales de distribución y modificación del proyecto. Es la referencia de la licencia GPL-3.0 indicada por el repositorio.
- **`README.md`** — Presenta TwedMusic, su propósito como reproductor local para Android, características, requisitos, tecnologías, notas sobre la licencia de BASS e instrucciones o información general del proyecto.
- **`build.gradle.kts`** — Configura a nivel raíz los plugins Gradle disponibles para los módulos y registra la tarea de limpieza del directorio de compilación.
- **`gradle.properties`** — Contiene propiedades globales de Gradle y parámetros de configuración del sistema de compilación.
- **`gradlew`** — Script de shell para ejecutar Gradle Wrapper en Linux y macOS.
- **`gradlew.bat`** — Script de Windows para ejecutar Gradle Wrapper desde CMD o PowerShell.
- **`settings.gradle.kts`** — Configura los repositorios de plugins y dependencias, el nombre del proyecto Gradle y los módulos incluidos.

### `.github/workflows/`

- **`.github/workflows/build.yml`** — Define el flujo de integración continua para compilar una versión Release en GitHub Actions. Configura JDK 21, valida las bibliotecas BASS para ambas ABI, reconstruye temporalmente la firma desde GitHub Secrets, ejecuta `assembleRelease` y publica el APK y los informes de Lint como artefactos.

### `app/`

- **`app/build.gradle.kts`** — Configura el módulo Android `app`: plugins, namespace e identificador, SDK, NDK, versiones, ABIs admitidas, firma Release, minificación, Compose, toolchain Java/Kotlin 21 y dependencias del módulo.
- **`app/proguard-rules.pro`** — Contiene reglas de R8/ProGuard para conservar clases, miembros o metadatos necesarios al minificar la variante Release.

### `app/keystore/`

- **`app/keystore/.gitkeep`** — Mantiene versionado el directorio reservado para el keystore de firma. No contiene la clave privada; el flujo de CI crea allí el archivo temporal durante la compilación.

### `app/src/main/`

- **`app/src/main/AndroidManifest.xml`** — Declara la configuración Android de la aplicación: permisos de audio, red, notificaciones, Bluetooth y servicios en primer plano; clase `Application`, iconos, tema, actividades de onboarding y principal, y servicio multimedia.

### `app/src/main/java/com/un4seen/bass/`

- **`app/src/main/java/com/un4seen/bass/BASS.java`** — Declara los bindings Java/JNI de la biblioteca nativa BASS: funciones principales, constantes y tipos necesarios para controlar el motor de audio.
- **`app/src/main/java/com/un4seen/bass/BASSALAC.java`** — Declara los bindings Java/JNI del plugin BASSALAC para decodificación de audio ALAC.
- **`app/src/main/java/com/un4seen/bass/BASSAPE.java`** — Declara los bindings Java/JNI del plugin BASSAPE para decodificación de audio APE.
- **`app/src/main/java/com/un4seen/bass/BASSDSD.java`** — Declara los bindings Java/JNI del plugin BASSDSD para decodificación de audio DSD.
- **`app/src/main/java/com/un4seen/bass/BASSFLAC.java`** — Declara los bindings Java/JNI del plugin BASSFLAC para decodificación de audio FLAC.
- **`app/src/main/java/com/un4seen/bass/BASSOPUS.java`** — Declara los bindings Java/JNI del plugin BASSOPUS para decodificación de audio Opus.
- **`app/src/main/java/com/un4seen/bass/BASSWV.java`** — Declara los bindings Java/JNI del plugin BASSWV para decodificación de audio WavPack.
- **`app/src/main/java/com/un4seen/bass/BASS_AAC.java`** — Declara los bindings Java/JNI del plugin BASS_AAC para decodificación de audio AAC.
- **`app/src/main/java/com/un4seen/bass/BASS_FX.java`** — Declara los bindings Java/JNI del complemento BASS_FX, que proporciona efectos y procesamiento de audio.
- **`app/src/main/java/com/un4seen/bass/BASSmix.java`** — Declara los bindings Java/JNI del complemento BASSmix para mezclar y gestionar flujos de audio.

### `app/src/main/jniLibs/arm64-v8a/`

- **`app/src/main/jniLibs/arm64-v8a/libbass.so`** — Biblioteca nativa principal BASS, que implementa el motor de audio. Esta compilación corresponde a la ABI `arm64-v8a`.
- **`app/src/main/jniLibs/arm64-v8a/libbass_aac.so`** — Plugin nativo BASS_AAC para decodificación AAC. Esta compilación corresponde a la ABI `arm64-v8a`.
- **`app/src/main/jniLibs/arm64-v8a/libbass_fx.so`** — Plugin nativo BASS_FX para efectos y procesamiento de audio. Esta compilación corresponde a la ABI `arm64-v8a`.
- **`app/src/main/jniLibs/arm64-v8a/libbassalac.so`** — Plugin nativo BASSALAC para decodificación ALAC. Esta compilación corresponde a la ABI `arm64-v8a`.
- **`app/src/main/jniLibs/arm64-v8a/libbassape.so`** — Plugin nativo BASSAPE para decodificación APE. Esta compilación corresponde a la ABI `arm64-v8a`.
- **`app/src/main/jniLibs/arm64-v8a/libbassdsd.so`** — Plugin nativo BASSDSD para decodificación DSD. Esta compilación corresponde a la ABI `arm64-v8a`.
- **`app/src/main/jniLibs/arm64-v8a/libbassflac.so`** — Plugin nativo BASSFLAC para decodificación FLAC. Esta compilación corresponde a la ABI `arm64-v8a`.
- **`app/src/main/jniLibs/arm64-v8a/libbassmix.so`** — Plugin nativo BASSmix para mezcla de flujos de audio. Esta compilación corresponde a la ABI `arm64-v8a`.
- **`app/src/main/jniLibs/arm64-v8a/libbassopus.so`** — Plugin nativo BASSOPUS para decodificación Opus. Esta compilación corresponde a la ABI `arm64-v8a`.
- **`app/src/main/jniLibs/arm64-v8a/libbasswv.so`** — Plugin nativo BASSWV para decodificación WavPack. Esta compilación corresponde a la ABI `arm64-v8a`.

### `app/src/main/jniLibs/armeabi-v7a/`

- **`app/src/main/jniLibs/armeabi-v7a/libbass.so`** — Biblioteca nativa principal BASS, que implementa el motor de audio. Esta compilación corresponde a la ABI `armeabi-v7a`.
- **`app/src/main/jniLibs/armeabi-v7a/libbass_aac.so`** — Plugin nativo BASS_AAC para decodificación AAC. Esta compilación corresponde a la ABI `armeabi-v7a`.
- **`app/src/main/jniLibs/armeabi-v7a/libbass_fx.so`** — Plugin nativo BASS_FX para efectos y procesamiento de audio. Esta compilación corresponde a la ABI `armeabi-v7a`.
- **`app/src/main/jniLibs/armeabi-v7a/libbassalac.so`** — Plugin nativo BASSALAC para decodificación ALAC. Esta compilación corresponde a la ABI `armeabi-v7a`.
- **`app/src/main/jniLibs/armeabi-v7a/libbassape.so`** — Plugin nativo BASSAPE para decodificación APE. Esta compilación corresponde a la ABI `armeabi-v7a`.
- **`app/src/main/jniLibs/armeabi-v7a/libbassdsd.so`** — Plugin nativo BASSDSD para decodificación DSD. Esta compilación corresponde a la ABI `armeabi-v7a`.
- **`app/src/main/jniLibs/armeabi-v7a/libbassflac.so`** — Plugin nativo BASSFLAC para decodificación FLAC. Esta compilación corresponde a la ABI `armeabi-v7a`.
- **`app/src/main/jniLibs/armeabi-v7a/libbassmix.so`** — Plugin nativo BASSmix para mezcla de flujos de audio. Esta compilación corresponde a la ABI `armeabi-v7a`.
- **`app/src/main/jniLibs/armeabi-v7a/libbassopus.so`** — Plugin nativo BASSOPUS para decodificación Opus. Esta compilación corresponde a la ABI `armeabi-v7a`.
- **`app/src/main/jniLibs/armeabi-v7a/libbasswv.so`** — Plugin nativo BASSWV para decodificación WavPack. Esta compilación corresponde a la ABI `armeabi-v7a`.

### `app/src/main/kotlin/github/boludohh/mossic /`

- **`app/src/main/kotlin/github/boludohh/mossic /TwedMusicApp.kt`** — Implementa la subclase `Application` de la aplicación. Es el punto de inicialización global de Android y el lugar de configuración de dependencias o componentes a nivel de proceso.

### `app/src/main/kotlin/github/boludohh/mossic /core/audio/`

- **`app/src/main/kotlin/github/boludohh/mossic /core/audio/SupportedAudioFormats.kt`** — Centraliza la validación de formatos de audio admitidos mediante contenedor y códec, para decidir si un archivo puede incorporarse o reproducirse.

### `app/src/main/kotlin/github/boludohh/mossic /core/data/remote/`

- **`app/src/main/kotlin/github/boludohh/mossic /core/data/remote/DeezerClient.kt`** — Encapsula las consultas remotas a Deezer relacionadas con artistas y representa los resultados de búsqueda y los datos devueltos por el servicio.

### `app/src/main/kotlin/github/boludohh/mossic /core/data/repository/`

- **`app/src/main/kotlin/github/boludohh/mossic /core/data/repository/ArtistImageRepository.kt`** — Resuelve y administra los archivos locales de imágenes de artistas, actuando como acceso a la caché de imágenes de artista.
- **`app/src/main/kotlin/github/boludohh/mossic /core/data/repository/AudioRepository.kt`** — Coordina el acceso a la biblioteca de audio del dispositivo: consulta canciones, sincroniza los archivos con la base de datos y registra o elimina el observador de cambios del contenido multimedia.
- **`app/src/main/kotlin/github/boludohh/mossic /core/data/repository/CoverRepository.kt`** — Extrae, guarda, consulta y elimina las portadas asociadas a archivos de audio; también administra la limpieza de la caché de carátulas.
- **`app/src/main/kotlin/github/boludohh/mossic /core/data/repository/PlaybackHistoryRepository.kt`** — Proporciona consultas del historial de reproducción, incluyendo las canciones reproducidas recientemente.
- **`app/src/main/kotlin/github/boludohh/mossic /core/data/repository/PlaylistRepository.kt`** — Proporciona operaciones de acceso y búsqueda sobre las listas de reproducción persistidas.

### `app/src/main/kotlin/github/boludohh/mossic /core/database/`

- **`app/src/main/kotlin/github/boludohh/mossic /core/database/AppDatabase.kt`** — Define y construye la base de datos Room de la aplicación, incluyendo las entidades y los DAO registrados.
- **`app/src/main/kotlin/github/boludohh/mossic /core/database/ArtistDao.kt`** — Define las consultas y operaciones de persistencia para las entidades de artistas.
- **`app/src/main/kotlin/github/boludohh/mossic /core/database/ArtistEntity.kt`** — Define la entidad Room que representa un artista almacenado en la base de datos.
- **`app/src/main/kotlin/github/boludohh/mossic /core/database/PlayStatsDao.kt`** — Define consultas agregadas de estadísticas de escucha, como totales, pista destacada, artista principal y reproducciones recientes.
- **`app/src/main/kotlin/github/boludohh/mossic /core/database/PlayStatsEntity.kt`** — Define el registro persistido de estadísticas o eventos de reproducción utilizado para calcular la actividad de escucha.
- **`app/src/main/kotlin/github/boludohh/mossic /core/database/PlaylistDao.kt`** — Define las consultas y operaciones de base de datos para listas de reproducción, incluyendo búsqueda y recuento de canciones.
- **`app/src/main/kotlin/github/boludohh/mossic /core/database/PlaylistEntity.kt`** — Define la entidad Room que representa una lista de reproducción.
- **`app/src/main/kotlin/github/boludohh/mossic /core/database/PlaylistSongEntity.kt`** — Define la relación persistida entre una lista de reproducción y las canciones que contiene.
- **`app/src/main/kotlin/github/boludohh/mossic /core/database/SongDao.kt`** — Define las consultas y operaciones de persistencia de canciones, incluyendo listados, orden por fecha de incorporación y búsqueda.
- **`app/src/main/kotlin/github/boludohh/mossic /core/database/SongEntity.kt`** — Define la entidad Room de una canción y su conversión al modelo de dominio `Song`.

### `app/src/main/kotlin/github/boludohh/mossic /core/datastore/`

- **`app/src/main/kotlin/github/boludohh/mossic /core/datastore/AppPreferences.kt`** — Centraliza las preferencias persistentes de la aplicación mediante DataStore, como la finalización de la configuración inicial, el tema y el idioma.

### `app/src/main/kotlin/github/boludohh/mossic /core/designsystem/`

- **`app/src/main/kotlin/github/boludohh/mossic /core/designsystem/EdgeToEdge.kt`** — Agrupa la configuración de ventanas edge-to-edge para las actividades, integrando el contenido Compose con las barras del sistema.

### `app/src/main/kotlin/github/boludohh/mossic /core/designsystem/components/`

- **`app/src/main/kotlin/github/boludohh/mossic /core/designsystem/components/PlaylistRow.kt`** — Implementa un componente Compose reutilizable para representar una lista de reproducción en forma de fila.
- **`app/src/main/kotlin/github/boludohh/mossic /core/designsystem/components/TrackRow.kt`** — Implementa un componente Compose reutilizable para mostrar una pista con sus datos y acciones asociadas.

### `app/src/main/kotlin/github/boludohh/mossic /core/designsystem/theme/`

- **`app/src/main/kotlin/github/boludohh/mossic /core/designsystem/theme/Color.kt`** — Declara los recursos y valores de color base del sistema visual Compose.
- **`app/src/main/kotlin/github/boludohh/mossic /core/designsystem/theme/Theme.kt`** — Construye el tema Compose de la aplicación y aplica la paleta, tipografía y configuración visual a los componentes descendientes.
- **`app/src/main/kotlin/github/boludohh/mossic /core/designsystem/theme/ThemeMode.kt`** — Define los modos de apariencia disponibles y la lógica para alternar entre ellos teniendo en cuenta el tema del sistema.
- **`app/src/main/kotlin/github/boludohh/mossic /core/designsystem/theme/ThemeSwitcher.kt`** — Implementa el estado y los componentes Compose encargados de cambiar el modo de tema desde la interfaz.
- **`app/src/main/kotlin/github/boludohh/mossic /core/designsystem/theme/TwedColors.kt`** — Define la paleta semántica extendida de TwedMusic y sus grupos de colores para superficies, bordes, iconos, texto, acciones, estados, controles y estados informativos.
- **`app/src/main/kotlin/github/boludohh/mossic /core/designsystem/theme/Type.kt`** — Construye la escala tipográfica Compose a partir de la familia tipográfica configurada y expone estilos de texto reutilizables.

### `app/src/main/kotlin/github/boludohh/mossic /core/locale/`

- **`app/src/main/kotlin/github/boludohh/mossic /core/locale/LocaleEntryPoint.kt`** — Define el contrato mínimo para que el gestor de idioma acceda a las preferencias de la aplicación sin acoplarse directamente a una implementación concreta.
- **`app/src/main/kotlin/github/boludohh/mossic /core/locale/LocaleManager.kt`** — Resuelve el idioma efectivo, crea objetos `Locale`, determina la dirección RTL y envuelve o actualiza el contexto Android con la configuración regional elegida.

### `app/src/main/kotlin/github/boludohh/mossic /core/model/`

- **`app/src/main/kotlin/github/boludohh/mossic /core/model/Album.kt`** — Define el modelo de dominio que representa un álbum dentro de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic /core/model/Playlist.kt`** — Define el modelo de dominio de una lista de reproducción y su conversión desde los datos persistidos.
- **`app/src/main/kotlin/github/boludohh/mossic /core/model/Song.kt`** — Define el modelo de dominio de una canción y los metadatos utilizados por la biblioteca y el reproductor.

### `app/src/main/kotlin/github/boludohh/mossic /core/permissions/`

- **`app/src/main/kotlin/github/boludohh/mossic /core/permissions/PermissionHandler.kt`** — Centraliza la identificación, comprobación y preparación de permisos Android requeridos por la app, incluidos audio, notificaciones, Bluetooth y exclusión de optimización de batería.

### `app/src/main/kotlin/github/boludohh/mossic /core/util/`

- **`app/src/main/kotlin/github/boludohh/mossic /core/util/FileDescriptorHelper.kt`** — Proporciona utilidades para abrir archivos como descriptores de archivo y ejecutar operaciones sobre el descriptor dentro de un bloque controlado.

### `app/src/main/kotlin/github/boludohh/mossic /di/`

- **`app/src/main/kotlin/github/boludohh/mossic /di/DatabaseModule.kt`** — Proporciona la instancia de la base de datos mediante el módulo de inyección de dependencias.

### `app/src/main/kotlin/github/boludohh/mossic /feature/main/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/main/MainActivity.kt`** — Es la actividad principal de la experiencia de biblioteca y reproducción; aloja la interfaz principal después del onboarding.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/main/MainScreen.kt`** — Compone la estructura de navegación principal y conecta las secciones de la aplicación con el reproductor y sus elementos compartidos.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/main/NavTab.kt`** — Enumera las pestañas o destinos principales de navegación disponibles en la interfaz.

### `app/src/main/kotlin/github/boludohh/mossic /feature/main/components/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/main/components/BottomNavigationPanel.kt`** — Implementa la barra inferior de navegación y la presentación/selección de los destinos principales.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/main/components/TopActionBar.kt`** — Implementa la barra superior de acciones compartida por las pantallas principales.

### `app/src/main/kotlin/github/boludohh/mossic /feature/onboarding/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/onboarding/LoadingScreen.kt`** — Presenta la pantalla de carga durante la preparación inicial de la aplicación.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/onboarding/LoadingViewModel.kt`** — Gestiona el estado y la lógica de preparación que necesita la pantalla de carga antes de continuar al flujo principal.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/onboarding/OnboardingActivity.kt`** — Aloja el flujo inicial de bienvenida y configuración y decide la navegación hacia la aplicación principal una vez completado.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/onboarding/SetupScreen.kt`** — Presenta la interfaz de configuración inicial, incluyendo las opciones o pasos necesarios para dejar la aplicación lista.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/onboarding/SetupViewModel.kt`** — Gestiona el estado y las operaciones de configuración inicial, incluyendo el idioma y las preferencias relacionadas.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/onboarding/WelcomeScreen.kt`** — Presenta la pantalla de bienvenida y el punto de entrada del usuario al proceso de onboarding.

### `app/src/main/kotlin/github/boludohh/mossic /feature/onboarding/components/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/onboarding/components/CapsuleButton.kt`** — Implementa un botón Compose reutilizable con tratamiento visual tipo cápsula para las pantallas de onboarding.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/onboarding/components/FloatingIconsBackground.kt`** — Dibuja el fondo decorativo con iconos flotantes utilizado en la experiencia inicial.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/onboarding/components/SetupCard.kt`** — Implementa la tarjeta de configuración y la representación visual de los estados de permisos durante el onboarding.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/onboarding/components/TypewriterText.kt`** — Implementa texto animado con efecto de escritura progresiva para la experiencia de bienvenida.

### `app/src/main/kotlin/github/boludohh/mossic /feature/playback/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/playback/PlaybackController.kt`** — Coordina la lógica de reproducción de alto nivel: pista y cola actuales, play/pause, búsqueda temporal, salto entre pistas, repetición y reproducción aleatoria.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/playback/SongMediaItems.kt`** — Convierte el modelo `Song` al formato `MediaItem` de AndroidX Media3 para integrarlo con la sesión multimedia.

### `app/src/main/kotlin/github/boludohh/mossic /feature/playback/engine/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/playback/engine/BassPlayerAdapter.kt`** — Adapta el motor nativo BASS a la interfaz de reproductor utilizada por Media3. Gestiona la reproducción de elementos, la lista/cola nativa y el comportamiento de audio como ducking.

### `app/src/main/kotlin/github/boludohh/mossic /feature/playback/service/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/playback/service/PlaybackService.kt`** — Implementa el servicio multimedia en segundo plano basado en Media3. Mantiene la sesión/controlador accesible al sistema y expone controles y notificaciones multimedia.

### `app/src/main/kotlin/github/boludohh/mossic /feature/playback/ui/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/playback/ui/MiniPlayer.kt`** — Implementa el reproductor compacto integrado en la interfaz principal, con información de la pista y controles rápidos.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/playback/ui/NowPlayingScreen.kt`** — Implementa la pantalla de reproducción completa con información de la canción, portada y controles de reproducción.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/playback/ui/PlayerViewModel.kt`** — Expone el estado de interfaz del reproductor y traduce las acciones de la pantalla a operaciones del `PlaybackController`.

### `app/src/main/kotlin/github/boludohh/mossic /feature/search/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/search/SearchScreen.kt`** — Implementa la interfaz de búsqueda de canciones y la presentación de los resultados.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/search/SearchViewModel.kt`** — Gestiona la consulta, los resultados y las acciones de selección/reproducción de canciones en la búsqueda.

### `app/src/main/kotlin/github/boludohh/mossic /feature/tabs/albums/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/albums/AlbumDetailScreen.kt`** — Presenta el detalle de un álbum seleccionado, sus metadatos y las pistas que lo componen.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/albums/AlbumsScreen.kt`** — Presenta la biblioteca de álbumes y permite acceder al detalle de cada álbum.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/albums/AlbumsViewModel.kt`** — Gestiona los datos y el estado de la sección de álbumes, la selección del álbum, sus pistas y las acciones de reproducción.

### `app/src/main/kotlin/github/boludohh/mossic /feature/tabs/albums/components/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/albums/components/AlbumCard.kt`** — Implementa la tarjeta visual de un álbum dentro de los listados.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/albums/components/AlbumDetailTopBar.kt`** — Implementa la barra superior específica de la pantalla de detalle de álbum.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/albums/components/AlbumDetailTrackRow.kt`** — Implementa la fila de pista adaptada al listado de canciones dentro del detalle de un álbum.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/albums/components/AlbumHeroCard.kt`** — Implementa el bloque visual destacado o hero de la cabecera del detalle de álbum.

### `app/src/main/kotlin/github/boludohh/mossic /feature/tabs/artists/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/artists/ArtistsScreen.kt`** — Presenta la biblioteca de artistas y sus elementos visuales.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/artists/ArtistsViewModel.kt`** — Obtiene y prepara los datos de artistas que consume la pantalla de artistas.

### `app/src/main/kotlin/github/boludohh/mossic /feature/tabs/artists/components/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/artists/components/ArtistCircle.kt`** — Implementa el componente circular reutilizable para representar la imagen o identidad visual de un artista.

### `app/src/main/kotlin/github/boludohh/mossic /feature/tabs/home/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/home/HomeScreen.kt`** — Compone la pantalla de inicio con sus secciones de contenido, recomendaciones locales, actividad reciente y accesos a la biblioteca.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/home/HomeViewModel.kt`** — Prepara el estado de la pantalla de inicio a partir de la biblioteca, historial, estadísticas, portadas e imágenes de artistas.

### `app/src/main/kotlin/github/boludohh/mossic /feature/tabs/home/components/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/home/components/HomeAlbumCard.kt`** — Implementa la tarjeta de álbum utilizada en las secciones de la pantalla de inicio.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/home/components/HomeArtistCard.kt`** — Implementa la tarjeta de artista utilizada en la pantalla de inicio.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/home/components/HomeRecentTrackRow.kt`** — Implementa la fila compacta de una canción reproducida recientemente.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/home/components/HomeSectionHeader.kt`** — Implementa los encabezados reutilizables de las secciones de la pantalla de inicio.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/home/components/HomeTrackCard.kt`** — Implementa la tarjeta visual de una pista destacada en la pantalla de inicio.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/home/components/PlaylistCard.kt`** — Implementa la tarjeta visual de una lista de reproducción y sus acciones asociadas en la pantalla de inicio.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/home/components/ResumeCard.kt`** — Implementa la tarjeta de reanudación o acceso rápido al contenido de reproducción reciente.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/home/components/ShuffleAllButton.kt`** — Implementa el control de reproducción aleatoria de toda la biblioteca.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/home/components/StatsPanel.kt`** — Implementa el panel visual de estadísticas de escucha presentado en la pantalla de inicio.

### `app/src/main/kotlin/github/boludohh/mossic /feature/tabs/playlist/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/playlist/PlaylistScreen.kt`** — Presenta la sección de listas de reproducción y el contenido de las listas disponibles.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/playlist/PlaylistViewModel.kt`** — Gestiona los datos y el estado de la sección de listas de reproducción.

### `app/src/main/kotlin/github/boludohh/mossic /feature/tabs/tracks/`

- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/tracks/TracksScreen.kt`** — Presenta la biblioteca completa de pistas y sus controles de interacción.
- **`app/src/main/kotlin/github/boludohh/mossic /feature/tabs/tracks/TracksViewModel.kt`** — Gestiona el estado y los datos de la biblioteca de canciones, incluyendo las acciones de selección y reproducción.

### `app/src/main/res/drawable/`

- **`app/src/main/res/drawable/ic_album_filled.xml`** — Vector drawable del recurso gráfico «album filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_album_outline.xml`** — Vector drawable del recurso gráfico «album outline», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_app_logo.xml`** — Vector drawable del recurso gráfico «app logo», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_arrow_back_ios.xml`** — Vector drawable del recurso gráfico «arrow back ios», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_arrow_forward_ios.xml`** — Vector drawable del recurso gráfico «arrow forward ios», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_artist_filled.xml`** — Vector drawable del recurso gráfico «artist filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_artist_outline.xml`** — Vector drawable del recurso gráfico «artist outline», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_battery_full.xml`** — Vector drawable del recurso gráfico «battery full», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_block_outline.xml`** — Vector drawable del recurso gráfico «block outline», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_bluetooth.xml`** — Vector drawable del recurso gráfico «bluetooth», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_brightness3_filled.xml`** — Vector drawable del recurso gráfico «brightness3 filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_cancel_filled.xml`** — Vector drawable del recurso gráfico «cancel filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_check.xml`** — Vector drawable del recurso gráfico «check», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_check_circle_filled.xml`** — Vector drawable del recurso gráfico «check circle filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_chevron_left.xml`** — Vector drawable del recurso gráfico «chevron left», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_chevron_right.xml`** — Vector drawable del recurso gráfico «chevron right», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_circle_filled.xml`** — Vector drawable del recurso gráfico «circle filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_code.xml`** — Vector drawable del recurso gráfico «code», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_dark_mode_filled.xml`** — Vector drawable del recurso gráfico «dark mode filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_earbud2_filled.xml`** — Vector drawable del recurso gráfico «earbud2 filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_edit_audio.xml`** — Vector drawable del recurso gráfico «edit audio», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_equalizer.xml`** — Vector drawable del recurso gráfico «equalizer», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_favorite_filled.xml`** — Vector drawable del recurso gráfico «favorite filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_favorite_outline.xml`** — Vector drawable del recurso gráfico «favorite outline», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_folder_filled.xml`** — Vector drawable del recurso gráfico «folder filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_headphones_filled.xml`** — Vector drawable del recurso gráfico «headphones filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_home_filled.xml`** — Vector drawable del recurso gráfico «home filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_home_outline.xml`** — Vector drawable del recurso gráfico «home outline», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_info_filled.xml`** — Vector drawable del recurso gráfico «info filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_language.xml`** — Vector drawable del recurso gráfico «language», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_launcher_background.xml`** — Define una capa gráfica del icono de la aplicación utilizada por los recursos de launcher.
- **`app/src/main/res/drawable/ic_launcher_foreground.xml`** — Define una capa gráfica del icono de la aplicación utilizada por los recursos de launcher.
- **`app/src/main/res/drawable/ic_light_mode_filled.xml`** — Vector drawable del recurso gráfico «light mode filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_lyrics_filled.xml`** — Vector drawable del recurso gráfico «lyrics filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_lyrics_outline.xml`** — Vector drawable del recurso gráfico «lyrics outline», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_menu.xml`** — Vector drawable del recurso gráfico «menu», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_mode_night_filled.xml`** — Vector drawable del recurso gráfico «mode night filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_more_horiz.xml`** — Vector drawable del recurso gráfico «more horiz», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_more_vert.xml`** — Vector drawable del recurso gráfico «more vert», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_music_note2.xml`** — Vector drawable del recurso gráfico «music note2», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_music_note_filled.xml`** — Vector drawable del recurso gráfico «music note filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_music_note_outline.xml`** — Vector drawable del recurso gráfico «music note outline», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_notifications_filled.xml`** — Vector drawable del recurso gráfico «notifications filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_pause_circle_filled.xml`** — Vector drawable del recurso gráfico «pause circle filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_pause_filled.xml`** — Vector drawable del recurso gráfico «pause filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_play_arrow_filled.xml`** — Vector drawable del recurso gráfico «play arrow filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_play_circle_filled.xml`** — Vector drawable del recurso gráfico «play circle filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_playlist_play.xml`** — Vector drawable del recurso gráfico «playlist play», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_queue_music.xml`** — Vector drawable del recurso gráfico «queue music», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_repeat.xml`** — Vector drawable del recurso gráfico «repeat», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_repeat_one.xml`** — Vector drawable del recurso gráfico «repeat one», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_search.xml`** — Vector drawable del recurso gráfico «search», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_security.xml`** — Vector drawable del recurso gráfico «security», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_settings_filled.xml`** — Vector drawable del recurso gráfico «settings filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_shuffle.xml`** — Vector drawable del recurso gráfico «shuffle», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_skip_next_filled.xml`** — Vector drawable del recurso gráfico «skip next filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_skip_previous_filled.xml`** — Vector drawable del recurso gráfico «skip previous filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/ic_timer_filled.xml`** — Vector drawable del recurso gráfico «timer filled», utilizado como icono o elemento visual en la interfaz.
- **`app/src/main/res/drawable/media3_notification_small_icon.xml`** — Define el icono monocromático pequeño utilizado en la notificación multimedia de Media3.

### `app/src/main/res/font/`

- **`app/src/main/res/font/ibmplexsans_bold.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsans_bold`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsans_bold_italic.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsans_bold_italic`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsans_medium.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsans_medium`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsans_medium_italic.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsans_medium_italic`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsans_regular.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsans_regular`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsans_regular_italic.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsans_regular_italic`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsans_semibold.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsans_semibold`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsans_semibold_italic.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsans_semibold_italic`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsans_text.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsans_text`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsans_text_italic.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsans_text_italic`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsansarabic_bold.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsansarabic_bold`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsansarabic_medium.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsansarabic_medium`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsansarabic_regular.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsansarabic_regular`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsansarabic_semibold.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsansarabic_semibold`) empaquetado como recurso de fuente para la tipografía de la aplicación.
- **`app/src/main/res/font/ibmplexsansarabic_text.otf`** — Archivo tipográfico IBM Plex Sans (`ibmplexsansarabic_text`) empaquetado como recurso de fuente para la tipografía de la aplicación.

### `app/src/main/res/mipmap-anydpi-v26/`

- **`app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`** — Define el icono adaptable principal del launcher para Android 8.0 (API 26) y versiones posteriores.
- **`app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`** — Define el icono adaptable del launcher para Android 8.0 (API 26) y versiones posteriores, incluyendo su variante redonda.

### `app/src/main/res/values/`

- **`app/src/main/res/values/strings.xml`** — Contiene los recursos base de valores Android: cadenas predeterminadas de la interfaz y/o definición del tema de la aplicación.
- **`app/src/main/res/values/themes.xml`** — Contiene los recursos base de valores Android: cadenas predeterminadas de la interfaz y/o definición del tema de la aplicación.

### `app/src/main/res/values-ar/`

- **`app/src/main/res/values-ar/strings.xml`** — Contiene las cadenas traducidas al árabe para la interfaz de la aplicación.

### `app/src/main/res/values-en/`

- **`app/src/main/res/values-en/strings.xml`** — Contiene las cadenas traducidas al inglés para la interfaz de la aplicación.

### `app/src/main/res/values-night/`

- **`app/src/main/res/values-night/themes.xml`** — Define los recursos de tema Android para modo nocturno.

### `app/src/main/res/values-night-v29/`

- **`app/src/main/res/values-night-v29/themes.xml`** — Define los recursos de tema Android para modo nocturno en dispositivos API 29 o superior.

### `app/src/main/res/values-v29/`

- **`app/src/main/res/values-v29/themes.xml`** — Define los recursos de tema Android específicos para API 29 o superior.

### `gradle/`

- **`gradle/libs.versions.toml`** — Catálogo centralizado de versiones, plugins y coordenadas de dependencias utilizado por los scripts Gradle.

### `gradle/wrapper/`

- **`gradle/wrapper/gradle-wrapper.jar`** — Implementación ejecutable del Gradle Wrapper; permite iniciar la versión de Gradle declarada sin exigir una instalación global.
- **`gradle/wrapper/gradle-wrapper.properties`** — Configura la distribución y versión de Gradle que descarga y utiliza el Wrapper.

## Observaciones de la estructura

- En esta copia, el directorio que contiene el paquete Kotlin aparece físicamente como `app/src/main/kotlin/github/boludohh/mossic `: hay un espacio al final del nombre `mossic`. Las rutas de este documento conservan ese espacio exactamente como aparece en el archivo ZIP. Conviene comprobarlo antes de renombrar el directorio, porque las rutas del sistema de archivos y el paquete declarado en Kotlin son conceptos distintos.
- El código de integración del reproductor que aparece en este snapshot utiliza BASS (`BassPlayerAdapter.kt`, bindings Java y bibliotecas `.so`). Aunque el repositorio contiene una copia de fuentes de mpv bajo `third-party/`, esa carpeta se excluyó de esta documentación y su presencia por sí sola no implica que mpv esté integrado en el flujo de compilación actual.
- Los archivos `.so` están separados por ABI (`arm64-v8a` y `armeabi-v7a`); cada archivo de ambas carpetas corresponde a la misma biblioteca o plugin compilado para una arquitectura distinta.

---

*Documento generado a partir del contenido de la copia del repositorio proporcionada.*
