package dev.neuefolge.burningseriesvibe.ui.custom

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.datlag.tooling.Platform
import dev.datlag.tooling.compose.platform.colorScheme
import dev.datlag.tooling.compose.platform.typography

/** Shared corner radius scale so every card/pill/sheet in the app reads as one system. */
data object MediaShape {
    val poster = RoundedCornerShape(14.dp)
    val hero = RoundedCornerShape(20.dp)
    val pill = RoundedCornerShape(50)
}

/** Standard width/height for a poster-style card inside a horizontal rail. */
data object MediaSize {
    val posterWidth = 132.dp
    val posterHeight = 198.dp
}

/** Small rounded rating badge, gold on dark to read as a distinct "score" signal. */
@Composable
fun RatingPill(
    rating: Double,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(MediaShape.pill)
            .background(Platform.colorScheme().tertiaryContainer)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = Platform.colorScheme().onTertiaryContainer,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = "%.1f".format(rating),
            style = Platform.typography().labelSmall,
            fontWeight = FontWeight.Bold,
            color = Platform.colorScheme().onTertiaryContainer
        )
    }
}

/** Row title + optional trailing action, used above every horizontal media rail. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = Platform.typography().titleLarge,
            fontWeight = FontWeight.Bold
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, style = Platform.typography().labelLarge)
            }
        }
    }
}

/**
 * One horizontal, edge-bleeding rail: header + scrollable row + scrollbar, the shape every
 * "trending" / "continue watching" / genre shelf shares on a streaming home screen.
 * Replaces the ~15-line header+LazyRow+scrollbar block that used to be copy-pasted per shelf.
 */
fun <T> LazyListScope.mediaRail(
    key: String,
    title: String?,
    items: List<T>,
    itemKey: (T) -> Any,
    itemContent: @Composable (T) -> Unit,
) {
    if (items.isEmpty()) return

    if (title != null) {
        item(key = "$key-header") {
            SectionHeader(title = title)
        }
    }
    item(key = "$key-row") {
        val rowState = rememberLazyListState()

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            LazyRow(
                state = rowState,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(items = items, key = itemKey) { entry ->
                    itemContent(entry)
                }
            }
            HorizontalScrollbar(
                adapter = rememberScrollbarAdapter(rowState),
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                style = localScrollbarStyle().copy(
                    unhoverColor = Platform.colorScheme().secondary,
                    hoverColor = Platform.colorScheme().primary
                )
            )
        }
    }
}
