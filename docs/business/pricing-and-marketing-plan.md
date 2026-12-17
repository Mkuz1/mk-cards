# MK Cards: product analysis, competitors, pricing and marketing plan

_Prepared 2026-12-17. Competitor prices are from vendor pages and review sites in December 2026; several vendors
publish conflicting figures, so re-check before printing any comparison._

---

## 1. What MK Cards does today

| Area | Features |
|---|---|
| **Cards** | Up to 10 cards per person (work, clients, events…), English + Arabic on every card, photo and logo, colours and styles, card switched off with a message when someone leaves |
| **Sharing** | Link and QR (works offline), Apple Wallet and Google Wallet passes, NFC tag writing (iPhone and Android), tap phones to share (Android), share sheet, WhatsApp |
| **Receiving** | Visitors save the contact in one tap without an app, and can send their own details back (two-way exchange) |
| **Lead capture** | AI reading of paper business cards and event badges, offline scanning with upload later, contacts list, CSV export, Salesforce lead push |
| **Passes** | 23 templates (IDs, tickets, memberships, loyalty, boarding passes…), own designs, copy a real barcode with the camera, add to Apple/Google Wallet |
| **Branding tools** | Email signatures, video-call backgrounds in 7 colours |
| **Analytics** | Views, contact saves, calls, emails, WhatsApp taps per card, 30-day chart, CSV |
| **Companies** | Admin console, CSV import with usernames and temporary passwords, staff export with all links, Microsoft 365 / Google sign-in, one card design per company, print-ready SVG cards (front and back) for the whole team, company Salesforce connection, activity export |
| **Platforms** | Web, iPhone, Android (native apps, offline) |

### Strengths no leader has together
1. **Arabic built in** on every card (right-to-left, Arabic fonts). Popl, HiHello, Blinq and Linq are English-first.
2. **Both Apple Wallet and Google Wallet** for cards *and* personal passes. Passes inside a business-card app is unique.
3. **Print-ready card designer** for companies: the same data produces the digital and the printed card.
4. **AI card and badge scanning included**, offline-capable.
5. **Very low running cost** (Cloudflare), so prices can undercut the US leaders and still make a high margin.

### Weak spots to fix before charging
- **No payments yet**: no Stripe, no in-app subscriptions, no plan limits in the code.
- **Store presence**: App Store 1.1.0 is in review; Google Play production access must be re-applied for (from about 2026-12-21).
- **Hosting is on Cloudflare's free plan**: move to Workers Paid ($5/month) before launch so paid users never hit daily limits.
- **No physical NFC cards to sell**, which is the main revenue and the first thing buyers ask for in this category.
- **Only Salesforce**: Gulf SMEs mostly use HubSpot, Zoho and Microsoft Dynamics.
- **Domain**: `mkcards.pages.dev` looks unfinished for a paid product; buy a short domain (for example `mkcards.app` or `mk.cards`).

---

## 2. Market and competitors

The digital business card market is about **USD 217–239 million in 2026**, growing **9–12% a year**
(Mordor Intelligence, Research Nester). North America is the largest region; Asia and the Middle East grow fastest.

| | Individual paid plan | Team plan (per user) | Notes |
|---|---|---|---|
| **HiHello** | $8/mo, or $6/mo yearly | $5/mo yearly, $6 monthly, minimum 5 seats; price drops at 26 and 51 users | Enterprise custom |
| **Blinq** | ~$6–10/mo (sources differ) | $4.99/card/mo yearly, $6.99 monthly, minimum 5 | Strong lead capture, Enterprise custom |
| **Popl** | ~$12/mo yearly, $15 monthly | Quote only | Strong event and lead tools, sells NFC products |
| **Linq** | Linq One $29/mo (needed for CRM) | Quote only | Card hardware from $15–35 |
| **Mobilo** | – | $36–60 per user per year | CRM sync is a paid add-on |
| **V1CE** | – | Flat plans (reported ~$197/mo unlimited) | Metal NFC cards |
| **Cardly.ae (UAE)** | AED 25/mo or AED 199/yr | – | Local competitor |
| **BITNOU ID (UAE)** | AED 19.99/mo or AED 179.99/yr | – | Local competitor, in-app purchases |

**Takeaways**
- International team pricing has settled at **$5–7 per user per month**, with a **5-seat minimum** and a custom Enterprise tier.
- In the UAE, individuals already pay **AED 180–200 a year**.
- What sells teams: **CRM sync, admin control, brand lock, analytics and lead capture at events**. Physical NFC cards are the hook and a separate revenue line.

---

## 3. What to add (ranked by revenue impact)

### Must have before charging
1. **Billing and plans**: Stripe on the website for everyone; Apple and Google in-app subscriptions for the individual plan; plan limits enforced on the server.
2. **Physical NFC cards** (PVC, wood, metal) ordered from the app, pre-written with the card link, printed from the company design that already exists. Partner with a UAE/Lebanon printer.
3. **HubSpot and Zoho CRM** sync, plus **Zapier/webhooks** for everything else.
4. **Custom domain for companies** (`cards.company.com`) and removal of MK Cards branding on paid plans.

