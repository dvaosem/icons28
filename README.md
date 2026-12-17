# icons28

Warm-grey line icon pack for Android, by [dvaosem](https://dvaosem.com).

## Install
Download `icons28.apk` from the [latest release](https://github.com/dvaosem/icons28/releases/latest) and install it (allow unknown apps once). New builds install over the old one.

## Apply on Samsung (One UI)
Good Lock > Theme Park > Icon > Create new > Icon pack > icons28. Re-select it after each update.

## Other launchers
Nova, Lawnchair, Niagara and similar: Settings > Icon pack > icons28.

## Layout
- `app/src/main/res/drawable-nodpi/` icon PNGs (256 px)
- `app/src/main/res/xml/appfilter.xml` and `app/src/main/assets/appfilter.xml` app component to icon mapping
- "Share missing apps" button in the app copies the list of installed apps without an icon (label and component)
- `.github/workflows/build-apk.yml` builds the APK and publishes a release on every push to main
