package com.navarro.showcase.ui.common

import androidx.annotation.StringRes
import com.navarro.showcase.R
import com.navarro.showcase.domain.model.ShowError

@StringRes
fun ShowError.messageRes(): Int = when (this) {
    is ShowError.NoConnection -> R.string.error_no_connection
    is ShowError.NotFound -> R.string.error_not_found
    is ShowError.Server -> R.string.error_server
    is ShowError.Unknown -> R.string.error_unknown
}
