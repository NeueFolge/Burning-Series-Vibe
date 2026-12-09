package dev.neuefolge.burningseriesvibe.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material.icons.rounded.VideoCameraFront
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.Res
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.info_author
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.info_cast
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.info_country
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.info_director
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.info_producer
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.info_production_years
import dev.neuefolge.burningseriesvibe.model.Series
import io.github.aakira.napier.Napier
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun Series.Info.display(
    modifier: Modifier = Modifier
) {
    val mapped = remember(header) { InfoMapping.from(header) }
    val label = mapped?.let { stringResource(it.label) } ?: header
    val useIcon = when (calculateWindowSizeClass().widthSizeClass) {
        WindowWidthSizeClass.Compact -> true
        else -> false
    }

    Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (useIcon && mapped != null) {
                Icon(
                    imageVector = mapped.imageVector,
                    contentDescription = label
                )
            } else {
                Text(
                    text = "$label:",
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            Text(
                text = data,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = true
            )
        }
}

private sealed interface InfoMapping {
    val sourceLabels: List<String>
    val label: StringResource
    val imageVector: ImageVector

    fun isInfo(value: String): Boolean {
        return sourceLabels.any { it.equals(value, ignoreCase = true) }
    }

    data object Year : InfoMapping {
        override val sourceLabels: List<String>
            get() = listOf("Produktionsjahre", "Produktionsjahr")

        override val label: StringResource
            get() = Res.string.info_production_years

        override val imageVector: ImageVector
            get() = Icons.Rounded.DateRange
    }

    data object Actor : InfoMapping {
        override val sourceLabels: List<String>
            get() = listOf("Hauptdarsteller", "Darsteller", "Besetzung")

        override val label: StringResource
            get() = Res.string.info_cast

        override val imageVector: ImageVector
            get() = Icons.Rounded.SportsKabaddi
    }

    data object Producer : InfoMapping {
        override val sourceLabels: List<String>
            get() = listOf("Produzenten", "Produzent")

        override val label: StringResource
            get() = Res.string.info_producer

        override val imageVector: ImageVector
            get() = Icons.Rounded.SupervisorAccount
    }

    data object Director : InfoMapping {
        override val sourceLabels: List<String>
            get() = listOf("Regisseure", "Regisseur")

        override val label: StringResource
            get() = Res.string.info_director

        override val imageVector: ImageVector
            get() = Icons.Rounded.VideoCameraFront
    }

    data object Author : InfoMapping {
        override val sourceLabels: List<String>
            get() = listOf("Autoren", "Autor")

        override val label: StringResource
            get() = Res.string.info_author

        override val imageVector: ImageVector
            get() = Icons.Rounded.Draw
    }

    data object Country : InfoMapping {
        override val sourceLabels: List<String>
            get() = listOf("Land")

        override val label: StringResource
            get() = Res.string.info_country

        override val imageVector: ImageVector
            get() = Icons.Rounded.Public
    }

    companion object {
        fun from(value: String): InfoMapping? {
            return when {
                Year.isInfo(value) -> Year
                Actor.isInfo(value) -> Actor
                Producer.isInfo(value) -> Producer
                Director.isInfo(value) -> Director
                Author.isInfo(value) -> Author
                Country.isInfo(value) -> Country
                else -> null
            }
        }
    }
}
