package com.navarro.showcase.domain.model

sealed class ShowError(cause: Throwable? = null) : Exception(cause) {
    class NoConnection(cause: Throwable? = null) : ShowError(cause)
    class NotFound(cause: Throwable? = null) : ShowError(cause)
    class Server(val code: Int, cause: Throwable? = null) : ShowError(cause)
    class Unknown(cause: Throwable? = null) : ShowError(cause)
}
