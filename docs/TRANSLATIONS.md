# Localization and RTL

Persian is the primary product language. English is supported in repository documentation; the Android UI is Persian-first and uses Android RTL support.

## UI rules
- Use Android string resources for user-facing copy; do not hardcode new visible strings in Kotlin.
- Keep technical identifiers, symbols, prices, paths and code in LTR spans/containers.
- Test Persian numerals, decimal separators, dates and timezones deliberately.
- Avoid concatenating translated fragments; use complete localized sentences.
- Keep content descriptions meaningful for screen readers.
- Verify navigation order and icon direction in RTL.
- Trading profile management and trade-editor profile selection have paired Persian/English resources for account/instrument options, unavailable historical links, strict symbol/currency mismatch, advisory sizing and unavailable report-profile labels. Financial inputs use LTR presentation; both resource files currently contain 672 unique keys with exact key parity, checked by the Fast Gate.

## Repository docs
- English README: `README.md`
- Persian README: `README.fa.md`
- Keep feature status, safety boundaries, donation address/network and release state equivalent in both languages.
