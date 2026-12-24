// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard

import helium314.keyboard.keyboard.internal.keyboard_parser.LayoutParser
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyData
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

class PersonalLayoutTest {
    private val assets = listOf(File("src/main/assets/layouts"), File("app/src/main/assets/layouts"))
        .first { it.isDirectory }

    @Test fun compactLayoutsParseAndHaveExpectedRows() {
        val layouts = mapOf(
            "main/hebrew.json" to listOf(8, 10, 9),
            "functional/compact_functional.json" to listOf(3, 4),
            "functional/compact_functional_hebrew.json" to listOf(2, 1, 4),
            "symbols/compact_symbols.json" to listOf(10, 10, 5),
            "more_symbols/compact_symbols_shifted.json" to listOf(10, 10, 5),
        )
        layouts.forEach { (name, sizes) ->
            val rows = LayoutParser.parseJsonString(File(assets, name).readText())
            assertEquals(sizes, rows.map { it.size }, name)
        }
        val hebrew = LayoutParser.parseJsonString(File(assets, "main/hebrew.json").readText())
        assertEquals("קראטוןםפ", hebrew[0].joinToString("") { (it as KeyData).label })
    }
}
