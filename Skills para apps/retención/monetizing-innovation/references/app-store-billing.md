# Monetizing a mobile app: stores, billing and subscriptions

The skill's frameworks (willingness to pay, value metrics, packaging, pricing models, the four failures) apply to apps. What changes is the **channel**: in a native app most digital goods and subscriptions are sold through the platform's billing, with its own rules, fees and review process. Read [../../../MOBILE.md](../../../MOBILE.md). Rules, fees and regional exceptions change often; **verify them against the current App Store and Google Play policies before you commit to a model.**

## What the store decides for you

- **Digital goods and subscriptions inside the app generally have to use the platform's billing**: StoreKit / App Store In-App Purchase on iOS, Google Play Billing on Android. There are regional and category exceptions, and the rules for linking to external payment have been changing; check the current policy for each market you sell in.
- **The store takes a commission** on those sales, with reduced rates for small developers and for subscriptions after the first year in some programmes. Model your margin after the fee, and re-check the schedule.
- **Review:** the app, its paywall copy, trial and renewal terms, and its privacy declarations are reviewed. A paywall that hides the price or the cancellation path gets rejected.
- **Pricing is per country** from price tiers or equivalents; the store converts and applies taxes in many regions. Price for purchasing power, not by converting a dollar price.

## Models that fit apps

| Model | Fits | Notes |
| --- | --- | --- |
| **Paid upfront** | Utilities with a clear one-time value | Highest friction on discovery; no trial; simple |
| **Free + one-time unlock (non-consumable)** | Personal tools, local-first apps with no running server cost | Matches a no-backend app; no recurring revenue |
| **Subscription** | Ongoing value or ongoing cost to you (sync, content, AI, servers) | Needs continuing value; churn management matters |
| **Freemium** | Apps with a core free loop and a clear upgrade moment | Define the free/paid line using the value metric (see `packaging-tiers.md`) |
| **Consumables / credits** | Usage-based value (AI generations, exports) | Be clear about what a credit buys |
| **Ads** | High-volume, low-intent use | Hurts experience and retention; weigh it against the app's identity |

For a local-first app with no server cost, **a subscription needs a reason**: if nothing recurs for the user or for you, a one-time unlock or a "pay what you want" tip is more honest and often converts better. Align the model with the app's promise.

## Subscription mechanics to design on purpose

- **Free trial or introductory offer:** decide length from the time-to-value (see `improve-retention`). A trial longer than the time to value just delays the decision; one shorter than it kills conversion.
- **Paywall placement:** after the user sees value (the onboarding questionnaire and demo in `onboarding`), not before. Show price, trial length, billing period and how to cancel plainly.
- **Plan structure:** two or three options; an annual plan with a visible monthly equivalent; one marked as the recommended one. Test, don't guess (see `wtp-conversations.md`).
- **Restore purchases** must work and be visible (required on iOS). Entitlements follow the account, not the device.
- **Grace periods and billing retry:** handle the states between active and expired (grace, on hold, paused on Android, billing retry on iOS) without locking users out at the first failed payment.
- **Win-back and cancellation:** an honest cancel flow, a pause or downgrade option, and an offer for people who leave. No dark patterns (see `ux-heuristics` → `dark-patterns.md`, and `influence-psychology` ethics).
- **Family sharing, multiple devices, platform switching:** a user who moves from iPhone to Android needs a plan, or an account.

## Implementation notes

- Use the platform libraries (StoreKit 2; Play Billing Library) or a wrapper such as RevenueCat if you want entitlements, receipt validation, analytics and cross-platform support handled for you. A wrapper adds a vendor and a fee; decide knowingly (lock-in: `pragmatic-programmer`).
- **Verify purchases server-side** whenever the entitlement protects something valuable. For a purely local app, local verification of the store's signed transactions is the minimum.
- Test with sandbox accounts (App Store sandbox / TestFlight; Play license testers and test tracks). Test: purchase, restore, renewal, cancellation, refund, expired and offline.
- Keep prices, product ids and offers in remote or store-configured data so you can change them without a release.
- Report revenue net of fees and refunds, and track the metrics in `lean-analytics`: trial start rate, trial-to-paid, revenue per install, retention by cohort, churn, refund rate.

## Store listing as part of the offer

The listing is the top of your funnel: name, subtitle, screenshots that show the value in the first two frames, the price and trial stated honestly, and ratings. Ask for ratings after a success moment, never after an error. Localise the listing in the languages of your target countries; see `influence-psychology` for persuasion that stays honest.

## Common mobile pricing mistakes

| Mistake | Fix |
| --- | --- |
| A subscription for an app with no recurring value | One-time unlock or tips |
| Paywall before any value | Show value first |
| Hiding price, trial or cancellation | State them; stores require it |
| One global price | Per-country pricing |
| No restore purchases | Add it |
| Locking users out at the first failed payment | Grace and retry states |
| Ignoring store fees in unit economics | Model margin net of fees |
