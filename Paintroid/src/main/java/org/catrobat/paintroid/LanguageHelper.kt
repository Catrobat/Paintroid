package org.catrobat.paintroid

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.text.TextUtils
import android.view.View
import java.util.Locale

private const val ENGLISH_LANGUAGE = "en"
private const val US_COUNTRY = "US"
private const val GB_COUNTRY = "GB"

object LanguageHelper {
    fun isCurrentLanguageRTL(): Boolean {
        val layoutDirection = TextUtils.getLayoutDirectionFromLocale(Locale.getDefault())
        return layoutDirection == View.LAYOUT_DIRECTION_RTL
    }

    /**
     * Maps any regional English locale other than `en` and `en-US` to `en-GB` (`Locale.UK`),
     * ensuring Android 5/6 devices fall back to British English instead of default US English.
     */
    fun resolveEnglishLocale(locale: Locale): Locale {
        if (locale.language.equals(ENGLISH_LANGUAGE, ignoreCase = true) &&
            locale.country.isNotEmpty() &&
            !locale.country.equals(US_COUNTRY, ignoreCase = true) &&
            !locale.country.equals(GB_COUNTRY, ignoreCase = true)
        ) {
            return Locale.UK
        }
        return locale
    }

    fun wrapContextWithResolvedLocale(context: Context): Context {
        val configuration = Configuration(context.resources.configuration)
        val currentLocale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.locales[0]
        } else {
            @Suppress("DEPRECATION")
            configuration.locale
        }
        val resolvedLocale = resolveEnglishLocale(currentLocale)
        if (resolvedLocale == currentLocale) {
            return context
        }
        configuration.setLocale(resolvedLocale)
        return context.createConfigurationContext(configuration)
    }
}
