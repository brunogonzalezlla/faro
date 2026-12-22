# Artwork

The Faro mark is original artwork: a rounded screen outline, open at the bottom, with a
four-point sparkle and a soft halo. It is not Apple's AirPlay icon.

| File | Source |
|------|--------|
| `app/src/main/res/drawable/ic_faro_glyph.xml` | the mark, used in the app |
| `app/src/main/res/drawable/ic_launcher_*.xml` | adaptive launcher icon (same paths) |
| `app/src/main/res/drawable-xhdpi/banner.png` | `banner.html` (640×360) |
| `docs/images/hero.png` | `hero.html` (1280×520) |

`mark.js` holds the shared drawing code. The wordmark is set in
[Outfit](https://fonts.google.com/specimen/Outfit) (SIL Open Font License), loaded from Google Fonts,
so rendering needs a network connection:

```sh
chrome() { google-chrome --headless=new --hide-scrollbars --force-device-scale-factor=1 \
  --virtual-time-budget=8000 --window-size="$1" --screenshot="$2" "file://$PWD/$3"; }
chrome 640,360  app/src/main/res/drawable-xhdpi/banner.png art/banner.html
chrome 1280,520 docs/images/hero.png                       art/hero.html
```
