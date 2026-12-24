// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.inputlogic;

/** Narrow word-end bias. Not a replacement for the editor's own touch hit testing. */
public final class PersonalCursorSnap {
    private PersonalCursorSnap() {}

    public static int deltaToWordEnd(CharSequence text, int position) {
        if (position <= 0 || position >= text.length()) return 0;
        final int lastLetter = Character.codePointAt(text, position);
        if (!Character.isLetter(lastLetter)) return 0;
        final int delta = Character.charCount(lastLetter);
        final int end = position + delta;
        if (end < text.length()) {
            final int next = Character.codePointAt(text, end);
            // Avoid punctuation inside a word, such as apostrophes or hyphens.
            if (!Character.isWhitespace(next) && ".,!?;:)]}…".indexOf(next) < 0) return 0;
        }
        int precedingLetters = 0;
        for (int i = position; i > 0 && precedingLetters < 3;) {
            int cp = Character.codePointBefore(text, i);
            if (!Character.isLetter(cp)) break;
            precedingLetters++;
            i -= Character.charCount(cp);
        }
        return precedingLetters >= 3 ? delta : 0;
    }
}
