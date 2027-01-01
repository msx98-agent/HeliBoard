// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard

import helium314.keyboard.keyboard.emoji.OfflineEmojiSearch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OfflineEmojiSearchTest {
    private val index = listOf(File("src/main/assets/emoji/search.tsv"), File("app/src/main/assets/emoji/search.tsv"))
        .first { it.isFile }.useLines { OfflineEmojiSearch.parse(it) }

    @Test fun bundledIndexAndExactNames() {
        assertTrue(index.size > 1800)
        assertEquals(index.size, index.map { it.emoji }.distinct().size)
        assertEquals("🇮🇱", OfflineEmojiSearch.search(index, "flag Israel").first())
        assertEquals("❤️", OfflineEmojiSearch.search(index, "red heart").first())
        assertEquals(listOf("🦖"), OfflineEmojiSearch.search(index, "🦖"))
    }

    @Test fun aliasesAndMultiWordPrefixes() {
        assertTrue("🧃" in OfflineEmojiSearch.search(index, "juice box"))
        assertTrue("🦖" in OfflineEmojiSearch.search(index, "dinosaur"))
        assertTrue("😂" in OfflineEmojiSearch.search(index, "laugh"))
        assertTrue("🇺🇸" in OfflineEmojiSearch.search(index, "uni stat"))
        assertTrue(OfflineEmojiSearch.search(index, "zzzxxyz").isEmpty())
        assertTrue(OfflineEmojiSearch.search(index, "").isEmpty())
    }
}
