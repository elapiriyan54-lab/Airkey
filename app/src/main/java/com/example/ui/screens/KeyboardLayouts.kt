package com.example.ui.screens

internal data class KeySpec(
    val label: String,
    val code: String,
    val weight: Float = 1f,
    val shiftLabel: String? = null,
    val isModifier: Boolean = false,
    val isLanguageKey: Boolean = false,
    val isTamilVowelSign: Boolean = false
)

internal object KeyboardLayouts {

    fun buildEnglishRows(
        fnModeOn: Boolean,
        capsLockOn: Boolean,
        shiftActive: Boolean
    ): List<List<KeySpec>> {
        val row1 = if (fnModeOn) {
            listOf(
                KeySpec("Esc", "esc", 1.1f),
                KeySpec("Mute", "volumemute"),
                KeySpec("Vol-", "volumedown"),
                KeySpec("Vol+", "volumeup"),
                KeySpec("Prev", "prevtrack"),
                KeySpec("Play", "playpause"),
                KeySpec("Next", "nexttrack"),
                KeySpec("Home", "home"),
                KeySpec("End", "end"),
                KeySpec("PgUp", "pageup"),
                KeySpec("PgDn", "pagedown"),
                KeySpec("←", "left"),
                KeySpec("↑", "up"),
                KeySpec("↓", "down"),
                KeySpec("→", "right")
            )
        } else {
            listOf(
                KeySpec("Esc", "esc", 1.1f),
                KeySpec("F1", "f1"),
                KeySpec("F2", "f2"),
                KeySpec("F3", "f3"),
                KeySpec("F4", "f4"),
                KeySpec("F5", "f5"),
                KeySpec("F6", "f6"),
                KeySpec("F7", "f7"),
                KeySpec("F8", "f8"),
                KeySpec("F9", "f9"),
                KeySpec("F10", "f10"),
                KeySpec("F11", "f11"),
                KeySpec("F12", "f12"),
                KeySpec("Del", "delete", 1.15f)
            )
        }

        val row2 = listOf(
            KeySpec("`", "`", 0.9f, "~"),
            KeySpec("1", "1", 1f, "!"),
            KeySpec("2", "2", 1f, "@"),
            KeySpec("3", "3", 1f, "#"),
            KeySpec("4", "4", 1f, "$"),
            KeySpec("5", "5", 1f, "%"),
            KeySpec("6", "6", 1f, "^"),
            KeySpec("7", "7", 1f, "&"),
            KeySpec("8", "8", 1f, "*"),
            KeySpec("9", "9", 1f, "("),
            KeySpec("0", "0", 1f, ")"),
            KeySpec("-", "-", 1f, "_"),
            KeySpec("=", "=", 1f, "+"),
            KeySpec("Backspace", "backspace", 1.85f)
        )

        val upper = capsLockOn || shiftActive
        fun ch(lower: String) = if (upper) lower.uppercase() else lower

        val row3 = listOf(
            KeySpec("Tab", "tab", 1.45f),
            KeySpec(ch("q"), "q"),
            KeySpec(ch("w"), "w"),
            KeySpec(ch("e"), "e"),
            KeySpec(ch("r"), "r"),
            KeySpec(ch("t"), "t"),
            KeySpec(ch("y"), "y"),
            KeySpec(ch("u"), "u"),
            KeySpec(ch("i"), "i"),
            KeySpec(ch("o"), "o"),
            KeySpec(ch("p"), "p"),
            KeySpec("[", "[", 1f, "{"),
            KeySpec("]", "]", 1f, "}"),
            KeySpec("\\", "\\", 1.25f, "|")
        )

        val row4 = listOf(
            KeySpec("Caps", "capslock", 1.65f, isModifier = true),
            KeySpec(ch("a"), "a"),
            KeySpec(ch("s"), "s"),
            KeySpec(ch("d"), "d"),
            KeySpec(ch("f"), "f"),
            KeySpec(ch("g"), "g"),
            KeySpec(ch("h"), "h"),
            KeySpec(ch("j"), "j"),
            KeySpec(ch("k"), "k"),
            KeySpec(ch("l"), "l"),
            KeySpec(";", ";", 1f, ":"),
            KeySpec("'", "'", 1f, "\""),
            KeySpec("Enter", "enter", 2.05f)
        )

        val row5 = listOf(
            KeySpec("Shift", "shift", 2.15f, isModifier = true),
            KeySpec(ch("z"), "z"),
            KeySpec(ch("x"), "x"),
            KeySpec(ch("c"), "c"),
            KeySpec(ch("v"), "v"),
            KeySpec(ch("b"), "b"),
            KeySpec(ch("n"), "n"),
            KeySpec(ch("m"), "m"),
            KeySpec(",", ",", 1f, "<"),
            KeySpec(".", ".", 1f, ">"),
            KeySpec("/", "/", 1f, "?"),
            KeySpec("Shift", "shift", 2.15f, isModifier = true)
        )

        val row6 = listOf(
            KeySpec("Ctrl", "ctrl", 1.25f, isModifier = true),
            KeySpec("Win", "win", 1.05f, isModifier = true),
            KeySpec("Alt", "alt", 1.05f, isModifier = true),
            KeySpec("EN / தமிழ்", "lang_switch", 1.75f, isLanguageKey = true),
            KeySpec("Space", "space", 4.35f),
            KeySpec("Alt", "alt", 1.05f, isModifier = true),
            KeySpec("Fn", "fn", 1.05f, isModifier = true),
            KeySpec("Ctrl", "ctrl", 1.25f, isModifier = true)
        )

        return listOf(row1, row2, row3, row4, row5, row6)
    }

