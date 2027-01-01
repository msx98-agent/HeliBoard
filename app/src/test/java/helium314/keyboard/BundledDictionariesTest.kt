// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import helium314.keyboard.latin.BuildConfig
import helium314.keyboard.latin.dictionary.Dictionary
import helium314.keyboard.latin.dictionary.DictionaryFactory
import helium314.keyboard.latin.dictionary.DictionaryInfoUtils
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class BundledDictionariesTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val hebrew = Locale.forLanguageTag("he-IL")
    private val english = Locale.US

    @Test fun englishAndHebrewTextAndEmojiAssets() {
        val expected = setOf("main_en-US.dict", "main_he.dict", "emoji_en.dict", "emoji_he.dict")
        val assets = DictionaryInfoUtils.getAssetsDictionaryList(context).orEmpty().toSet()
        assertTrue(assets.containsAll(expected))
        if (BuildConfig.BUILD_TYPE != "runTests") assertEquals(expected, assets.filter { it.endsWith(".dict") }.toSet())
        for ((locale, name) in listOf(english to "main_en-US.dict", hebrew to "main_he.dict")) {
            assertEquals(name, DictionaryInfoUtils.getBundledDictionaryFilename(locale, Dictionary.TYPE_MAIN, context))
        }
        for ((locale, name) in listOf(english to "emoji_en.dict", hebrew to "emoji_he.dict")) {
            assertEquals(name, DictionaryInfoUtils.getBundledDictionaryFilename(locale, Dictionary.TYPE_EMOJI, context))
            val extracted = assertNotNull(DictionaryInfoUtils.getOrExtractDictForLocaleAndType(locale, Dictionary.TYPE_EMOJI, context))
            assertTrue(extracted.readBytes().contentEquals(context.assets.open("dicts/$name").use { it.readBytes() }))
            assertEquals(extracted, DictionaryInfoUtils.getCachedDictForLocaleAndType(locale, Dictionary.TYPE_EMOJI, context))
            val (cached, pending) = DictionaryFactory.getAvailableDictsForLocale(locale, context, false)
            assertTrue(cached.none { it.name.startsWith("emoji") })
            assertTrue(pending.none { it.startsWith("emoji") })
        }
    }
}
