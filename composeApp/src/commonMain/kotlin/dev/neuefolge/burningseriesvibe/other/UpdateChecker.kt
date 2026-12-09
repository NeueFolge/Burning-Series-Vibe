package dev.neuefolge.burningseriesvibe.other

import dev.neuefolge.burningseriesvibe.github.GitHub
import dev.neuefolge.burningseriesvibe.github.model.GitHubRelease
import dev.datlag.tooling.async.suspendCatching
import dev.datlag.tooling.compose.ioDispatcher
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

/**
 * Checks the latest GitHub release of this app once on creation.
 * [release] holds it only if it is newer than the installed version.
 */
class UpdateChecker(
    private val github: GitHub,
    private val appVersion: String?
) {

    @OptIn(DelicateCoroutinesApi::class)
    val release: StateFlow<GitHubRelease?> = flow {
        emit(
            suspendCatching {
                github.getLatestRelease(Constants.GITHUB_OWNER_NAME, Constants.GITHUB_REPO_NAME)
            }.getOrNull()?.asUpdateOrNull(appVersion)
        )
    }.flowOn(ioDispatcher()).stateIn(
        scope = GlobalScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )
}
