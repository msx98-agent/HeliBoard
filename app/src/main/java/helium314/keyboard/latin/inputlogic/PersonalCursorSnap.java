// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.inputlogic;

/** Narrow word-boundary bias. Not a replacement for the editor's own touch hit testing. */
public final class PersonalCursorSnap {
    private PersonalCursorSnap() {}

    private static boolean isBoundary(int cp) {
        return Character.isWhitespace(cp) || ".,!?;:()[]{}…".indexOf(cp) >= 0;
    }

    public static int deltaToWordBoundary(CharSequence text, int position) {
        if (position <= 0 || position >= text.length()) return 0;
        int letter = Character.codePointAt(text, position);
        int after = position + Character.charCount(letter);
        if (Character.isLetter(letter)
                && (after == text.length() || isBoundary(Character.codePointAt(text, after)))) {
            int precedingLetters = 0;
            for (int i = position; i > 0 && precedingLetters < 3;) {
                int cp = Character.codePointBefore(text, i);
                if (!Character.isLetter(cp)) break;
                precedingLetters++;
                i -= Character.charCount(cp);
            }
            if (precedingLetters >= 3) return after - position;
        }

        letter = Character.codePointBefore(text, position);
        int before = position - Character.charCount(letter);
        if (Character.isLetter(letter)
                && (before == 0 || isBoundary(Character.codePointBefore(text, before)))) {
            int followingLetters = 0;
            for (int i = position; i < text.length() && followingLetters < 3;) {
                int cp = Character.codePointAt(text, i);
                if (!Character.isLetter(cp)) break;
                followingLetters++;
                i += Character.charCount(cp);
            }
            if (followingLetters >= 3) return before - position;
        }
        return 0;
    }
}
