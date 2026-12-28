# Changelog

All notable changes to this game are listed here. The format is based on
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/). The numbers in parentheses are those of the
[reports](https://github.com/gaab7564/noise-floor/issues?q=is%3Aissue) behind a change.

## [1.1.0] - 2026-12-28

### Added

- Swedish, with its letters on every keyboard of the game. Italian has its accented letters too (#7).
- TRANSLATE, on the report page: turns a report written in Italian or Swedish into English on the phone, without
  internet (#7).
- STORY PROGRESS, in the settings: play again any mission already reached, with or without the conversation before
  it, or delete the whole story (#6).
- During a conversation, a button to go back to what was said before and one to leave for the title (#1).
- A cursor on the calculator: the arrows or a tap on the display move it, and everything can be corrected without
  deleting what comes after (#2).
- TOPIC, on the report page: says what a report is about, which becomes its title (#4).

### Changed

- Reports are written on a page of the game with its own keyboard, no longer in a floating box (#4).
- After SEND the report page is empty again. RESTORE brings the last text back (#4).
- The app grows from 0.25 MB to about 27 MB, because of the translator.

### Fixed

- Long numbers no longer leave the calculator: very large and very small results are written with a power of ten
  (#3).
- On phones with a hole or a notch for the camera the whole height next to it was left empty. Now only the rows
  that are really covered are (#5).

## [1.0.1] - 2026-12-28

### Added

- REPORT, on the title screen: prepares a bug report or a suggestion and opens it in the browser.

### Fixed

- The game closed by itself when a plan went past 240 seconds. Now the longer plan is refused.
- A plan kept after an alarm could become too long with the next set of numbers, and then the game closed every time
  it was opened. Now its last steps are dropped.

## [1.0.0] - 2026-12-27

### Added

- Missions 2 to 10, each with three sets of numbers, and the rest of the story.
- More laws, with their pages in the manual and their keys in the calculator.

### Fixed

- Long lines of dialogue no longer leave their box.

## [0.1.0] - 2026-12-27

### Added

- First preview: the title screen, the settings and the first mission, in English and Italian.

[1.1.0]: https://github.com/gaab7564/noise-floor/compare/v1.0.1...v1.1.0
[1.0.1]: https://github.com/gaab7564/noise-floor/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/gaab7564/noise-floor/compare/v0.1.0...v1.0.0
[0.1.0]: https://github.com/gaab7564/noise-floor/releases/tag/v0.1.0
