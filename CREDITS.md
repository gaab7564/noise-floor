# Credits

**Code, art, music, sound effects and texts:** Claude, the AI model by Anthropic, working in Claude Code.

**Concept and direction:** [gaab7564](https://github.com/gaab7564).

## Fonts

The bitmap fonts in `ui/src/main/resources/fonts` were converted from the *misc-fixed* family of the X
Window System (`5x8`, `6x13`, `9x15`, `9x15B` and `10x20`), in the version with Unicode characters
maintained by [Markus Kuhn](https://www.cl.cam.ac.uk/~mgk25/ucs-fonts.html). They are in the public domain:

> Public domain font. Share and enjoy.

## Translation models

The files in `core/src/main/resources/translate` are the "tiny" models of
[Firefox Translations](https://github.com/mozilla/translations) from Italian and Swedish into English, made by
Mozilla and the partners of the [Bergamot](https://browser.mt) and [HPLT](https://hplt-project.org) projects.
They are the files that Firefox downloads, unchanged, and they are under the
[Mozilla Public License 2.0](https://mozilla.org/MPL/2.0/). What they were made with is in
[mozilla/translations](https://github.com/mozilla/translations) and
[mozilla/firefox-translations-models](https://github.com/mozilla/firefox-translations-models).

Only these data come from Mozilla: the code that reads and runs them was written for this game.

## Libraries

The app contains only the [Kotlin](https://kotlinlang.org) standard library (Apache License 2.0). There is no
game engine and there are no samples, stock pictures or existing melodies: everything on the screen and in
the loudspeaker is computed by the code.
