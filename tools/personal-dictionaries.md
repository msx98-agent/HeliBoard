# Dictionaries shipped in personal builds

The binaries are checked into app/src/main/assets/dicts. No runtime download is
required. Additional upstream text dictionaries remain in the repository for the
runTests build, but are excluded from installable personal builds.

| File | Source | SHA-256 |
| --- | --- | --- |
| main_en-US.dict | Existing HeliBoard/AOSP English (US) | bd950ef4b57655120eee65cee62a5d216a63f721d9a8bb759ce2022437840443 |
| main_he.dict | [Hspell-based HeliBoard dictionary](https://codeberg.org/Helium314/aosp-dictionaries/src/branch/main/dictionaries/main_he.dict) | 8410c262ef526cf1b7c818c2be1a6ae0dd86ec131eddb48f9c067edca615573e |
| emoji_en.dict | [CLDR/Signal English emoji dictionary](https://codeberg.org/Helium314/aosp-dictionaries/src/branch/main/emoji_cldr_signal_dictionaries/emoji_en.dict) | 4102dd0cbed74fd1f81f69ce99ec07e6c474f257501f8273338cfb2725fd85c4 |
| emoji_he.dict | [CLDR/Signal Hebrew emoji dictionary](https://codeberg.org/Helium314/aosp-dictionaries/src/branch/main/emoji_cldr_signal_dictionaries/emoji_he.dict) | 88c1b7a4f846d31b0da61bd1018b735831da5d96627a7d0e78d5145a0582ba6e |

Upstream [emoji source attribution](https://codeberg.org/Helium314/aosp-dictionaries/src/branch/main/emoji_cldr_signal_wordlists/emoji_cldr_signal.source):
[Unicode CLDR JSON](https://github.com/unicode-org/cldr-json) (Unicode License v3)
and [Signal emoji-search-index](https://github.com/signalapp/emoji-search-index)
(AGPL-3.0), combined by eranl. Corresponding combined wordlists and dictionary
building tools are available in the upstream dictionary repository.

Hebrew text is derived from Hspell by Nadav Har'El and Dan Kenigsberg;
[upstream source information](https://codeberg.org/Helium314/aosp-dictionaries/src/branch/main/wordlists/main_he.source).
