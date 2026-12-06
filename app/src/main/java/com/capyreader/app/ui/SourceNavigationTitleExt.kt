package com.capyreader.app.ui

import com.capyreader.app.R
import com.jocmp.capy.accounts.Source

val Source.savedSearchNavTitle: Int
    get() = when (this) {
        Source.FRESHRSS -> R.string.freshrss_nav_headline_my_labels
        Source.MINIFLUX, Source.MINIFLUX_TOKEN -> R.string.miniflux_nav_headline_tags
        else -> R.string.nav_headline_saved_searches
    }