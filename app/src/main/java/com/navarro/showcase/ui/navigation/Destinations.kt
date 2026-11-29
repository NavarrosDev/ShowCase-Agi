package com.navarro.showcase.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object ShowListDestination

@Serializable
data class ShowDetailDestination(val showId: Int)
