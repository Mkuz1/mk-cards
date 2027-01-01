# MK Cards: project status

_Source of truth for this app's claude.ai chat. As of 2027-01-01._

Digital business cards: register, make a card at `mkcards.pages.dev/username`, share by link or QR, save contacts and send yours back.

## Current state

| | |
|---|---|
| Versions | Web app **2.7.2**; Android **2.1.1** (2.1.2, code 12, sent for Google's review for the closed test on 2027-01-01); iPhone **2.1.1** |
| Platforms | Web, Android (`com.mkcards.mk`), iPhone (`app.mkcards`) |
| Downloads | GitHub release **v2.1.1** in this repo (2026-11-26): `MK-Cards-2.1.1-android.apk` (signed with `~/keys/mk-cards-play-upload.jks`, not the older MKCARDS key) and unsigned `MK-Cards-2.1.1-iphone.ipa` |
| Website / app | **https://mkcards.pages.dev** (Pages proxy) in front of Worker `mkcards` (https://mkcards.mk-uz02.workers.dev); data in a Durable Object |
| Deploy | `worker.yml` auto-deploys `web/` on push to main (Workers token, set 2026-11-26) |
| Google Play | Closed testing done (bundle **2.1.1**, code 11). **Production access refused again 2026-12-29** ("requires more testing"; first refusal 2026-12-07) |
| App Store | iPhone **1.1.0 (build 107)** resubmitted 2026-12-29 with a filmed NFC demo video (iPhone + tag) in the review notes; the 2.1.1 version number applies to the next build |

## Rules specific to this app

- Bump `VERSION` in `web/public/sw.js` and `APP_VERSION` in `app.js` on every web change, or returning visitors keep the cached page.
- The app shell must NOT get a canonical tag or app JSON-LD: the Worker rewrites OG tags per shared card.

## Recent changes

- 2027-01-01: **2.1.2 (code 12) uploaded and sent for Google's review for the closed test (Alpha)** at Mohamad's request, not production. Full rollout to testers once approved; until then testers stay on 2.1.1. Google accepted the new upload key. Same phones and tablets as 2.1.1; the only warning is the optional native debug symbols file. Release notes in English, Arabic and French.
- 2026-12-30: **Google Play upload key reset requested** (Mohamad's choice): the key Play expected could not be found, so Play will accept `~/keys/mk-cards-play-upload.jks` from **2027-01-01, 09:18 Dubai**. 2.1.2 (code 12) is already signed with it. Mohamad approved uploading it to the closed test only, not production.
- 2026-12-29: **Android 2.1.2 (code 12) prepared for the closed test, not uploaded.** New "Send feedback" (Account and welcome screen; opens the person's email app). Fixes found by code review, not by testers: the app could crash when the server refused a scanned or typed contact (it now shows the reason and keeps the form); contacts saved offline could be uploaded twice; the offline copy could be damaged if the app closed while saving; links lost their query part; an old sign-in link could run again when the screen was rebuilt; logging out now warns about contacts not uploaded; a waiting contact can be deleted; updates ask before restarting. Tests: `OfflineContactsTest`. Release notes: `docs/store/google-play/release-notes-2.1.2.md`.
- 2026-12-29: Google Play refused production access again. Play Console holds no tester feedback, and the test build had not changed since 19 Nov.
- 2026-12-29: App Review (24 Dec, Guideline 2.1) asked for the NFC feature filmed with the iPhone and the tag in frame, not a screen recording. Mohamad filmed it; link put in the review notes (section 1) and 1.1.0 (107) resubmitted. Video: https://photos.icloud.com/shared/album/034vi1Iz6GX4cZHZ7a7_MeN-w. Apple needs an updated video with every iOS submission that keeps NFC.
- 2026-12-28: Google Play: applied again for production access after 14 more days of closed testing (Mohamad asked). Google emails the account owner. If refused, publish a new test version and get testers active before the next try: Play showed only 4 active devices in 28 days.
- 2026-12-25: **Saving at the same moment is safe** (Mohamad asked for the race-condition fixes). Server only, no version bump: saving the company settings no longer deletes the printed card design; settings, logo, print files and company sign-in saved together are all kept; the 10-card and pass limits hold; two sign-ups with one name give a clear message. Test: `web/scripts/test-races.mjs` (local Worker). A design that was already deleted by this bug has to be uploaded again.
- 2026-12-18: **Store listings refreshed for reach** (Mohamad: every listing should show all features in a catchy way with better store SEO). Google Play: short description typo fixed ("Create &Share"), Arabic and French listings. App Store: keyword "salesforce" replaced by "crm,lead" (Apple refuses other companies' names in keywords), Arabic and French listings ready for the next version. All text in `store/listing-refresh.json`.
- 2026-12-18: **Build files (GitHub Actions artifacts) now expire sooner** so the account's artifact storage stops filling up (it blocked MK Draw and MK Board builds on 18 Dec): 3 days for builds and screenshots, 7 days for store files (Play bundle, Microsoft Store package). Releases are unaffected; download a store file within 7 days of its run. Old artifacts were deleted by hand the same day.
- 2026-12-18: **Website SEO**: the home page keeps its full title after the app loads (app.js reset it to just "MK Cards", which is what Google saw); card pages still set their own.
- 2026-12-18: Pricing plan no longer names other business-card apps: the market section shows price ranges only; the app-by-app research is kept outside the repo.
- 2026-12-18: **Website SEO** (mkcards.pages.dev): fuller default meta description (144 chars; shared cards still get their own from the Worker); sitemap date.
- 2026-12-17: Paid plans proposed (`docs/business/pricing-and-marketing-plan.md`): Free + Pro ($5.99/mo, $47.99/yr) for individuals; Team ($4.50/user/mo yearly) and Business ($7/user/mo yearly) for companies, minimum 5 users; Enterprise custom; NFC cards and event packs as add-ons; market prices, features to add and a 90-day marketing plan. Not built yet: waiting for Mohamad's decisions.
- 2026-12-13: New workflow `keep-latest-build.yml`: after each build it deletes older copies of the build files (GitHub Actions artifacts) and keeps only the newest of each, so the account's artifact storage quota doesn't fill up again (it was full on 2026-12-13 and blocked uploads; 803 old artifacts, about 22 GB, were deleted across all repos). Also runs weekly and by hand. GitHub releases are not affected.
- 2026-12-07: Google Play: the production access application was rejected ("requires more testing"). Keep the closed test running with 12+ active testers for 14 more days; reapply from about 2026-12-21.
- 2026-12-07: web **2.7.2**: **Follow MK Apps** row on the landing page with icon buttons for the official MK Apps Instagram, Facebook, Threads and TikTok (the accounts connected in MK Publish).
- 2026-12-06: Google Play closed test completed; production-access answers and release steps drafted (`docs/store/google-play/production-access.md`).
- 2026-12-05: App Store asked (Guideline 2.1) for an NFC demo video of 1.1.0 on a physical iPhone; video link added to the review notes, reply sent, resubmitted.
- 2026-11-26: Worker auto-deploy (PR #2); koussa.net invite (PR #1); SEO (PR #3); landing page shows Android and iPhone downloads, iOS version 2.1.1 to match Android (PR #4); web 2.7.1 (PR #5); 2.7.0 redesigned landing page and styling.

## Open items

- **Paid plans:** Mohamad to approve prices, currency, Stripe account, store paid-app agreements, NFC printer partner and domain (section 6 of `docs/business/pricing-and-marketing-plan.md`). Then build billing (Stripe + Apple/Google subscriptions) and plan limits, and move Cloudflare to Workers Paid.
- **Google Play production:** wait for Google's review of 2.1.2 (code 12) in the closed test. Then keep 12+ testers opted in and really using it for 14 days, collect their feedback, then reapply, about two weeks after testers get 2.1.2.
- **App Store:** waiting for Apple's review of 1.1.0.
- **Requested 2026-11-26, in progress:** make the iPhone/iPad app match the Android app 100% (interface and features), and add in-app update notices on Android and iOS when a new GitHub release is published.

## Rules for every MK app (decided in the MK APPS project)

- **This file is the hand-off to the app's own Claude chat.** That chat reads it from GitHub through Project knowledge. Every change to this app (code, release, store, website, decision) must also update this file in the same PR or commit.
- **Nothing local-only.** Every asset, store file and site file lives in the app's GitHub repo. Signing keys and passwords are the only exception and are never committed (they stay in `~/keys` on the Mac).
- **Websites deploy themselves** to Cloudflare Pages from GitHub Actions on push (secrets `CLOUDFLARE_API_TOKEN` / `CLOUDFLARE_ACCOUNT_ID` are set on the repo). No manual or terminal deploys.
- **Every app site invites visitors to https://www.koussa.net** (the MK Apps showcase, source in `Mkuz1/MK-APPS`, served by Cloudflare project `mkuzapps`). Keep that card when editing the site, and update the app's row in `MK-APPS/build.py` when platforms, versions or store links change.
- **SEO and share previews (done 2026-11-26):** keep the OG + Twitter tags with an absolute 1200x630 image under 300 KB, canonical, favicon.ico + 192/512 icons + 180 px touch icon, web manifest, robots.txt, sitemap.xml and SoftwareApplication JSON-LD. When replacing a share image, give it a new file name so WhatsApp refreshes its cache.
- **Store badges only for what is really live.** Re-check the App Store / Play page before adding a badge.
- **Mohamad merges pull requests himself** (Claude Code's auto mode on the Mac blocks `gh pr merge`).

---
_Last updated 2027-01-01. Update this file with every change to the app._
