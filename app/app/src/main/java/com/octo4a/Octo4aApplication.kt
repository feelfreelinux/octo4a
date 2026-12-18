package com.octo4a

import androidx.multidex.MultiDexApplication
import com.bugsnag.android.Bugsnag
import com.octo4a.utils.TLSSocketFactory
import com.octo4a.utils.preferences.MainPreferences
import org.koin.android.ext.koin.androidLogger
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import javax.net.ssl.HttpsURLConnection

class Octo4aApplication : MultiDexApplication() {
    val preferences by lazy { MainPreferences(this) }
    var bugsnagStarted = false

    override fun onCreate() {
        super.onCreate()
        initializeSSLContext()

        // Start Koin
        startKoin {
            // Avoid INFO-level duration measurement, which calls a Kotlin Duration
            // API unavailable in the Kotlin stdlib bundled by this legacy app.
            androidLogger(Level.ERROR)
            androidContext(this@Octo4aApplication)
            modules(appModule)
        }

        if (preferences.enableBugReporting) {
            startBugsnag()
        }
    }

    fun startBugsnag() {
        if (bugsnagStarted) return

        Bugsnag.start(this)
        bugsnagStarted = true
    }

    fun initializeSSLContext() {
        val noSSLv3Factory: TLSSocketFactory = TLSSocketFactory(applicationContext)

        HttpsURLConnection.setDefaultSSLSocketFactory(noSSLv3Factory)
    }
}
