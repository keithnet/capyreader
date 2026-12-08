package com.jocmp.capy.accounts

import com.jocmp.capy.AccountPreferences
import com.jocmp.capy.ClientCertManager
import com.jocmp.capy.accounts.miniflux.MinifluxOkHttpClient
import com.jocmp.minifluxclient.Miniflux
import java.net.URI


fun Miniflux.Companion.forAccount(
    path: URI,
    preferences: AccountPreferences,
    source: Source,
    clientCertManager: ClientCertManager = ClientCertManager { builder, _ -> builder },
) = create(
        client = MinifluxOkHttpClient.forAccount(path, preferences, source, clientCertManager),
        baseURL = preferences.url.get()
    )

fun withMinifluxPath(url: String): String {
    return if (url.endsWith("/v1") || url.endsWith("/v1/")) {
        url
    } else {
        url.trimEnd('/') + "/v1/"
    }
}

internal fun minifluxShareURL(apiBaseURL: String, shareCode: String): String {
    val trimmed = apiBaseURL.trimEnd('/')
    val root = if (trimmed.endsWith("/v1")) {
        trimmed.removeSuffix("/v1")
    } else {
        trimmed
    }.trimEnd('/')

    return "$root/share/$shareCode"
}
