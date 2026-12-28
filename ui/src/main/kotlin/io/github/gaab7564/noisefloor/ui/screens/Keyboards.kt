package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.text.Language

/** The three rows of letters of each language, more or less where its keyboards have them. */
internal fun lettersOf(language: Language): List<String> = when (language) {
    Language.ENGLISH -> listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
    Language.ITALIAN -> listOf("qwertyuiopè", "asdfghjklòà", "zxcvbnmùìé")
    Language.SWEDISH -> listOf("qwertyuiopå", "asdfghjklöä", "zxcvbnmé")
}
