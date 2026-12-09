package dev.neuefolge.burningseriesvibe

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.backHandler
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleOwner
import com.arkivanov.essenty.lifecycle.essentyLifecycle
import dev.neuefolge.burningseriesvibe.model.BSUtil
import dev.neuefolge.burningseriesvibe.other.Constants
import dev.neuefolge.burningseriesvibe.other.DomainVerifier
import dev.neuefolge.burningseriesvibe.other.DownloadManager
import dev.neuefolge.burningseriesvibe.other.PictureInPicture
import dev.neuefolge.burningseriesvibe.other.applyAppLocale
import dev.neuefolge.burningseriesvibe.settings.Settings
import dev.neuefolge.burningseriesvibe.ui.custom.video.pip.enterPIPMode
import dev.neuefolge.burningseriesvibe.ui.custom.video.pip.isActivityStatePipMode
import dev.neuefolge.burningseriesvibe.ui.navigation.RootComponent
import dev.datlag.kast.Kast
import dev.datlag.kast.UnselectReason
import dev.datlag.tooling.decompose.lifecycle.LocalLifecycleOwner
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import dev.datlag.tooling.safeCast
import io.github.aakira.napier.Napier
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking
import org.kodein.di.DIAware
import org.kodein.di.instance
import org.kodein.di.instanceOrNull

class MainActivity : AppCompatActivity() {

    private lateinit var root: RootComponent

    private val localNetworkPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()

        if (Build.VERSION.SDK_INT >= 37 && ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_LOCAL_NETWORK
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            localNetworkPermission.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }

        val di = applicationContext.safeCast<DIAware>()?.di ?: (application as DIAware).di
        val appSettings by di.instance<Settings.PlatformAppSettings>()
        applyAppLocale(runBlocking { appSettings.language.firstOrNull() })

        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge()

        val lifecycleOwner = object : LifecycleOwner {
            override val lifecycle: Lifecycle = essentyLifecycle()
        }
        val httpClient by di.instance<HttpClient>()
        val appContext by di.instanceOrNull<Context>()

        root = RootComponent(
            componentContext = DefaultComponentContext(
                lifecycle = lifecycleOwner.lifecycle,
                backHandler = backHandler()
            ),
            di = di,
            syncId = intent.data?.findSyncId(),
            seriesHref = intent.data?.findSeries()
        )

        Kast.setup(this)
        DownloadManager.setClient(httpClient).setFile(appContext ?: this)
        DomainVerifier.verify(this)
        PictureInPicture.setActive(this.isActivityStatePipMode())

        setContent {
            val appSettings by di.instance<Settings.PlatformAppSettings>()
            LaunchedEffect(Unit) {
                appSettings.increaseStartCounter()
            }

            CompositionLocalProvider(
                LocalLifecycleOwner provides lifecycleOwner,
                LocalEdgeToEdge provides true
            ) {
                App(
                    di = di
                ) {
                    root.render()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        val syncId = intent.data?.findSyncId()
        if (!syncId.isNullOrBlank()) {
            return root.onSync(syncId)
        }

        val href = intent.data?.findSeries()
        if (!href.isNullOrBlank()) {
            return root.onSeries(href)
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()

        if (PictureInPicture.isEnabled) {
            enterPIPMode(this)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)

        PictureInPicture.setActive(isInPictureInPictureMode)
    }

    override fun onDestroy() {
        super.onDestroy()

        Kast.unselect(UnselectReason.disconnected)
        Kast.dispose()
        DomainVerifier.verify(this)

        PictureInPicture.setActive(this.isActivityStatePipMode())
    }

    override fun onStart() {
        super.onStart()

        DomainVerifier.verify(this)
        PictureInPicture.setActive(this.isActivityStatePipMode())
    }

    override fun onResume() {
        super.onResume()

        DomainVerifier.verify(this)
        PictureInPicture.setActive(this.isActivityStatePipMode())
    }

    override fun onPause() {
        super.onPause()

        DomainVerifier.verify(this)
        PictureInPicture.setActive(this.isActivityStatePipMode())
    }

    override fun onRestart() {
        super.onRestart()

        DomainVerifier.verify(this)
        PictureInPicture.setActive(this.isActivityStatePipMode())
    }

    private fun Uri.findSyncId(): String? {
        val matchingHost = this.host.equals(Constants.SYNCING_DOMAIN, ignoreCase = true)
        if (matchingHost) {
            val matchingPath = this.pathSegments.firstOrNull()?.equals("sync", ignoreCase = true) == true

            if (matchingPath) {
                val id = lastPathSegment?.ifBlank {
                    null
                } ?: pathSegments.lastOrNull()?.ifBlank {
                    null
                }

                return id
            }
        }

        return null
    }

    private fun Uri.findSeries(): String? {
        return BSUtil.matchingUrl(this.toString(), this.path)?.let(BSUtil::fixSeriesHref)?.ifBlank { null }
    }
}