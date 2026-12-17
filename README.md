# icons28

Warm-grey line icon pack for Android, by [dvaosem](https://dvaosem.com).

## Install
Download `icons28.apk` (warm grey) and/or `icons28-pastel.apk` (pastel, brand colours) and/or `icons28-color.apk` (warm-grey tile, coloured line) from the [latest release](https://github.com/dvaosem/icons28/releases/latest) and install it (allow unknown apps once). New builds install over the old one.

## Apply on Samsung (One UI)
Good Lock > Theme Park > Icon > Create new > Icon pack > icons28, icons28 pastel or icons28 color. Re-select it after each update.

## Other launchers
Nova, Lawnchair, Niagara and similar: Settings > Icon pack > icons28.

## Layout
- `app/src/dark/res/` and `app/src/pastel/res/` icon PNGs (256 px) per style (Gradle product flavors)
- `app/src/main/res/xml/appfilter.xml` and `app/src/main/assets/appfilter.xml` app component to icon mapping
- "Share missing apps" button in the app copies the list of installed apps without an icon (label and component)
- `.github/workflows/build-apk.yml` builds the APK and publishes a release on every push to main
