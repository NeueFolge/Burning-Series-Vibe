package dev.neuefolge.burningseriesvibe.module

import android.content.Context
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.okio.OkioStorage
import coil3.ImageLoader
import coil3.request.allowHardware
import dev.neuefolge.burningseriesvibe.BuildConfig
import dev.neuefolge.burningseriesvibe.BuildKonfig
import dev.neuefolge.burningseriesvibe.Sekret
import dev.neuefolge.burningseriesvibe.common.deviceName
import dev.neuefolge.burningseriesvibe.database.DriverFactory
import dev.neuefolge.burningseriesvibe.firebase.FirebaseFactory
import dev.neuefolge.burningseriesvibe.firebase.initialize
import dev.neuefolge.burningseriesvibe.other.StateSaver
import dev.neuefolge.burningseriesvibe.other.KeystoreSecretCipher
import dev.neuefolge.burningseriesvibe.settings.DataStoreAppSettings
import dev.neuefolge.burningseriesvibe.settings.Settings
import dev.neuefolge.burningseriesvibe.settings.model.AppSettings
import dev.datlag.tooling.Platform
import dev.datlag.tooling.createAsFileSafely
import io.github.aakira.napier.Napier
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import io.ktor.serialization.kotlinx.json.json
import okhttp3.Dns
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.dnsoverhttps.DnsOverHttps
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.kodein.di.DI
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import java.net.InetAddress
import java.util.concurrent.TimeUnit

actual object PlatformModule {

    private const val NAME = "AndroidPlatformModule"
    private const val APP_VERSION = "APP_VERSION"
    private const val DEVICE_NAME = "DEVICE_NAME"

    actual val di: DI.Module = DI.Module(NAME) {
        bindSingleton<OkHttpClient> {
            OkHttpClient.Builder()
                .followRedirects(true)
                .followSslRedirects(true)
                .connectTimeout(3, TimeUnit.MINUTES)
                .readTimeout(3, TimeUnit.MINUTES)
                .writeTimeout(3, TimeUnit.MINUTES)
                .build()
        }
        bindSingleton<Dns> {
            DnsOverHttps.Builder()
                .client(instance())
                .url("https://dns.google/dns-query".toHttpUrl())
                .bootstrapDnsHosts(InetAddress.getByName("8.8.4.4"), InetAddress.getByName("8.8.8.8"))
                .build()
        }
        bindSingleton<HttpClient> {
            HttpClient(OkHttp) {
                followRedirects = true
                engine {
                    config {
                        followRedirects(true)
                        followSslRedirects(true)
                        connectTimeout(3, TimeUnit.MINUTES)
                        readTimeout(3, TimeUnit.MINUTES)
                        writeTimeout(3, TimeUnit.MINUTES)
                        dns(instance())
                    }
                }
                install(ContentNegotiation) {
                    json(instance(), ContentType.Application.Json)
                    json(instance(), ContentType.Text.Plain)
                }
            }
        }
        bindSingleton<HttpClient>("STREAM_CLIENT") {
            HttpClient(OkHttp) {
                followRedirects = true
                engine {
                    config {
                        followRedirects(true)
                        cookieJar(object : CookieJar {
                            private val store = mutableMapOf<String, List<Cookie>>()
                            override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) { store[url.host] = cookies }
                            override fun loadForRequest(url: HttpUrl): List<Cookie> = store[url.host] ?: emptyList()
                        })
                        addInterceptor { chain ->
                            chain.proceed(
                                chain.request().newBuilder()
                                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/137.0.0.0 Mobile Safari/537.36")
                                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                                    .header("Accept-Language", "de,en;q=0.9,en-US;q=0.8")
                                    .build()
                            )
                        }
                    }
                }
            }
        }
        bindSingleton<DataStore<AppSettings>> {
            val app: Context = instance()

            DataStoreFactory.create(
                storage = OkioStorage(
                    fileSystem = FileSystem.SYSTEM,
                    serializer = AppSettings.SettingsSerializer,
                    producePath = {
                        val path = app.filesDir.toOkioPath()
                            .resolve("v6")
                            .resolve("app.settings").also {
                                it.toFile().createAsFileSafely()
                            }

                        path
                    }
                )
            )
        }
        bindSingleton<Settings.PlatformAppSettings> {
            DataStoreAppSettings(instance(), KeystoreSecretCipher())
        }
        bindSingleton<FirebaseFactory> {
            val apiKey = if (StateSaver.sekretLibraryLoaded) Sekret.firebaseApiKey(BuildKonfig.packageName) else null
            val applicationId = if (StateSaver.sekretLibraryLoaded) Sekret.firebaseApplication(BuildKonfig.packageName) else null
            if (!apiKey.isNullOrBlank() && apiKey != "placeholder" && !applicationId.isNullOrBlank() && applicationId != "placeholder") {
                FirebaseFactory.initialize(
                    context = instance(),
                    projectId = Sekret.firebaseProject(BuildKonfig.packageName),
                    applicationId = applicationId,
                    apiKey = apiKey,
                    localLogger = object : FirebaseFactory.Crashlytics.LocalLogger {
                        override fun warn(message: String?) {
                            message?.let { Napier.w(it) }
                        }

                        override fun error(message: String?) {
                            message?.let { Napier.e(it) }
                        }

                        override fun error(throwable: Throwable?) {
                            throwable?.let { Napier.e("", it) }
                        }
                    }
                )
            } else {
                FirebaseFactory.Empty
            }
        }
        bindSingleton<DriverFactory> {
            DriverFactory(
                context = instance()
            )
        }
        bindSingleton<String>(APP_VERSION) {
            BuildConfig.VERSION_NAME
        }
        bindSingleton<String>(DEVICE_NAME) {
            Platform.deviceName(instance())
        }
    }
}

actual fun ImageLoader.Builder.extendImageLoader(): ImageLoader.Builder {
    return this.allowHardware(false)
}