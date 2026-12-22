/*
 * Paintroid: An image manipulation application for Android.
 * Copyright (C) 2010-2026 The Catrobat Team
 * (<http://developer.catrobat.org/credits>)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.catrobat.paintroid.test

import org.catrobat.paintroid.LanguageHelper
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class LanguageHelperTest {

    @Test
    fun testResolveEnglishLocaleKeepsBaseEnglish() {
        assertEquals(Locale.ENGLISH, LanguageHelper.resolveEnglishLocale(Locale.ENGLISH))
    }

    @Test
    fun testResolveEnglishLocaleKeepsUsEnglish() {
        assertEquals(Locale.US, LanguageHelper.resolveEnglishLocale(Locale.US))
    }

    @Test
    fun testResolveEnglishLocaleKeepsGbEnglish() {
        assertEquals(Locale.UK, LanguageHelper.resolveEnglishLocale(Locale.UK))
    }

    @Test
    fun testResolveEnglishLocaleMapsRegionalEnglishToGb() {
        val regionalLocales = listOf(
            Locale("en", "IN"),
            Locale("en", "IE"),
            Locale("en", "AU"),
            Locale("en", "CA"),
            Locale("en", "NZ"),
            Locale("en", "ZA")
        )
        for (locale in regionalLocales) {
            assertEquals(Locale.UK, LanguageHelper.resolveEnglishLocale(locale))
        }
    }

    @Test
    fun testResolveEnglishLocaleKeepsNonEnglishLocales() {
        val nonEnglishLocales = listOf(
            Locale.GERMANY,
            Locale.FRANCE,
            Locale("hi", "IN")
        )
        for (locale in nonEnglishLocales) {
            assertEquals(locale, LanguageHelper.resolveEnglishLocale(locale))
        }
    }
}
