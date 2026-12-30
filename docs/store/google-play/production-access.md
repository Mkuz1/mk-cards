# Google Play: apply for production access (MK Cards, com.mkcards.mk)

Play Console › MK Cards › **Dashboard** › "Apply for production" (or **Test and release › Production**) › Start.
Paste the answers below. Replace every `[fill in]` with what really happened in your closed test: Google
reviews these by hand and rejects vague or inaccurate answers. Each text answer needs at least a few
sentences (Google asks for detail).

> **Before the next application (added 2026-12-29):** Play Console holds no tester feedback, so do not claim any
> "Play testing feedback". Write only what testers really said, how it reached us, and which version changed because
> of it. The 2.1.2 fixes came from our own code review, so describe them that way.

---

## Part 1: About your closed test

**1. How easy was it to recruit testers for your app?**
Choose the option that matches your experience: `[fill in: Very difficult / Difficult / Neither / Easy / Very easy]`

**2. Describe the engagement you received from testers during your closed test.**

> [fill in: number] testers installed MK Cards from the closed test track and used it over the 14 days. They were
> colleagues, friends and business contacts who exchange business cards at work, so they used the app the way real
> users would: creating cards in English and Arabic, sharing them by QR code and link with people who did not have
> the app, adding cards to Google Wallet, scanning paper business cards and event badges, and making passes such as
> membership and event cards. [fill in: e.g. most testers opened the app several times a week; a few used it at an
> event to share their card and scan others]. Several tested offline use on purpose by scanning cards without a
> connection and checking that contacts uploaded later.

**3. Provide a summary of the feedback that you received from testers. Include how you collected the feedback.**

> We collected feedback through [fill in: a WhatsApp group with the testers / direct messages and calls / Play
> Console private feedback / email]. The main points were:
> [fill in the real points. Examples of the kind of detail Google wants:
> - the Google Wallet button should look like Google's official one;
> - links to cards should open straight in the app instead of the browser;
> - requests for a place to keep other cards such as memberships and tickets;
> - wish to share a card by tapping phones.]
> Testers were positive about [fill in: e.g. how quickly a card is made, the QR sharing working without the other
> person installing anything, Arabic support].

## Part 2: About your app

**4. Who is the intended audience of your app?**

> Professionals, salespeople, business owners and companies who share contact details at work, meetings and events,
> mainly adults aged 18 and over. Companies use it to give their whole team matching digital business cards.

**5. Describe how your app provides value to users.**

> MK Cards replaces paper business cards. Users make a digital business card in English and Arabic and share it with a
> QR code, a link, an NFC tag, by tapping phones, or from Google Wallet. The person receiving it needs no app: their
> phone opens the card and saves the contact in one tap. Users also scan the paper cards and event badges they receive,
> so contacts are not lost, and can export them or send them to Salesforce. The app keeps personal passes (memberships,
> tickets, IDs) next to the card and works offline. Companies import their staff from a spreadsheet, sign in with
> Microsoft 365 or Google Workspace, and keep every card up to date when people join or leave. Creating an account and
> cards is free and there are no ads.

**6. How many installs do you expect your app to have in your first year?**
Choose honestly; for a new business app `0 to 10K` is the usual answer. `[fill in]`

## Part 3: Production readiness

**7. What changes did you make to your app based on what you learned during your closed test?**

> Based on tester feedback and the pre-launch reports we released versions 2.1.0 and 2.1.1:
> - Added Passes: users can create their own membership cards, tickets and IDs from 23 templates, copy the barcode
>   from the real card with the camera, and add them to Google Wallet.
> - Added "Share by tapping phones": the phone shares the card link over NFC when it touches another phone.
> - Replaced our Google Wallet button with Google's official "Add to Google Wallet" button.
> - Made card links open directly in the app (verified Android App Links).
> - Made the app installable on tablets, Chromebooks and other large screens by removing a portrait-only requirement.
> - Removed unused language resources that came from a library.
> - Moved card scanning to the Cards and Contacts screens to make room for the Passes tab.
> [fill in anything else you changed because of a tester's comment]

**8. How did you decide that your app is ready for production?**

> All main flows were used by testers on their own phones without crashes: registering, creating and editing cards,
> sharing by QR, link and NFC, adding cards and passes to Google Wallet, scanning cards offline and uploading later,
> and deleting an account. The issues testers and the pre-launch report raised were fixed in 2.1.0 and 2.1.1 and
> confirmed by the testers [fill in: e.g. on their devices, Android versions X to Y]. The store listing, data safety
> form, privacy policy (https://mkcards.pages.dev/privacy) and account deletion page
> (https://mkcards.pages.dev/delete-account) are complete, and the web version has been live at
> https://mkcards.pages.dev, which gives us a working support channel (https://mkcards.pages.dev/support).

---

## After Google approves production access (usually within 7 days)

1. **Test and release › Production › Create new release.** Add the bundle already tested in the closed track
   (version **2.1.1**, version code **11**) from the library, or upload `MKCards-2.1.1-play-signed.aab`.
2. Release notes (en-US): use the 2.1.0 and 2.1.1 notes from `dist/google-play-listing.txt`, or:
   ```
   New: Passes. Make student IDs, travel passes, tickets, memberships and loyalty cards from 23 templates or your own design, copy the barcode from your real card, and add them to Google Wallet.
   New: Share by tapping phones. Turn it on in Share, then hold your phone to another phone to open your card on it.
   Google Wallet: the "Add to Google Wallet" button now uses Google's official design.
   ```
3. **Production › Countries / regions:** add all countries (or the ones you sell in).
4. Check **Policy › App content**: privacy policy, app access (demo login `mkdemo`), ads (none), content rating,
   target audience (18+), data safety, and the delete-account URL are all complete; Play shows a warning if not.
5. **Send for review.** First production reviews usually take a few days.