    /**
     * Full 6-row Tamil Unicode Keyboard (தமிழ் விசைப்பலகை):
     * Row 1: Esc, 1-0, Backspace
     * Row 2: Uyir (Vowels அ–ஔ + ஃ)
     * Row 3: Uyirmei Vowel Signs / Modifiers (், ா, ி, ீ, ு, ூ, ெ, ே, ை, ொ, ோ, ௌ) + Del
     * Row 4: Mei Consonants Part 1 (க–ர)
     * Row 5: Mei Consonants Part 2 + Grantha (ல–ன, ஜ, ஷ, ஸ, ஹ, க்ஷ, ஸ்ரீ) + Enter
     * Row 6: EN / தமிழ் switch, punctuation, Space, arrows
     */
    val tamilRows: List<List<KeySpec>> = listOf(
        // Row 1: Numbers + Backspace
        listOf(
            KeySpec("Esc", "esc", 1.1f),
            KeySpec("1", "1"),
            KeySpec("2", "2"),
            KeySpec("3", "3"),
            KeySpec("4", "4"),
            KeySpec("5", "5"),
            KeySpec("6", "6"),
            KeySpec("7", "7"),
            KeySpec("8", "8"),
            KeySpec("9", "9"),
            KeySpec("0", "0"),
            KeySpec("Backspace", "backspace", 2.0f)
        ),
        // Row 2: Vowels (உயிர் எழுத்துக்கள்)
        listOf(
            KeySpec("அ", "\u0B85"),
            KeySpec("ஆ", "\u0B86"),
            KeySpec("இ", "\u0B87"),
            KeySpec("ஈ", "\u0B88"),
            KeySpec("உ", "\u0B89"),
            KeySpec("ஊ", "\u0B8A"),
            KeySpec("எ", "\u0B8E"),
            KeySpec("ஏ", "\u0B8F"),
            KeySpec("ஐ", "\u0B90"),
            KeySpec("ஒ", "\u0B92"),
            KeySpec("ஓ", "\u0B93"),
            KeySpec("ஔ", "\u0B94"),
            KeySpec("ஃ", "\u0B83")
        ),
        // Row 3: Vowel Signs / Pulli (உயிர்மெய் துணைக் குறியீடுகள்)
        listOf(
            KeySpec("◌்", "\u0BCD", isTamilVowelSign = true),
            KeySpec("◌ா", "\u0BBE", isTamilVowelSign = true),
            KeySpec("◌ி", "\u0BBF", isTamilVowelSign = true),
            KeySpec("◌ீ", "\u0BC0", isTamilVowelSign = true),
            KeySpec("◌ு", "\u0BC1", isTamilVowelSign = true),
            KeySpec("◌ூ", "\u0BC2", isTamilVowelSign = true),
            KeySpec("◌ெ", "\u0BC6", isTamilVowelSign = true),
            KeySpec("◌ே", "\u0BC7", isTamilVowelSign = true),
            KeySpec("◌ை", "\u0BC8", isTamilVowelSign = true),
            KeySpec("◌ொ", "\u0BCA", isTamilVowelSign = true),
            KeySpec("◌ோ", "\u0BCB", isTamilVowelSign = true),
            KeySpec("◌ௌ", "\u0BCC", isTamilVowelSign = true),
            KeySpec("Del", "delete", 1.15f)
        ),
        // Row 4: Consonants 1 (மெய் எழுத்துக்கள்)
        listOf(
            KeySpec("க", "\u0B95"),
            KeySpec("ங", "\u0B99"),
            KeySpec("ச", "\u0B9A"),
            KeySpec("ஞ", "\u0B9E"),
            KeySpec("ட", "\u0B9F"),
            KeySpec("ண", "\u0BA3"),
            KeySpec("த", "\u0BA4"),
            KeySpec("ந", "\u0BA8"),
            KeySpec("ப", "\u0BAA"),
            KeySpec("ம", "\u0BAE"),
            KeySpec("ய", "\u0BAF"),
            KeySpec("ர", "\u0BB0")
        ),
        // Row 5: Consonants 2 + Grantha + Enter
        listOf(
            KeySpec("ல", "\u0BB2"),
            KeySpec("வ", "\u0BB5"),
            KeySpec("ழ", "\u0BB4"),
            KeySpec("ள", "\u0BB3"),
            KeySpec("ற", "\u0BB1"),
            KeySpec("ன", "\u0BA9"),
            KeySpec("ஜ", "\u0B9C"),
            KeySpec("ஷ", "\u0BB7"),
            KeySpec("ஸ", "\u0BB8"),
            KeySpec("ஹ", "\u0BB9"),
            KeySpec("க்ஷ", "\u0B95\u0BCD\u0BB7"),
            KeySpec("ஸ்ரீ", "\u0BB8\u0BCD\u0BB0\u0BC0"),
            KeySpec("Enter", "enter", 1.65f)
        ),
        // Row 6: Language Toggle + Punctuation + Space + Cursor Arrows
        listOf(
            KeySpec("தமிழ் / EN", "lang_switch", 1.85f, isLanguageKey = true),
            KeySpec(",", ",", 0.9f),
            KeySpec(".", ".", 0.9f),
            KeySpec("Space", "space", 4.6f),
            KeySpec("?", "?", 0.9f),
            KeySpec("!", "!", 0.9f),
            KeySpec("←", "left", 1.0f),
            KeySpec("→", "right", 1.0f)
        )
    )
}
