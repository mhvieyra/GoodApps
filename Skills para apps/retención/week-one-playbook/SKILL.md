---
name: week-one-playbook
description: 'Load before you plan what happens in an app''s first seven days: what brings a person back on day 1, 2, 3 and 7, what they get each time, what you ask of them, and what you measure. Use for "what should the first week feel like", "why do people open it once and never again", "plan notifications and rewards for the first days" or "design a week-one retention plan". Principles behind it: hooked-ux and improve-retention. The first session itself: aha-moment and onboarding. People who lapse: reengagement.'
---

# Week One Playbook

`hooked-ux` and `improve-retention` give the principles. This skill turns them into a **calendar**: for each of the first seven days, why the person comes back, what they find when they do, and what the design asks of them. It is design, not engineering: it says what the person experiences and when, not how the app is built.

## Initial Response

If the user runs this skill on its own, with no request attached, reply only with:

> I'm ready to plan the first seven days of your app. Tell me what the app does, how often people would naturally use it, and what they do in the first session, and I'll build the day-by-day plan.

Otherwise, start on the request.

## Operating Posture

Think like a host, not a marketer. Each day answers one question: **"why would this person want to come back today?"** If you can't answer honestly, say so and design a reason, or accept that day as a risk.

## Hard Rules

1. **Start from natural frequency.** If the job happens weekly, don't plan seven daily returns. Plan the return that matches the real rhythm, and make the days between cost nothing (no guilt, no empty promises).
2. **Each return has a reason, a reward and a small investment.** Reason: what pulled them. Reward: what they got that they wanted. Investment: a small thing they leave behind that makes the next visit better (see `hooked-ux`).
3. **The day-1 return is the biggest drop.** Design it first, and most carefully.
4. **Ask less on early days.** Permissions, profile details and payment are asked at the moment they pay off, not on a schedule.
5. **Rewards are earned and relevant,** not arbitrary confetti.
6. **Every external trigger is optional and honest.** Notifications the person asked for, in words that carry value (see `hooked-ux` → `references/mobile-notifications.md`).
7. **Measure by day.** Plan the events you need to see a day-by-day curve (see Measurement).

## The Frame

For each day fill the same row:

| Day | The person's state | Return reason (internal or external) | What they find | What the app asks | What they leave behind | Risk |
| --- | --- | --- | --- | --- | --- | --- |
| 0 | First session, motivated, impatient | They came on their own | The aha moment as fast as possible | The minimum to deliver value | Their first data or choice | Friction before value |
| 1 | The glow has faded; life got in the way | A reminder they chose, or an event that matters | Evidence their effort counted: progress, a result, something waiting | One small action | A second data point or a plan | Nothing waiting; a generic ping |
| 2 to 3 | Deciding whether this is for them | The loop's trigger, now tied to a real moment of their day | A reward that depends on their input | A small deepening (a preference, a goal) | Accumulated history | Boredom; the app feels the same as day 0 |
| 4 to 6 | Habit or drop | Internal trigger forming, or a clear reason to return on schedule | A noticeable change: something got better because they used it | A small commitment (set a recurring time, invite someone, save a favourite) | A routine anchor | Plateau; the novelty is gone |
| 7 | The review moment | A summary of the week, a milestone | Their week reflected back, a next step | Whether to continue, share, or upgrade | A declared intention for week 2 | Nothing to look back on |

Adjust the rows to the app's natural frequency.

## Designing each day

**Day 0 (first session).** Covered by `aha-moment` and `onboarding`. The goal is not "finish onboarding"; it is "feel the value and leave something behind". Before the person leaves, plant the next return: a chosen reminder time, a pending item, a thing to look at tomorrow.

**Day 1.** The most fragile return. Options, in order of preference:
1. **A reason the person set themselves** (a reminder they chose, a plan for tomorrow).
2. **Something that really happened** (a result is ready, a friend responded, a price changed, a trip is a day closer).
3. **A reflection of their own effort** ("You logged 3 meals; tomorrow's goal is…").
Generic nudges ("We miss you!") are the last resort and the weakest.

**Days 2 and 3.** Introduce the second layer of value: the first thing that is not obvious from day 0. Show progress that is **honest** (real data, not a fake bar). Ask for one more bit of personalisation, because the person now has a reason to give it. This is also where the notification permission pays off, if it wasn't asked earlier (see `hooked-ux` → `references/mobile-notifications.md`).

**Days 4 to 6.** The habit or the drop. Anchor the app to something in the person's day (a time, a place, another activity: see "triggers" in `hooked-ux`). Add a **variable** element that stays honest: new content, a different insight, a surprise that is useful. Avoid inventing streak pressure before there is value to protect.

**Day 7.** A **review**: show the week back to the person (what they did, what changed), name one next step, and set the intention for week 2. This is also the best moment for an honest ask: rate, share, upgrade. Asking before the person has felt a week of value costs more than it earns.

## Rhythm and natural frequency

| Natural frequency | Week-one shape |
| --- | --- |
| Several times a day | Anchor to moments of the day; short sessions; reminders tied to moments |
| Daily | The classic seven-day plan above |
| A few times a week | Plan 2 to 3 returns and make the days between silent but useful (a widget or a calm summary) |
| Weekly | One return plus a day-3 touch; the week-end review is the main moment |
| Occasional (a trip, a purchase, a project) | Week one is about **setup, anticipation and one clear next step**; return reasons come from the real event, and retention is measured over the event's life, not a daily curve |

If the job's real rhythm is occasional, a high day-7 classic retention is the wrong target. Say so in the brief and choose a better metric (see `design-for-retention` Phase 1).

## Triggers: schedule and wording

- **Ask the person** what time or what reminder they want; don't guess.
- **Cap and coalesce:** at most the number of notifications the rhythm justifies; never several in a row; stop when they've already come back that day.
- **Copy carries value:** "Tomorrow's walk: 14 km to the next stop" beats "Open the app". See `ux-writing-app`.
- **Off ramps:** one tap to change frequency or stop. A person who can leave gracefully stays longer.
- **Stagger by cohort and time zone,** and respect quiet hours.

## Measurement for design

Plan these as design decisions, so the numbers answer design questions (the builder decides how to capture them):

- **Activation:** the event that means "reached the aha moment" and the time to reach it.
- **Return events by day,** counted only for meaningful actions.
- **The week-one curve** per cohort; look at its **shape**: does it flatten (a retained core) or keep falling (no habit forming)?
- **Segments:** by acquisition source, platform, archetype of user and whether they reached activation.
- **Notification funnel:** opted in, delivered, opened, acted on, opted out.
- **Qualitative:** a short in-app question to people who return and to people who don't (see `continuous-discovery`).

Read the curve with `lean-analytics`; diagnose drops with `improve-retention`.

## Output

```md
## Week one plan: <app>
Natural frequency: <…>
Retention definition: <…>

| Day | Return reason | What they find | The ask | What they leave behind | Risk |
|---|---|---|---|---|---|

Notification plan: <opt-in moment, schedule, copy principle, off ramps>
Day-7 review: <what it shows, the next step>
Measurement: <events, cohorts, curve questions>
First test: <the smallest change that tests the biggest assumption>
```

## Common mistakes

| Mistake | Fix |
| --- | --- |
| The same notification every day | A reason that changes with the person's progress |
| Asking for everything on day 0 | Ask when it pays off |
| Streak pressure before there is value | Earn the value first, then protect it |
| Planning daily returns for an occasional job | Match the rhythm |
| A fake progress bar | Show real progress or none |
| No day-7 review | Reflect the week back and set week 2 |
| Treating "opened the app" as a return | Count meaningful actions |
