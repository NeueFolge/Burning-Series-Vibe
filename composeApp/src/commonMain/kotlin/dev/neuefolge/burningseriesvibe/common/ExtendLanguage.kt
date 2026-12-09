package dev.neuefolge.burningseriesvibe.common

import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.Res
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.english
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.select_default_language
import dev.neuefolge.burningseriesvibe.composeapp.generated.resources.german
import dev.neuefolge.burningseriesvibe.other.CountryImage
import dev.neuefolge.burningseriesvibe.settings.model.Language
import dev.icerock.moko.resources.ImageResource
import kotlinx.collections.immutable.ImmutableSet
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

val Language?.title: StringResource
    get() = when (this) {
        null -> Res.string.select_default_language
        is Language.English -> Res.string.english
        is Language.German.Default -> Res.string.german
    }

val Language?.flags: ImmutableSet<ImageResource>
    get() = CountryImage.getByFlag(this?.code)