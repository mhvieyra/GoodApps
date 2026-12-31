---
name: store-presence
description: 'Load before you design an app''s store page: icon, name and subtitle, screenshots, preview video, description, ratings and localization, as a conversion and expectation-setting design. Use for "design the screenshots", "write the store listing", "the icon doesn''t stand out", "people install and leave immediately" or "what should the first two screenshots say". Words: ux-writing-app. Persuasion and ethics: influence-psychology. The first session the page promises: aha-moment.'
---

# Store Presence

The store page is the first screen of the app. It decides who installs, and it **sets the expectation the first session has to meet**: a page that promises something the app doesn't deliver in the first minutes buys installs and loses week one. This skill designs the page as part of the same retention design.

## Initial Response

If the user runs this skill on its own, with no request attached, reply only with:

> I'm ready to design your store page: icon, name, screenshots, description and the promise they make. Tell me what the app does, who it's for and what happens in the first session.

Otherwise, start on the request.

## Operating Posture

Honest and specific. Show real screens, a real benefit and a real person's problem. A page that is clear about who the app is for and who it isn't gets fewer, better installs.

## Hard Rules

1. **Promise only what the first session delivers.** Write the page after the aha moment is designed (see `aha-moment`), and check every claim against it.
2. **Show the real product.** Screenshots show real screens, not mockups of features that don't exist.
3. **The first two screenshots carry the page.** Many people never scroll past them.
4. **One idea per screenshot,** written as a benefit.
5. **No fake ratings, awards or counts.** No misleading comparisons. Store policies restrict misleading assets; read the current guidelines of each store before publishing.
6. **Localise,** don't just translate (see `ux-writing-app`).
7. **Test and learn:** the stores offer ways to test listing variants. Check the current options in each store's console.

## What a visitor sees, in order

1. **Icon, name and subtitle or short description,** and the rating.
2. **The first screenshots (and the preview video, if any).**
3. **The first lines of the description.**
4. **Reviews and details** for the ones who keep reading.

Design for the first three: they're the decision.

## Icon

- **One simple shape and one idea,** readable at small sizes and on both light and dark backgrounds.
- **Distinct from neighbours:** look at the competing icons in your category side by side and avoid the dominant look.
- **No text** (or a single letter at most), no fine detail, no photos.
- **Follow each platform's icon system** (a layered adaptive icon and a themed monochrome version on Android; the platform's icon formats on iOS). See `android-material-design` and `ios-hig-design`.
- **Match the app's visual identity** so the install feels continuous.
- Test it on a real home screen, at several sizes, on both light and dark wallpapers.

## Name and subtitle

- The **name** is the brand and is easy to say, spell and remember.
- The **subtitle or short description** says what the app does for whom in plain words, with the words people search for when it's natural. Don't stuff keywords: it hurts trust and often breaks the rules.
- Check the character limits and how it truncates in each store.

## Screenshots

Treat them as a short story, in order:

| # | Purpose | Example (a trip planner) |
| --- | --- | --- |
| 1 | **The promise:** the main benefit, with the best screen | «Todo tu viaje en un solo lugar» with the day-by-day plan |
| 2 | **The aha moment:** the thing that makes it click | «Armá tu itinerario en un minuto» with the quick add screen |
| 3 | **A second benefit** | «Funciona sin conexión» |
| 4 | **Proof or personality:** trust, a result, or social proof that is true | A review or a number that is real |
| 5+ | **Depth for the interested:** more features, in order of importance | |

Design rules:
- **Benefit headline** of a few words, large enough to read on a small thumbnail.
- **Real UI,** cropped or framed to focus on the point, with the same visual identity as the app.
- **Consistent system** across the set (colour, type, framing) so they read as one story.
- **Readable at thumbnail size,** in each target language, with room for text expansion.
- Check platform requirements for sizes and counts in each console before producing them.

## Preview video

Optional. If you make one: the first three seconds show the core value, not a logo; no voice-over needed; real screen recording; captions. Skip it if you can't make it good.

## Description

- **First lines:** the promise, who it's for, the main benefit. These are what shows without expanding.
- **Then:** short scannable points, real features, how it works, any subscription terms stated plainly.
- **Honest on limits:** what it doesn't do, what's free and what's paid.
- **Support and privacy information** are easy to find.
- Write with `ux-writing-app`.

## Ratings and reviews

- Ratings and reviews are the strongest social proof (`influence-psychology`).
- **Ask at a success moment,** after a person got value, using the platform's own review prompt, never right after an error and not too often. The platforms limit how often it can appear.
- **Reply to reviews** (especially critical ones) with a real, short, helpful answer. Prospective users read them.
- **Don't buy or incentivise reviews:** it breaks the rules and the trust.

## Localization

Localise screenshots, name, subtitle and description in the languages of your target countries, with real people's judgement on tone (see `ux-writing-app`). Start with the markets where your first users are.

## Align the page with the first session

Before publishing, read the page as a stranger and walk through the first session:

| The page says | The first session must show |
| --- | --- |
| "Plan your trip in a minute" | A first draft plan in about a minute |
| "Works offline" | A visible, working offline state |
| "Free" | No surprise wall in the first minutes |
| A screenshot of feature X | Feature X reachable in the first session |

Any row that doesn't match is a churn leak. Fix the page or the app.

## Measuring

- **Page views to install** (the store consoles report conversion), by source and country.
- **Install to activation** and **install to week-one retention** by the page or variant they came from. A page that converts but whose installs churn is promising the wrong thing.
- **Ratings by version** and review themes.

## Output

```md
## Store presence: <app>
Who it's for / the promise: <…>
Icon: <concept, why it stands out here>
Name and subtitle: <text>
Screenshots: <1 to N: headline, screen, purpose>
Preview video: <yes/no, outline>
Description: <first lines, structure>
Ratings plan: <where and when we ask>
Localization: <languages, who reviews>
Alignment with first session: <table checked>
What we'll test first: <…>
```

## Common mistakes

| Mistake | Fix |
| --- | --- |
| Screenshots of features that don't exist or aren't in the first session | Show the real product |
| A cluttered icon with text | One shape, one idea |
| Feature lists as headlines | Benefits, a few words |
| Keyword stuffing | A plain, clear subtitle |
| Asking for a rating after an error | Ask after success |
| A page that promises more than the first session delivers | Align them |
| Untranslated store assets for a localised app | Localise the assets |
