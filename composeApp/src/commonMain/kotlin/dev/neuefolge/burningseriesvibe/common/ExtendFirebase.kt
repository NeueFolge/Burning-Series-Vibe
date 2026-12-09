package dev.neuefolge.burningseriesvibe.common

import dev.neuefolge.burningseriesvibe.firebase.FirebaseFactory
import dev.neuefolge.burningseriesvibe.model.common.name
import dev.neuefolge.burningseriesvibe.ui.navigation.Component

fun FirebaseFactory.Crashlytics.screen(value: Component) {
    this.customKey("Screen", value::class.name)
}