// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard

import helium314.keyboard.latin.inputlogic.PersonalCursorSnap
import kotlin.test.Test
import kotlin.test.assertEquals

class PersonalCursorSnapTest {
    @Test fun terminalLetterSnaps() {
        assertEquals(1, PersonalCursorSnap.deltaToWordEnd("hello world", 4))
        assertEquals(1, PersonalCursorSnap.deltaToWordEnd("hello", 4))
        assertEquals(1, PersonalCursorSnap.deltaToWordEnd("שלום עולם", 3))
        assertEquals(1, PersonalCursorSnap.deltaToWordEnd("hello!", 4))
    }

    @Test fun interiorAndShortWordsStayExact() {
        assertEquals(0, PersonalCursorSnap.deltaToWordEnd("hello world", 3))
        assertEquals(0, PersonalCursorSnap.deltaToWordEnd("the", 2))
        assertEquals(0, PersonalCursorSnap.deltaToWordEnd("hello-world", 4))
        assertEquals(0, PersonalCursorSnap.deltaToWordEnd("can't", 2))
        assertEquals(0, PersonalCursorSnap.deltaToWordEnd("hello ", 5))
    }
}
