---
name: reengagement
description: 'Load before you plan what to do for people who stopped coming back to an app: how to notice a lapse, why people lapse, what to say and when, how to make the return feel welcome, and where to stop. Use for "users drop off after day 2", "win back lapsed users", "design the return experience", "reminders that don''t annoy" or "streaks and what happens when they break". Week-one plan: week-one-playbook. Habit loops and ethics: hooked-ux.'
---

# Reengagement

Some people will drift away. The question is whether the app made it easy and kind to return, or made it feel like a failure. This skill designs the **lapse plan**: what the app does when someone hasn't come back, what the return looks like, and where the app stops asking.

## Initial Response

If the user runs this skill on its own, with no request attached, reply only with:

> I'm ready to design what happens when people stop coming back. Tell me what the app does, how often people should use it, and when they usually drop off.

Otherwise, start on the request.

## Operating Posture

Assume a lapse has a reason, and that the person is not a target. Fix the reason where you can; respect it where you can't. Every message must help the person or stay silent.

## Hard Rules

1. **Diagnose before you message.** A lapse caused by "the app wasn't useful" isn't fixed by a notification.
2. **Relative to natural frequency.** A lapse is "missed the rhythm", not "didn't open for 24 hours". For a weekly job, three days of silence is normal.
3. **A returning person is welcomed, not scolded.** The return experience is the most important part of the plan.
4. **Never guilt, shame, fake urgency or fake scarcity.** See `hooked-ux` → `ethical-boundaries.md`.
5. **Respect opt-outs instantly and completely.** If they turned notifications off, the channel is closed, and you don't try to sneak around it.
6. **Cap frequency and stop.** A lapse plan has an end; after it, the app is quiet.
7. **Measure harm as well as lift:** opt-outs, uninstalls and complaints, not only reopens.

## Why people lapse

| Reason | Sign | What helps |
| --- | --- | --- |
| **Forgot** | Planned to come back, didn't | A reminder they chose, tied to their moment |
| **Never got value** | Never reached the aha moment | Fix the first session (`aha-moment`), not messages |
| **Friction** | Hit a wall (login, slow task, confusing step) | Fix the wall; maybe a "pick up where you left off" |
| **Life got in the way** | Stopped for a trip, illness, a busy week | An easy, guilt-free return; keep progress safe |
| **Job done** | The need ended | A graceful goodbye; let them leave and return when the need returns |
| **Better alternative** | Moved to something else | Learn why (`jobs-to-be-done`); don't chase |
| **Annoyed** | Too many messages | Fewer, better messages |

Use interviews and data to find the split for your app (`continuous-discovery`, `improve-retention`).

## Lapse stages

Define stages relative to the app's rhythm. For a daily app, for example:

| Stage | Meaning | Response |
| --- | --- | --- |
| **Missed once** | Skipped one expected visit | Usually nothing, or the reminder they set |
| **Slipping** | Two or three expected visits missed | A message with real value (something changed, something is waiting) |
| **Lapsed** | A week or more | One or two considered messages, then a quiet period |
| **Dormant** | Weeks or months | Occasional, relevant news only if they opted in; otherwise silence |

For an occasional-use app (a trip, a project), stages follow the real event: lapse before the event means "not planned yet", and after the event means "job done".

## What to say

- **Something real changed:** a result is ready, a friend responded, a price moved, the event is close.
- **Something of theirs is waiting:** an unfinished item, a draft, a plan with a missing piece.
- **A small, easy next step:** "Add one place to your trip. It takes a minute."
- **A reflection of past effort,** without guilt: "Last week you logged 5 days. Here's your summary."
- **A useful change in the app,** only if it matters to them.

Avoid: "We miss you", guilt ("your streak will die"), invented deadlines, sheer volume.

Write each message with `ux-writing-app`.

## Channels

| Channel | Good for | Watch out |
| --- | --- | --- |
| Push (opted in) | Time-sensitive and personal | Opt-out is the cost of a bad message |
| In-app (on return) | The welcome back and what's changed | Don't block the first action |
| Email | Summaries and longer value | Needs consent; frequency |
| Widget or ongoing surface | A calm presence | Must be useful without interaction |
| Home-screen badge | A real, resolvable count | Never a fake number |

## The return experience

The moment of return is the design. Make it:

1. **Quick:** the person lands in the last meaningful place or on the most relevant thing.
2. **Warm and short:** one friendly line, no scolding. «Qué bueno verte de nuevo. Seguimos donde lo dejaste.»
3. **Preserved:** their data and progress are intact. If a streak broke, **offer repair** (a freeze or a grace period that exists by design) and let them start again without shame.
4. **Useful immediately:** show what changed or what's next, then get out of the way.
5. **Not a reset:** don't send them back through onboarding.
6. **A small win:** a first action that is quick and rewarding, to rebuild momentum.

## Streaks and goals

- A streak is a promise the app makes to protect something the person wants. It must reflect **real, valuable effort**.
- Add **forgiveness**: a rest day, a grace period, a freeze, or a weekly goal instead of a daily one. Rigid streaks turn one missed day into quitting.
- A break shouldn't erase everything: keep a "best" and the total.
- Offer the person control: the ability to pause, change the goal, or turn streaks off.

## Win-back offers

Use sparingly and honestly: a fresh start, a new feature that fits what they were doing, an extended trial for people who never saw the value. Don't discount to people who weren't going to leave; don't invent a "limited" offer (see `monetizing-innovation`).

## When to stop

After the plan, stop. Give people an easy way to leave: a clear way to set frequency, pause, or turn it all off. People who can leave gracefully are the ones who come back.

## Measurement

- **Reactivation rate** by stage and message.
- **Quality of the return:** did they act, and did they stay (a week later)?
- **Harm:** opt-out rate, uninstall rate, complaints, negative reviews after sends.
- **Compare against a holdout group** that received nothing, so you know the messages helped.
- **By segment:** the reason for lapse matters more than the day count.

## Output

```md
## Lapse plan: <app>
Natural rhythm: <…>
Lapse reasons (evidence): <…>
Stages and thresholds: <…>
Messages by stage: <reason, channel, text principle, cap>
The return experience: <what the person sees, in order>
Streaks and forgiveness: <rules>
When we stop: <…>
Measurement and holdout: <…>
```

## Common mistakes

| Mistake | Fix |
| --- | --- |
| Messaging before diagnosing | Find the reason first |
| The same message to every lapsed person | Segment by reason and stage |
| Guilt as a hook | A reason that helps |
| Strict daily streaks | Forgiveness and weekly goals |
| Sending users back to onboarding | Resume where they left off |
| No end to the plan | Cap and stop |
| Counting reopens as success | Quality of the return and harm |
