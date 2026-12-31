---
name: aha-moment
description: 'Load before you define when a new user first feels an app''s value, decide what counts as "activated", or shorten the path to it, even with all the facts given. Use for "what is our aha moment", "users sign up and never do the thing", "how fast should the first session reach value" or "what should we cut from the first screens". The first-session flow: onboarding. The days after: week-one-playbook.'
---

# Aha Moment

The **aha moment** is the first time a person experiences the thing the app is for. Almost everything in week-one retention is decided by whether people reach it, how fast, and what they leave behind when they do. This skill defines it, sets a budget for reaching it, and clears the path.

## Initial Response

If the user runs this skill on its own, with no request attached, reply only with:

> I'm ready to find your app's aha moment and shorten the path to it. Tell me what the app does, what a new person does in the first minutes, and any data you have on who comes back.

Otherwise, start on the request.

## Operating Posture

Be concrete: an aha moment is an **observable moment**, not a feeling. If you can't name the action and what the person sees right after it, you haven't found it yet. Be willing to say that the real value is further away than the design assumes.

## Hard Rules

1. **Name it as an action plus a result:** "The person adds their first trip and sees their itinerary laid out by day." Not "they understand the benefits".
2. **It must be the job, not a feature tour.** The aha moment is the job in `jobs-to-be-done` being done once, not the app being explained.
3. **Set a budget** in time and steps, and defend it screen by screen.
4. **Everything not needed to reach it waits:** accounts, permissions, profile questions, tutorials, upsells. If something is required (for instance a permission the value depends on), say why.
5. **Never leave the person with an empty app.** An empty state is where aha dies. Seed, prefill, import, or show a believable example.
6. **Define activation as the aha action plus a threshold** so you can measure it.
7. **Test the definition against data or interviews** before building around it.

## Finding it

Use whichever evidence you have, strongest first:

1. **Behavioural data:** compare people who returned in week one with people who didn't. Which first-session actions separate them? The action that most separates them, plus a count (for example "created 2 items"), is a candidate. Correlation isn't proof, so check it with a test or with interviews.
2. **Interviews:** ask returning users "when did you first feel this was useful?" and ask lapsed users "what were you hoping it would do for you?" (see `continuous-discovery`).
3. **The job:** from `jobs-to-be-done`, the moment the first small piece of progress is made. For a tracker, the first entry and a first useful reflection of it. For a planner, the first plan that looks like something they would use. For a learning app, the first thing they now know or can do.
4. **Reasoning, when you have nothing else:** pick the smallest version of the job that a person would be pleased to have done, and mark it as a hypothesis to test.

## The path to it

List every step from first open to the aha moment, then challenge each one:

| Step | Needed for the aha? | If not: cut, defer or hide | If yes: make it faster |
| --- | --- | --- | --- |
| Splash and welcome | No | Cut to a single screen or none | |
| Account creation | Usually no | Defer until after value, or after the aha action | One-tap sign-in options |
| Notification permission | No (unless the value is a reminder) | Ask after the aha, with a pre-prompt | |
| Profile and preference questions | Partly | Ask only what changes the first result (see `onboarding` for questionnaire patterns) | Defaults, skip option |
| Tutorial overlays | No | Teach by doing | In-context hints |
| Data entry | Yes | | Prefill, import, suggestions, large controls, one decision per screen |
| First result | Yes | | Show it immediately and make it look good |

### Tactics to shorten it

- **Seed the empty state:** example content the person can edit or delete, or a guided first item with the first field filled.
- **Prefill from what's already known:** device locale and time zone, calendar or photos only with permission and a clear reason.
- **Reduce typing:** pickers, chips, defaults, voice, scanning.
- **Ask the question that personalises the first result,** not a form.
- **Show the result before the full setup:** value first, setup later.
- **Progressive disclosure:** the second feature appears after the first has been used.
- **A clear next action after the aha:** "Add another" or "See tomorrow's plan", so the first success rolls into the second.

## Budget

State a budget and keep it visible in the design review:

| Budget | Example |
| --- | --- |
| Time to aha | Under 2 minutes from first open, for a daily-use app (adjust by app) |
| Steps to aha | At most N taps and N decisions |
| Asks before aha | Zero required that aren't part of the job |

The numbers depend on the app; the point is that they exist, are small, and are checked.

## After the aha: leave something behind

The aha moment should end with **an investment** that makes the next visit better: a saved item, a preference, a plan, a streak that matters, a small commitment. Then plant the return: "Tomorrow: …" (see `week-one-playbook`).

## Measuring

- **Activation rate:** share of new people who reach the aha action within the budget.
- **Time to aha:** median and the slow tail.
- **Activated vs not:** compare their week-one retention. If activation doesn't move retention, the definition is wrong.
- **Drop-off by step** on the path (see `improve-retention`).

## Output

```md
## Aha moment: <app>
Definition: <action + result + threshold>
Evidence: <data / interviews / hypothesis>
Budget: <time, steps, asks>
Path today: <steps> -> Path proposed: <steps>
Cut or deferred: <list with reason>
Empty-state plan: <how the first screen is never empty>
What they leave behind: <investment>
Activation event and how it is read: <…>
First test: <…>
```

## Common mistakes

| Mistake | Fix |
| --- | --- |
| Treating "finished onboarding" as the aha moment | The aha is the job done once |
| Account wall before value | Defer, or ask after the first result |
| Empty first screen | Seed, prefill or show an example |
| Long tutorial | Teach by doing |
| Defining activation as "opened the app" | An action that shows the value was received |
| Building around a guess about the aha moment | Test it with data or interviews first |