### Strong differentiators (next 3 months)
5. **Event mode**: a scanning session per exhibition (GITEX, Gulfood, Arab Health, Cityscape) with tags, notes, team leaderboard and an event lead report. Sold as a per-event add-on.
6. **AI follow-up**: after a scan, draft the follow-up email or WhatsApp message in English or Arabic; enrich the lead with company and LinkedIn details.
7. **Directory sync**: automatically create and remove staff cards from Microsoft Entra ID and Google Workspace (SCIM), so HR never touches a spreadsheet.
8. **Central email signatures** pushed to Outlook and Gmail for the whole company.
9. **Home-screen and lock-screen widgets** with the QR code (iPhone and Android) and Apple Watch / Wear OS QR.

### Later
10. Deeper analytics (per-button clicks, countries, team rankings), team-wide lead dashboard.
11. French and other languages; more card templates.
12. Enterprise trust: data processing agreement, SOC 2 roadmap, data kept in the region on request.

---

## 4. Proposed plans

Prices are set just under the international leaders and in line with what UAE buyers already pay.
USD shown; AED and SAR rounded for the Gulf.

### Individuals

| | **Free** | **Pro** |
|---|---|---|
| Price | $0 | **$5.99/month** or **$47.99/year** (AED 22/mo, AED 179/yr; SAR 22/mo, SAR 179/yr) |
| Cards | 1 card | Up to 10 cards |
| Sharing | Link, QR, Save contact | + Apple/Google Wallet, NFC writing, tap to share |
| Branding | "Made with MK Cards" on the card | No MK branding, more designs, custom link name |
| AI card scanning | 10 scans/month | Unlimited (fair use) |
| Contacts | Up to 50, CSV export | Unlimited, CSV export |
| Passes | 2 passes | Unlimited passes |
| Analytics | Total views | Full analytics and activity CSV |
| Email signature and call background | – | Included |
| Trial | – | 14 days free |

Why this split: the free card must stay genuinely useful (it is what spreads the product), while the Wallet,
unlimited scanning and passes are the things people will pay for.

### Companies (minimum 5 users, billed per user)

| | **Team** | **Business** | **Enterprise** |
|---|---|---|---|
| Price per user | **$4.50/mo yearly** ($5.50 monthly) · AED 199/user/yr | **$7/mo yearly** ($8.50 monthly) · AED 309/user/yr | Custom (from 100 users) |
| Everything in Pro for every member | ✓ | ✓ | ✓ |
| Admin console, CSV import and export, deactivate cards | ✓ | ✓ | ✓ |
| One company card design, locked fields | ✓ | ✓ | ✓ |
| Printed card designer (SVG) | ✓ | ✓ | ✓ |
| Microsoft 365 / Google sign-in | ✓ | ✓ | ✓ |
| CRM sync (Salesforce, HubSpot, Zoho) | – | ✓ | ✓ |
| Custom domain, company lead dashboard, event mode | – | ✓ | ✓ |
| Directory sync (SCIM), invoicing, contract, onboarding call, SLA | – | – | ✓ |

