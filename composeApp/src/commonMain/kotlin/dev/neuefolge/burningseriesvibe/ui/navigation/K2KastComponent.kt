package dev.neuefolge.burningseriesvibe.ui.navigation

interface K2KastComponent : Component {

    suspend fun k2kastLoad(href: String?)
}