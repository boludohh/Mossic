package github.boludohh.mossic

import android.app.Application
import github.boludohh.mossic.core.util.DebugFileLogger
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point.
 *
 * Hilt entry point (`@HiltAndroidApp`): creates the app-wide dependency
 * graph. The database, preferences, repositories and `PlaybackController`
 * are Hilt-managed singletons (see `di/` and the `@Singleton` / `@Inject`
 * annotations of each class), so they are injected by constructor or field
 * instead of being requested from this class.
 *
 * This class holds no state. It only initializes the temporary debug file
 * logger, which appends an app-start marker so a trace file can prove the
 * installed APK contains the current instrumentation.
 */
@HiltAndroidApp
class TwedMusicApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // TODO(position-fix): remove temporary debug file logging.
        DebugFileLogger.init(this)
    }
}