package com.nanova.language.meliya.core.locale

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
open class AppLocaleManager @Inject constructor() {
    open fun apply(languageCode: String) {
        val tag = when (languageCode) {
            "pt_br" -> "pt-BR"
            "pt-pt" -> "pt-PT"
            else -> languageCode.replace('_', '-')
        }
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }
}