**Discounts**: 15% from 26 users, 25% from 51 users (matching HiHello's steps); 30-day free trial for teams.

### Add-ons (one-off)
- **NFC cards**: PVC $19 (AED 69), wood $29 (AED 109), metal $49 (AED 179); company bulk prices from 10 cards. Cost is usually $2–12 each, so this is the highest-margin line.
- **Event pack**: $99 per exhibition for unlimited badge scans, event report and team leaderboard (free inside Business).

### How payment works with the stores
- **Company plans** are sold on the website with Stripe and invoices. Apple allows this for apps sold to organisations for their staff (App Store guideline 3.1.3(c)); Google Play allows the same. Staff simply sign in to the free apps.
- **Pro for individuals** must also be offered as an in-app subscription inside the iPhone and Android apps (Apple 3.1.3(b), Google Play billing). Join Apple's Small Business Program and Google's reduced rate, so the store fee is **15%**, not 30%. Pro can also be bought on the website.
- One account works everywhere: the server records the plan, whichever store or Stripe it came from.

### Illustrative revenue (not a forecast)
| Year 1 scenario | Users | Revenue |
|---|---|---|
| 3,000 free users, 4% upgrade to Pro (yearly) | 120 Pro | ~$5,760 |
| 25 companies × 15 users on Team | 375 seats | ~$20,250 |
| 5 companies × 40 users on Business | 200 seats | ~$16,800 |
| NFC cards (600 cards, ~$25 average, ~60% margin) | | ~$15,000 sales, ~$9,000 margin |
| **Total** | | **~$57,800 sales** |

Running costs at that size: Cloudflare Workers Paid ~$5–30/month, Apple developer $99/year, Google $25 once,
Stripe ~2.9% + 30¢ per payment, store fees 15% on in-app sales.

---

## 5. Marketing plan

### Positioning
> **"The bilingual digital business card for the Middle East: share in English and Arabic, save to any phone's
> wallet, and never lose a lead."**

Lead with what the US leaders do not offer: Arabic, both wallets, passes, printed and digital cards from one design,
local pricing in AED/SAR and local support.

### Target customers (in order)
1. **SME sales teams in the UAE, Saudi Arabia and Lebanon** (real estate, trading, logistics, automotive, hospitality): 5–50 users, buy on price and Arabic.
2. **Exhibitors at Gulf trade shows** (GITEX, Gulfood, Arab Health, Cityscape, Big 5): need fast lead capture.
3. **Individual professionals**: brokers, consultants, freelancers, recruiters (Pro).
4. **Universities and clubs**: passes and student/staff IDs (later, Enterprise).

### Channels
| Channel | What to do | Cost |
|---|---|---|
| **Product-led growth** | Every free card shows "Made with MK Cards, get yours free" to everyone who opens it; two-way exchange invites the visitor to make a card | Free |
| **App stores (ASO)** | English and Arabic listings, keywords "digital business card", "بطاقة أعمال رقمية", "NFC business card"; screenshots showing Arabic and Wallet; nominate the app for App Store featuring | Free |
| **SEO** | Landing pages in English and Arabic: "digital business card UAE", "NFC business card Dubai", comparison pages "MK Cards vs Blinq / HiHello / Popl", guides for real estate agents | Free, time |
| **LinkedIn** | Founder-led posts 3×/week (before/after paper vs digital, event tips), a company page, short demo videos; outreach to sales directors and HR managers | Free, or ~$300/mo ads |
| **Instagram / TikTok / Facebook** | Reels via MK Publish on the MK Apps accounts: 15-second demos (tap phones, Wallet, scanning a card in Arabic), creators in real estate and business niches | ~$200–500/mo boosts |
| **Google Ads** | High-intent searches only ("digital business card UAE", "NFC card Dubai"), sending to a trial page | ~$300–600/mo |
| **Events** | Free event mode for exhibitors in exchange for a testimonial; a small stand or walking demos at GITEX and Gulfood | Varies |
| **Partners** | Print shops, corporate gifting companies, co-working spaces (Dubai, Riyadh, Beirut) and business setup firms resell NFC cards and Team plans for 20% commission | Commission only |
| **Referral** | Give one month of Pro to both people when a friend upgrades | Margin only |

### 90-day launch plan
| Weeks | Product | Marketing |
|---|---|---|
| 1–3 | Stripe, in-app subscriptions, plan limits, custom domain, Workers Paid; Play production approval | Buy the domain, set up the LinkedIn page, write the Arabic and English store listings, build a waitlist page |
| 4–6 | NFC card ordering with a printer partner; HubSpot + Zoho sync | Soft launch to testers and their companies at a "founding customer" price (30% off for life, first 50 companies); collect 5 testimonials |
| 7–9 | Event mode; AI follow-up messages | Public launch: Product Hunt, LinkedIn launch post, PR in Gulf startup media (Wamda, MAGNiTT news, Gulf News tech); start Google Ads and Reels |
| 10–13 | Directory sync (Microsoft/Google); widgets | First trade show campaign; partner programme with 3 print shops; comparison pages live; review results and adjust prices |

### What to measure
- **Activation**: % of new users who share their card within 24 hours (target 50%+).
- **Free → Pro conversion**: 2–5% within 60 days.
- **Team trial → paid**: 20–30%.
- **Viral loop**: new sign-ups coming from "Made with MK Cards" (target 30%+ of sign-ups).
- **Churn**: under 3% a month for teams.
- **Cost per paying customer** by channel, reviewed monthly.

---

## 6. Decisions needed from Mohamad
1. Approve the plan names and prices (or adjust).
2. Choose the main currency for the website (USD, or AED with USD switch).
3. Open a Stripe account (business details and bank account are needed), and agree to Apple's and Google's paid-app agreements in App Store Connect and Play Console.
4. Choose a printer partner for NFC cards.
5. Choose and buy the domain.

## Sources
- HiHello pricing: https://www.hihello.com/pricing
- Blinq pricing: https://blinq.me/pricing · https://blinq.me/business
- Popl pricing: https://www.popl.co/pricing · https://blinq.me/blog/comparing-costs-of-digital-business-card-platforms
- Mobilo vs Linq: https://mobilocard.com/linq-vs-mobilo · Linq on G2: https://g2.com/products/linq-digital-business-card-platform/pricing
- V1CE: https://v1ce.co/blog/linq-alternatives
- Cardly.ae: https://slashdot.org/software/p/Cardly.ae/ · BITNOU ID: https://apps.apple.com/ae/app/bitnou-id/id1671609886
- Market size: https://www.mordorintelligence.com/industry-reports/digital-business-card-market · https://www.researchnester.com/reports/digital-business-card-market/6782
