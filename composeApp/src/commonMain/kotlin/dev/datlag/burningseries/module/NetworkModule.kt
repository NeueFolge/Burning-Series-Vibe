package dev.datlag.burningseries.module

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import coil3.svg.SvgDecoder
import de.jensklingenberg.ktorfit.ktorfit
import dev.datlag.burningseries.BuildKonfig
import dev.datlag.burningseries.Sekret
import dev.datlag.burningseries.common.nullableFirebaseInstance
import dev.datlag.burningseries.github.GitHub
import dev.datlag.burningseries.github.createGitHub
import dev.datlag.burningseries.network.EpisodeStateMachine
import dev.datlag.burningseries.network.MovieStateMachine
import dev.datlag.burningseries.network.MovieStreamStateMachine
import dev.datlag.burningseries.network.OpenSubtitles
import dev.datlag.burningseries.network.SaveStateMachine
import dev.datlag.burningseries.network.SearchStateMachine
import dev.datlag.burningseries.network.SeriesStateMachine
import dev.datlag.burningseries.network.TMDB
import dev.datlag.burningseries.network.TmdbHomeStateMachine
import dev.datlag.burningseries.other.SyncHelper
import dev.datlag.burningseries.other.UpdateChecker
import dev.datlag.tooling.compose.ioDispatcher
import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json
import okio.FileSystem
import org.kodein.di.DI
import org.kodein.di.bindProvider
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import org.kodein.di.instanceOrNull

data object NetworkModule {

    const val NAME = "NetworkModule"

    val di = DI.Module(NAME) {
        import(DatabaseModule.di)

        bindSingleton<Json> {
            Json {
                ignoreUnknownKeys = true
                isLenient = true
            }
        }
        bindSingleton<ImageLoader> {
            ImageLoader.Builder(instance<PlatformContext>())
                .components {
                    add(KtorNetworkFetcherFactory(instance<HttpClient>()))
                    add(SvgDecoder.Factory())
                }
                .memoryCache {
                    MemoryCache.Builder()
                        .maxSizePercent(instance<PlatformContext>())
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "image_cache")
                        .maxSizeBytes(512L * 1024 * 1024) // 512 MB
                        .build()
                }
                .crossfade(true)
                .extendImageLoader()
                .build()
        }
        bindProvider<SearchStateMachine> {
            SearchStateMachine(
                client = instance(),
                apiKey = runCatching { Sekret.tmdbApiKey(BuildKonfig.packageName) }.getOrNull() ?: "",
                crashlytics = nullableFirebaseInstance()?.crashlytics
            )
        }
        bindProvider<SeriesStateMachine> {
            SeriesStateMachine(
                client = instance(),
                crashlytics = nullableFirebaseInstance()?.crashlytics
            )
        }
        bindProvider<EpisodeStateMachine> {
            EpisodeStateMachine(
                client = instance(),
                streamClient = instanceOrNull("STREAM_CLIENT"),
                firebaseAuth = nullableFirebaseInstance()?.auth,
                fireStore = nullableFirebaseInstance()?.store,
                crashlytics = nullableFirebaseInstance()?.crashlytics
            )
        }
        bindProvider<MovieStateMachine> {
            MovieStateMachine(
                client = instance(),
                apiKey = runCatching { Sekret.tmdbApiKey(BuildKonfig.packageName) }.getOrNull() ?: "",
                crashlytics = nullableFirebaseInstance()?.crashlytics
            )
        }
        bindProvider<MovieStreamStateMachine> {
            MovieStreamStateMachine(
                client = instanceOrNull<HttpClient>("STREAM_CLIENT") ?: instance()
            )
        }
        bindProvider<TmdbHomeStateMachine>("movie") {
            val tmdbClient: HttpClient = instance()
            val tmdbApiKey = runCatching { Sekret.tmdbApiKey(BuildKonfig.packageName) }.getOrNull() ?: ""
            TmdbHomeStateMachine(
                crashlytics = nullableFirebaseInstance()?.crashlytics,
                fetchTrending = { lang -> TMDB.trending(tmdbClient, tmdbApiKey, lang) },
                fetchTopRated = { lang -> TMDB.topRated(tmdbClient, tmdbApiKey, lang) },
                fetchPopular = { lang -> TMDB.popular(tmdbClient, tmdbApiKey, lang) }
            )
        }
        bindProvider<TmdbHomeStateMachine>("series") {
            val tmdbClient: HttpClient = instance()
            val tmdbApiKey = runCatching { Sekret.tmdbApiKey(BuildKonfig.packageName) }.getOrNull() ?: ""
            TmdbHomeStateMachine(
                crashlytics = nullableFirebaseInstance()?.crashlytics,
                fetchTrending = { lang -> TMDB.trendingSeries(tmdbClient, tmdbApiKey, lang) },
                fetchTopRated = { lang -> TMDB.topRatedSeries(tmdbClient, tmdbApiKey, lang) },
                fetchPopular = { lang -> TMDB.popularSeries(tmdbClient, tmdbApiKey, lang) }
            )
        }
        bindProvider<OpenSubtitles> {
            OpenSubtitles(
                client = instance(),
                apiKey = runCatching { Sekret.openSubtitlesApiKey(BuildKonfig.packageName) }.getOrNull() ?: "",
                userAgent = instanceOrNull<String>("APP_VERSION")?.let { "Burning Series Vibe v$it" } ?: "Burning Series Vibe"
            )
        }
        bindProvider<SaveStateMachine> {
            SaveStateMachine(
                client = instance(),
                streamClient = instanceOrNull("STREAM_CLIENT"),
                firebaseAuth = nullableFirebaseInstance()?.auth,
                fireStore = nullableFirebaseInstance()?.store,
                crashlytics = nullableFirebaseInstance()?.crashlytics
            )
        }
        bindSingleton<GitHub> {
            val ktorfit = ktorfit {
                httpClient(instance<HttpClient>())
                baseUrl("https://api.github.com/")
            }
            ktorfit.createGitHub()
        }
        bindSingleton<UpdateChecker> {
            UpdateChecker(
                github = instance(),
                appVersion = instanceOrNull("APP_VERSION")
            )
        }
        bindSingleton<SyncHelper> {
            SyncHelper(
                appSettings = instance()
            )
        }
    }
}