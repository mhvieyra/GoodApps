# Making an app shareable: share sheets, deep links, referrals and store pages

The skill's STEPPS framework (social currency, triggers, emotion, public, practical value, stories) applies to apps. On a phone, *how* people share and *where* the shared thing lands is shaped by the platform. Read [../../../MOBILE.md](../../../MOBILE.md).

## The mechanics

- **Use the system share sheet** (Android `Intent.ACTION_SEND` / Compose share helpers; iOS `ShareLink`/`UIActivityViewController`; Expo `Share` or `expo-sharing`). It reaches every app the user has, with nothing to maintain.
- **Share an artifact, not a link to nothing.** The strongest shareable moments produce a thing worth showing: a trip map, a summary card, a finished plan, a result. Render it as an image or a rich link preview designed for the places it will land (chats, social feeds, stories), with the app's name or mark discreetly on it. This is "public visibility" made concrete.
- **Rich link previews:** links need Open Graph metadata (or the platform equivalent) so a shared link shows a title and image in chats.
- **Deep links that actually land.** Universal Links (iOS) and App Links (Android) open the app directly to the shared content when it's installed. If it isn't installed, the same URL opens a web page that explains and sends the person to the store. **Deferred deep links** carry the context through install so the new user lands on the shared content on first open, not on a generic welcome screen. Test the three cases: installed, not installed, installed but logged out.
- **Referral and invite flows:** reward in value the invited person feels too ("you both get…"), keep the attribution simple, and use the platform's install referrer (Play Install Referrer) or a link service. Don't hide a required contacts permission behind an invite button; offer sharing a link first.
- **Don't gate sharing behind account creation.** Let someone share first; ask for an account when it adds value.

## The store page is part of the word of mouth

- A shared link to the store should show what the app does in the first two screenshots. Localised listings matter for word of mouth in other languages.
- **Ratings and reviews** are social proof; ask at a success moment, use the platform's review prompt (`ReviewManager` / `SKStoreReviewController` or `requestReview`), and never prompt after an error or too often (the platforms also limit it).

## Triggers on a phone

Triggers are cues in the user's environment. On mobile they include: the **time and place** where the app is useful (a trip, a commute, a morning routine), a **widget** on the home screen, a **notification** the user opted into, and **other apps** (a share target, a keyboard, a Shortcut). Pick the trigger that's already part of the user's day, and put the app where that moment happens.

## Measure it

K-factor and viral cycle time (see `lean-analytics`) per channel; share rate per share-eligible moment; link-open-to-install and install-to-first-value for shared links; and which shared artifacts convert. If sharing is high but the shared-to install rate is near zero, the artifact or the landing path is the problem, not the volume.

## Common mobile mistakes

| Mistake | Fix |
| --- | --- |
| Share button that sends a bare link | Share a designed artifact with a rich preview |
| Link opens the generic store page, not the content | Universal/App Links and deferred deep links |
| Invite requires contacts access | Offer link sharing first |
| Review prompt after a bug | Ask after a success moment, once in a while |
| Sharing requires an account | Share first, sign up later |
| The shared artifact has no sign of the app | Subtle mark and a path to install |
