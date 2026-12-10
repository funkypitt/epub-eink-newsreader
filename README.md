# ePub Magazine Reader

> **No longer updated (December 2026).** This app is no longer developed and receives no fixes. Its last version, 0.3.0, stays available in the releases and in the F-Droid repository; the source stays here under its licence.

Reads the day's newspapers and magazines delivered as EPUB — by Calibre's news recipes or a
generator of your own. An issue opens as a contents page, one card per article by section,
then each article on its own page, with previous / contents / next always on top. Pages, not
scrolling: made for e-ink. An ordinary book opens the same way, one card per chapter.
A fork of [Book's Story](https://github.com/Acclorite/book-story).

## Key points

* An EPUB whose layout is an issue (title page, contents, one chapter per article) opens with
  its sections and articles; any other EPUB opens the same way, one card per chapter under a
  single heading. Other formats are not read.
* The contents are paginated to the screen: category, title and, when the issue has one, the
  article's picture. Tap a card to read; the header goes to the previous article, the
  contents, the next.
* New issues can be fetched from a WebDAV folder (kDrive, Nextcloud…): settings → sync. Files
  already on the phone are skipped, and so is an issue you deleted: deleting an issue removes
  its file and it does not come back at the next sync (the sync settings can forget the
  deleted ones, to fetch them again). The sync settings say what the issues take on the phone
  and can let the synced ones leave by themselves after a week, a month or three months —
  unless an issue is kept on the phone, from its page. The link or the account can be
  exported and imported as the Reader's credentials file shared by the Reader's apps.
* With the dark theme, the articles themselves are shown white on black, whatever colours the
  magazine asks for; pictures are left as they are.
* The library, the themes and the settings come from Book's Story; the reading screen is this
  app's own.
* It installs beside Book's Story under its own id, `com.freedomfighter.magazinereader`
  (builds before 0.2.24 used another id and must be uninstalled by hand).

How the issues are recognised and laid out: [MAGAZINE-READER-phases-1-2.md](MAGAZINE-READER-phases-1-2.md).

## Install


[<img src="docs/badge_obtainium.png" alt="Get it on Obtainium" height="48">](https://gallaz.ch/eink/#epub-eink-newsreader)

- **F-Droid** (recommended, updates arrive by themselves): add the repository from [gallaz.ch/eink](https://gallaz.ch/eink/#fdroid), or the address `https://funkypitt.github.io/fdroid-repo/repo` in F-Droid.
- **Obtainium**: tap the badge on the phone, or add `https://github.com/funkypitt/epub-eink-newsreader` in Obtainium.
- **APK**: attached to the [latest release](../../releases/latest). No automatic updates.

All three deliver the same file, with the same signature.

## Build

`./gradlew assembleRelease` (JDK 17+, Android SDK).

## Screenshots

<img src="docs/screenshot-1.png" width="30%" /> <img src="docs/screenshot-2.png" width="30%" />

## Crédits / Credits

Basé sur / Based on [Book's Story](https://github.com/Acclorite/book-story) by Acclorite, GPL-3.0-only. Voir / see `NOTICE.md`.

© 2026 Pierre Gallaz. Développé avec [Claude Code](https://claude.com/claude-code) (Anthropic).
Licence GPL-3.0, voir `LICENSE`.

© 2026 Pierre Gallaz. Developed with [Claude Code](https://claude.com/claude-code) (Anthropic).
GPL-3.0 licence, see `LICENSE`.
