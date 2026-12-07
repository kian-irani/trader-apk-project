# Bundled typefaces

The Native Android application bundles these typefaces so Persian and Latin typography render consistently offline.

## Vazirmatn

- Purpose: primary Persian UI typeface.
- Files: `app/src/main/res/font/vazirmatn_regular.ttf`, `vazirmatn_medium.ttf`, `vazirmatn_semibold.ttf`, `vazirmatn_bold.ttf`.
- Upstream: [rastikerdar/vazirmatn](https://github.com/rastikerdar/vazirmatn).
- License: SIL Open Font License 1.1; see [OFL-Vazirmatn.txt](licenses/OFL-Vazirmatn.txt).

## Inter

- Purpose: Latin/numeric typography for explicit use in numeric and Latin-only UI elements.
- File: `app/src/main/res/font/inter_variable.ttf`.
- Upstream: [rsms/inter](https://github.com/rsms/inter).
- License: SIL Open Font License 1.1; see [OFL-Inter.txt](licenses/OFL-Inter.txt).

## Implementation

- `TraderTypography` uses bundled Vazirmatn Regular, Medium, SemiBold and Bold weights.
- `TraderLatinFontFamily` exposes the bundled Inter variable font for components that explicitly render Latin/numeric content.
- Font assets are packaged locally; no runtime network fetch or font download is used.
- Keep upstream copyright notices and full OFL texts with the redistributed font binaries.
