package dev.neuefolge.burningseriesvibe.ui.navigation.screen.medium.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import dev.neuefolge.burningseriesvibe.common.bottomShadowBrush
import dev.neuefolge.burningseriesvibe.common.display
import dev.neuefolge.burningseriesvibe.ui.custom.MediaShape
import dev.neuefolge.burningseriesvibe.ui.navigation.screen.medium.MediumComponent
import dev.neuefolge.burningseriesvibe.ui.theme.SchemeTheme
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.platform.colorScheme
import dev.datlag.tooling.decompose.lifecycle.collectAsStateWithLifecycle
import kotlinx.collections.immutable.persistentListOf

/**
 * Full-bleed backdrop with the poster overlapping bottom-left, the layout every detail screen
 * in this genre of app uses so the artwork reads as one hero rather than a thumbnail-in-a-row.
 */
@Composable
internal fun CoverSection(
    component: MediumComponent,
    updater: SchemeTheme.Updater?,
    modifier: Modifier = Modifier
) {
    val cover by component.seriesCover.collectAsStateWithLifecycle(component.seriesData.coverHref)

    Box(
        modifier = modifier.fillMaxWidth().height(260.dp)
    ) {
        AsyncImage(
            model = cover,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            contentDescription = null
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .bottomShadowBrush(Platform.colorScheme().background, alpha = 0.9F)
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AsyncImage(
                modifier = Modifier
                    .width(110.dp)
                    .aspectRatio(0.7F)
                    .clip(MediaShape.poster),
                model = cover,
                contentScale = ContentScale.Crop,
                contentDescription = null,
                onSuccess = { state ->
                    updater?.update(state.painter)
                }
            )

            Column(
                modifier = Modifier.weight(1F),
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Bottom)
            ) {
                val infoList by component.seriesInfo.collectAsStateWithLifecycle(persistentListOf())

                infoList.forEach { info ->
                    info.display(modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
