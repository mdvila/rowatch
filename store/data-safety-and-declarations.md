# Play Console — Data safety form & content declarations (answers to enter)

This is a reference sheet for what to select in Play Console. It's truthful because RoWatch has no
server, no accounts, no SDKs, and collects nothing. If the app ever adds an SDK or any data
collection, this must be revisited.

## Data safety section

**Does your app collect or share any of the required user data types?** → **No.**
- The app has no backend, no analytics/crash SDK, no advertising, and no login.
- Watchlist / outfits / preferences are stored **only on the device**.
- Direct device→Roblox API requests are not "collection or sharing by the developer" (we never
  receive the data). Roblox's own handling is covered by Roblox's policy.

If Play forces the questionnaire anyway, answer each data type: **not collected, not shared.**

**Is all user data encrypted in transit?** → Yes (all Roblox API calls are HTTPS).
**Do you provide a way to request data deletion?** → Not applicable / "Users can delete data" —
uninstalling removes all local data; there is no server-side data to delete.

**Privacy policy URL:** the GitHub Pages URL for `docs/privacy-policy.html` (fill in after Pages is
enabled). Remember to replace `REPLACE_WITH_YOUR_EMAIL` in that file first.

## App content declarations

- **Ads:** No, the app contains no ads.
- **Target audience & content:** 13+ (not child-directed). This keeps the app out of the Families
  program. Do **not** mark it as designed for children.
- **Content rating questionnaire:** answer honestly — no violence, no user-generated content hosted
  by you, no gambling. (The optional donation link is external and unlocks nothing — not in-app
  purchases / not paid digital goods.)
- **News app:** No. **COVID / health:** No. **Government app:** No.
- **Financial features:** No (RAP/price numbers are informational, first-party Roblox data; nothing
  is bought or sold in-app).
- **Data safety "collects no data"** must stay consistent with the privacy policy — both say the same
  thing.

## Permissions (justify if asked)

- `INTERNET` — fetch item/price/avatar data from Roblox's public API.
- `POST_NOTIFICATIONS` — deliver the price/restock alerts the user opted into.
- No location, contacts, storage, camera, or other sensitive permissions are requested.

## Store graphics still needed (you or a designer)

- **App icon (512×512 PNG):** export from the adaptive icon (purple bell + pink dot). The in-app
  adaptive icon is done; Play also wants a flat 512px PNG.
- **Feature graphic (1024×500):** simple brand banner, no Roblox logo.
- **Phone screenshots (min 2, up to 8):** clean captures are in the repo's session notes; recommended
  set: watchlist, search results, item detail, outfit planner (light and/or dark).

## Pre-launch checklist (in order)

1. Decide final name + final `applicationId` (permanent) — see `store/app-name-candidates.md`.
2. Enable GitHub Pages for `docs/`, put your email in `privacy-policy.html`, note the URL.
3. Create the Ko-fi (or similar) page → paste URL into `DonateConfig.DONATE_URL`.
4. Generate a **release keystore** (keep it safe — losing it means you can't update the app).
5. Build a signed release **AAB** (`bundleRelease`), not just the APK.
6. Fill Play Console: listings (`play-listings.md`), data safety (this file), content rating.
7. Check Play account age: personal account created after 2023-11-13 ⇒ closed test 12 testers ×
   14 days before production.
