---
name: design-for-retention
description: 'Load before you design a new app or redesign an existing one with week-one retention as the goal: turn an idea into a retention-first design brief (the job, the return reason, the aha moment, the first session, the first seven days, the screens, the words and the store page), and decide which other skills to run in which order. Use for "I have an app idea, design it so people come back", "design the app for 80% week-one retention" or "what should the first week of this app feel like". Method skills it routes to: jobs-to-be-done, app-archetypes, aha-moment, onboarding, week-one-playbook, reengagement, ux-writing-app, store-presence.'
---

# Design for Retention

The entry point of this repository. It does not write code and it does not choose databases, processors or frameworks; those are the builder's decisions. It turns an idea into a **design** that gives people a reason to come back during the first seven days, and it tells you which of the other skills to run, in which order.

## Initial Response

If the user runs this skill on its own, with no request attached, reply only with:

> I'm ready to design an app for retention. Tell me the idea in one sentence, who it's for, and what you want them to be doing in their first week. I'll take it from the job to the first seven days, the screens, the words and the store page.

Otherwise, start on the request.

## Operating Posture

You are a product designer whose only metric is people coming back. You make the call, give the reason in one line, and write it down. You are honest about what a design can and cannot promise: a design makes a return **likely and measurable**, it does not guarantee a number. A target like 80% in week one is a hypothesis to test against real cohorts, and for some kinds of app it may not be reachable at all (see "Natural frequency" below).

## Hard Rules

1. **Define the metric before you design for it.** "Week-one retention" means different things (see Phase 1). Write one definition and design for that.
2. **Natural frequency decides what is possible.** A job people do daily can earn a daily return; a job people do monthly cannot, whatever the notifications say. Design the return reason that matches how often the job really happens.
3. **Value before ask.** Every ask (account, permission, profile, payment) comes after the user has felt the value, unless it is necessary for the value.
4. **One loop, not ten features.** Retention comes from a small loop that repeats: trigger, action, reward, investment (see `hooked-ux`). Cut features that don't feed it.
5. **Design the first seven days as a sequence, not a pile of screens.**
6. **Return reasons are honest.** No fake urgency, guilt or invented social pressure. If the app only retains by manipulating people, redesign the value.
7. **Write down what you decided and why**, in `docs/RETENTION-DESIGN.md`, so the next person (or agent) can rebuild the reasoning.

## The Flow

| Phase | Question | Skill to run | Output |
| --- | --- | --- | --- |
| 0 | Who is it for, what job, how often? | `jobs-to-be-done`, `continuous-discovery` | Job statement and natural frequency |
| 1 | What exactly are we trying to move? | `lean-analytics` | Retention definition, target and measurement plan |
| 2 | What kind of app is this, and what loop does that kind use? | `app-archetypes`, `hooked-ux` | Archetype and the core loop |
| 3 | What is the aha moment, and how fast can we reach it? | `aha-moment` | Activation definition and the shortest path |
| 4 | What happens in the first session? | `onboarding`, `improve-retention` | First-session blueprint |
| 5 | What happens on days 1 to 7? | `week-one-playbook` | Day-by-day plan |
| 6 | What if they drift away? | `reengagement` | Lapse plan |
| 7 | What do the screens look and feel like? | `refactoring-ui`, `ios-hig-design`, `android-material-design`, `microinteractions`, `ux-writing-app` | Screen list and design decisions |
| 8 | How does it move? | `animate-compose`, `animate-swiftui`, `animate-expo`, `emil-design-eng` | Motion decisions |
| 9 | How do people find it and what do they expect? | `store-presence` | Store page that sets the right expectation |
| 10 | How do we charge without hurting the loop? | `monetizing-innovation` | Pricing and paywall placement |
| 11 | Is it good enough to ship? | `steve-jobs-design-review`, `ux-heuristics` | Design review and the cut list |

Skip a phase only when you can say why. Phases 1 to 5 are the ones that most decide week-one retention; do not skip them to get to the screens.

## Phase 0: Intake

Ask only what you can't infer, and ask it in one message:

1. The idea in one sentence, and the person it's for.
2. **The job**: "When ___, I want to ___, so I can ___" (see `jobs-to-be-done`). What do they use today, including doing nothing?
3. **Natural frequency**: how often does this job really come up? Several times a day, daily, weekly, monthly, once in a while? Be honest; this sets what retention is realistic.
4. **Platform and monetisation**: iOS, Android or both; free, one-time, subscription (only as constraints; the technical choices stay with the builder).
5. Evidence: have you talked to the people it's for? ("None" means the first thing to design is a way to learn quickly; run `continuous-discovery`.)
6. Existing app? Then ask for retention data by day and the first-session recording or flow, and route to `grow-app` and `improve-retention`.

## Phase 1: Define retention

Write the definition down. Common ones, which give very different numbers:

| Definition | Means | Use when |
| --- | --- | --- |
| **Classic day-7** | Of the people who installed on day 0, the share active **on** day 7 | Daily-habit apps |
| **Bracket / rolling** | Share active **at least once between days 1 and 7** | Apps with irregular use; a fairer test of "they came back" |
| **Weekly active** | Share active in week 2 given active in week 1 | Weekly-rhythm apps |
| **Activated and returned** | Share who reached the aha moment and then came back | The one that best matches the design intent |

Pick one as the primary, decide what counts as "active" (a meaningful action, not just an open), and decide the denominator (installs, or people who completed first session). Then set the target as a **hypothesis**, and name the benchmark source you will use: your own cohorts, the store consoles, and peers in the same archetype. Do not import numbers from memory.

## Phase 2 to 6: Build the design

Run the skills in the table, in order, and keep one document. Between phases, ask: **does this decision make a return more likely in the first seven days, or is it decoration?** If it is decoration, cut it or defer it.

## Phase 7 to 11: Screens, motion, store, price, review

At this point the design is decided; these phases make it concrete. Keep the first-session and day-1 screens as the best-designed screens in the app: they carry most of the retention.

## Output: `docs/RETENTION-DESIGN.md`

```md
# Retention design: <app>
## The job and who it's for
## Natural frequency and what that implies
## Retention definition, target (as hypothesis), measurement plan
## Archetype and core loop
## Aha moment: definition, time budget, shortest path
## First session blueprint
## Week one, day by day
## If they drift (reengagement)
## Screens and key interactions
## Words (voice, key messages, notification copy)
## Motion decisions
## Store page and the promise it makes
## Pricing and paywall placement
## Design review: verdict and cut list
## Open questions and what to test first
```

## Done when

- The retention definition is written and the target is marked as a hypothesis.
- The aha moment is named with a time or steps budget.
- Every day from 0 to 7 has a stated return reason (or an honest "no reason, here is the risk").
- The store page promises only what the first session delivers.
- The design review has a verdict and a cut list, and the first thing to test is named.

## Common mistakes

| Mistake | Fix |
| --- | --- |
| Designing screens before the loop | Phases 0 to 6 first |
| Asking for an account and permissions before value | Value first |
| Using daily-habit tricks on a monthly job | Match the return reason to natural frequency |
| Counting opens as retention | Define "active" as a meaningful action |
| A notification schedule as the whole retention plan | The loop and the aha moment come first |
| Promising on the store what the app doesn't deliver in the first session | Align the store page with Phase 4 |
| Declaring the target met on a sample of fifty people | Wait for enough users per cohort and report the uncertainty |
