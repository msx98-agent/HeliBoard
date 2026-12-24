// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard

import helium314.keyboard.latin.inputlogic.PersonalCursorSnap
import kotlin.test.Test
import kotlin.test.assertEquals

class PersonalCursorSnapTest {
    @Test fun terminalLetterSnaps() {
        assertEquals(1, PersonalCursorSnap.deltaToWordBoundary("hello world", 4))
        assertEquals(1, PersonalCursorSnap.deltaToWordBoundary("hello", 4))
        assertEquals(1, PersonalCursorSnap.deltaToWordBoundary("שלום עולם", 3))
        assertEquals(1, PersonalCursorSnap.deltaToWordBoundary("hello!", 4))
    }

    @Test fun firstLetterSnapsBack() {
        assertEquals(-1, PersonalCursorSnap.deltaToWordBoundary("hello world", 1))
        assertEquals(-1, PersonalCursorSnap.deltaToWordBoundary("hello world", 7))
        assertEquals(-1, PersonalCursorSnap.deltaToWordBoundary("שלום עולם", 1))
        assertEquals(-1, PersonalCursorSnap.deltaToWordBoundary("(hello)", 2))
        assertEquals(0, PersonalCursorSnap.deltaToWordBoundary("can't", 1))
    }

    @Test fun interiorAndShortWordsStayExact() {
        assertEquals(0, PersonalCursorSnap.deltaToWordBoundary("hello world", 3))
        assertEquals(0, PersonalCursorSnap.deltaToWordBoundary("the", 2))
        assertEquals(0, PersonalCursorSnap.deltaToWordBoundary("hello-world", 4))
        assertEquals(0, PersonalCursorSnap.deltaToWordBoundary("can't", 2))
        assertEquals(0, PersonalCursorSnap.deltaToWordBoundary("hello ", 5))
    }
}
