package dev.neuefolge.burningseriesvibe.network

import dev.neuefolge.burningseriesvibe.network.state.SearchState

internal data object StateSaver {
    var searchState: SearchState = SearchState.Loading
}