# MK Cards: project status

_Source of truth for this app's claude.ai chat. As of 2026-12-07._

Digital business cards: register, make a card at `mkcards.pages.dev/username`, share by link or QR, save contacts and send yours back.

## Current state

| | |
|---|---|
| Versions | Web app **2.7.2**; Android **2.1.1**; iPhone **2.1.1** |
| Platforms | Web, Android (`com.mkcards.mk`), iPhone (`app.mkcards`) |
| Downloads | GitHub release **v2.1.1** in this repo (2026-11-26): `MK-Cards-2.1.1-android.apk` (signed with `~/keys/mk-cards-play-upload.jks`, not the older MKCARDS key) and unsigned `MK-Cards-2.1.1-iphone.ipa` |
| Website / app | **https://mkcards.pages.dev** (Pages proxy) in front of Worker `mkcards` (https://mkcards.mk-uz02.workers.dev); data in a Durable Object |
| Deploy | `worker.yml` auto-deploys `web/` on push to main (Workers token, set 2026-11-26) |
| App Store | iPhone **1.1.0 (build 107)** waiting for review (resubmitted 2026-12-05 with the NFC demo video in the review notes; the 2.1.1 version number applies to the next build) |
| Google Play | Closed testing done (bundle **2.1.1**, code 11). Production access: answers drafted in `docs/store/google-play/production-access.md`, to be submitted by Mohamad in Play Console |

## Rules specific to this app

- Bump `VERSION` in `web/public/sw.js` and `APP_VERSION` in `app.js` on every web change, or returning visitors keep the cached page.
- The app shell must NOT get a canonical tag or app JSON-LD: the Worker rewrites OG tags per shared card.

## Recent changes

- 2026-12-13: New workflow `keep-latest-build.yml`: after each build it deletes older copies of the build files (GitHub Actions artifacts) and keeps only the newest of each, so the account's artifact storage quota doesn't fill up again (it was full on 2026-12-13 and blocked uploads; 803 old artifacts, about 22 GB, were deleted across all repos). Also runs weekly and by hand. GitHub releases are not affected.
- 2026-12-07: Google Play: the production access application was rejected ("requires more testing"). Keep the closed test running with 12+ active testers for 14 more days; reapply from about 2026-12-21.
- 2026-12-07: web **2.7.2**: **Follow MK Apps** row on the landing page with icon buttons for the official MK Apps Instagram, Facebook, Threads and TikTok (the accounts connected in MK Publish).
- 2026-12-06: Google Play closed test completed; production-access answers and release steps drafted (`docs/store/google-play/production-access.md`).
- 2026-12-05: App Store asked (Guideline 2.1) for an NFC demo video of 1.1.0 on a physical iPhone; video link added to the review notes, reply sent, resubmitted.
- 2026-11-26: Worker auto-deploy (PR #2); koussa.net invite (PR #1); SEO (PR #3); landing page shows Android and iPhone downloads, iOS version 2.1.1 to match Android (PR #4); web 2.7.1 (PR #5); 2.7.0 redesigned landing page and styling.

## Open items

- **Google Play production:** Mohamad to fill the `[fill in]` parts (tester numbers and feedback) and apply in Play Console; after approval, release 2.1.1 (code 11) to production.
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
_Last updated 2026-12-06. Update this file with every change to the app._
