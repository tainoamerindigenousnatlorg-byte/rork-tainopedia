# TAINOPEDIA branding rules (from the owner)

- The original stacked logo is `android-tainopedia/app/src/main/assets/brand/tainopedia-logo-original.png`. Keep it unchanged for splash screens and other branding.
- Every current and future page shows `TainopediaHeader`, fixed at the top: original emblem (56-64dp wide), 8dp gap, TAINOPEDIA lettering, search icon and then the menu at the far right, 16dp side padding, warm-white background.
- The app shell in `AppNavigation.kt` provides that header. Pages never add their own; Back sits in the page below it and never moves the logo.
- Never redraw, recolor, stretch or substitute the logo, and never fall back to typed text. `android-tainopedia/scripts/extract-logo.py` only crops and scales the original.
- Logo files are bundled in the app, so they load offline.
