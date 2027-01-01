// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard

import android.content.Context
import android.content.res.AssetManager
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.mockito.Mockito
import java.io.File
import helium314.keyboard.latin.BuildConfig
import helium314.keyboard.latin.dictionary.Dictionary
import helium314.keyboard.latin.dictionary.DictionaryFactory
import helium314.keyboard.latin.dictionary.DictionaryInfoUtils
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class BundledDictionariesTest {
    @get:Rule val temp = TemporaryFolder()

    // Use the real merged APK assets and a mocked Android context; Robolectric currently
    // supports API 36 but the personal fork targets API 37.
    private fun testContext(): Context {
        val buildType = BuildConfig.BUILD_TYPE
        val cap = buildType.replaceFirstChar { it.uppercaseChar() }
        val folder = listOf(File("build/intermediates/assets/$buildType/merge${cap}Assets/dicts"),
            File("app/build/intermediates/assets/$buildType/merge${cap}Assets/dicts")).first { it.isDirectory }
        val assetManager = Mockito.mock(AssetManager::class.java)
        Mockito.`when`(assetManager.list("dicts")).thenReturn(folder.list()!!)
        folder.listFiles()!!.forEach { file ->
            Mockito.`when`(assetManager.open("dicts/${file.name}")).thenAnswer { file.inputStream() }
        }
        return Mockito.mock(Context::class.java).also {
            Mockito.`when`(it.assets).thenReturn(assetManager)
            Mockito.`when`(it.filesDir).thenReturn(temp.newFolder())
        }
    }
    private val hebrew = Locale.forLanguageTag("he-IL")
    private val english = Locale.US

    @Test fun englishAndHebrewTextAndEmojiAssets() {
        val context = testContext()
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
