package dev.datlag.burningseries.network

import dev.datlag.burningseries.network.state.SearchState

internal data object StateSaver {
    var searchState: SearchState = SearchState.Loading
}