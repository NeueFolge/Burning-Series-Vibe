package dev.datlag.burningseries.common

import dev.datlag.burningseries.composeapp.generated.resources.Res
import dev.datlag.burningseries.composeapp.generated.resources.english
import dev.datlag.burningseries.composeapp.generated.resources.select_default_language
import dev.datlag.burningseries.composeapp.generated.resources.german
import dev.datlag.burningseries.model.Home
import dev.datlag.burningseries.other.CountryImage
import dev.datlag.burningseries.settings.model.Language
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

val Home.Episode.Flag.languageByCode: StringResource?
    get() = when {
        this.bestCountryCode.equals(Language.English.code, ignoreCase = true) -> Res.string.english
        this.bestCountryCode.equals(Language.German.Default.code, ignoreCase = true) -> Res.string.german
        else -> null
    }

val Language?.flags: ImmutableSet<ImageResource>
    get() = CountryImage.getByFlag(this?.code)