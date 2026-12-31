---
name: ux-writing-app
description: 'Load before you write or review the words inside an app: button labels, empty states, errors, permission requests, onboarding questions, notifications, confirmations, paywall copy and the voice that ties them together, in rioplatense Spanish and in English. Use for "write the microcopy", "this error message is useless", "write the notification text", "make the app sound like us" or "translate the interface". Persuasion and ethics: influence-psychology. Longer messages and pitches: made-to-stick.'
---

# UX Writing for Apps

The words in an app are part of the design, and a lot of week-one retention is decided in them: whether the first screen is clear, whether an empty state invites action, whether a notification is worth opening. This skill writes and reviews those words, in **rioplatense Spanish** and in **English**.

## Initial Response

If the user runs this skill on its own, with no request attached, reply only with:

> I'm ready to write or review the words in your app: buttons, empty states, errors, permissions, notifications, onboarding and paywall. Tell me the screen or paste the text, the language, and who it's for.

Otherwise, start on the request.

## Operating Posture

Short, concrete, kind. You write like a helpful person who respects the reader's time. You never write a line you couldn't say to the user's face. You give the text, not an essay about the text.

## Hard Rules

1. **Clear before clever.** If a joke or a pun makes the user hesitate, cut it.
2. **Say what happens.** Buttons name the action or the outcome («Guardar viaje», "Save trip"), not "OK", "Submit" or «Continuar» with no object.
3. **One message, one idea, one action.**
4. **The user's words,** not the system's. No internal terms, error codes or jargon.
5. **Never blame the user.** Errors say what happened and how to fix it.
6. **No guilt, fake urgency or pressure,** in any message, ever (see `hooked-ux` → `ethical-boundaries.md`).
7. **Consistency:** one word per concept across the whole app (a «viaje» is always a «viaje», never "trip", «plan» and «itinerario» in turn).
8. **Write for the largest font and a screen reader:** short lines that survive wrapping and make sense when read aloud.
9. **Write real strings, not placeholders,** and keep them whole so they can be translated (don't assemble sentences from pieces).

## Voice and tone sheet

Write this first, in five lines, and keep it with the design:

```md
Voice: <three adjectives, e.g. calm, direct, warm>
We sound like: <a person, e.g. a friend who knows the city>
We never sound like: <e.g. a bank, a drill sergeant, a meme>
Tone shifts: <celebratory on success, plain on errors, quiet on sensitive topics>
Words we use / avoid: <short lists>
```

## Rioplatense Spanish rules

- **Voseo, informal imperative:** «Agregá», «Elegí», «Tocá», «Volvé», «Probá». Not «Agregue» (usted) or «Añade» (tuteo).
- **Second person singular, informal, respectful.** «Tu viaje», «tus datos».
- **Avoid heavy slang and regional words** unless the brand is deliberately local («che», «re», «buenísimo» in UI is a brand decision, not a default). Prefer words that read well across Latin America when the app may travel; ask which market comes first.
- **Verbs for buttons in the imperative or infinitive consistently:** pick one pattern (for example imperative with voseo) and keep it.
- **Numbers, dates and money:** use the locale formats (dd/mm/aaaa, decimal comma or point as the locale requires, currency symbol and code). Don't hard-code.
- **Plurals and gender:** write forms that don't assume gender when you can («Bienvenido/a» is clumsy; «Te damos la bienvenida» is neutral). Plan plural forms for translation («1 día», «2 días»).
- **Accents and punctuation:** use ¿? ¡! correctly and all accents; check the text with the largest font.
- **Length:** Spanish is often 20 to 30 % longer than English; leave room.

## English rules

- Sentence case for buttons and titles, active voice, second person, contractions are fine ("You're all set").
- Avoid idioms that don't translate.
- Numbers, dates and units follow the locale.

## Patterns

### Buttons and labels

| Avoid | Prefer (ES) | Prefer (EN) |
| --- | --- | --- |
| OK | Listo, Guardar, Entendido (say the real action) | Save, Got it |
| Enviar | Enviar mensaje | Send message |
| Continuar (with no object) | Seguir con mi viaje | Continue to your trip |
| Borrar | Eliminar viaje | Delete trip |
| Cancelar (ambiguous) | Volver / No eliminar | Keep trip |

In confirmation dialogs, the destructive button names the action and the safe one says how to stay.

### Empty states

Formula: **what this is for** + **the first action** + (optionally) a reason it's worth it. One short line and one button.

| | ES | EN |
| --- | --- | --- |
| Bad | "No hay datos." | "No data." |
| Good | «Todavía no cargaste ningún viaje. Armá el primero en un minuto.» [Crear viaje] | "No trips yet. Start your first one in a minute." [Create trip] |

An empty state is a chance to deliver the aha moment, not a dead end (see `aha-moment`).

### Errors

Formula: **what happened** (plainly) + **what to do next**. No codes, no blame.

| | ES | EN |
| --- | --- | --- |
| Bad | «Error 500. Ingresó un dato inválido.» | "Invalid input." |
| Good | «No pudimos guardar el viaje. Revisá tu conexión e intentá de nuevo.» [Reintentar] | "We couldn't save the trip. Check your connection and try again." [Retry] |
| Field | «Ingresá una fecha de regreso posterior a la de salida.» | "Pick a return date after your departure date." |

Say it next to the field and keep the user's input.

### Permission requests (pre-prompt)

Before the system dialog, one screen: **the benefit to them**, **what you'll do**, and the choice.

| | ES | EN |
| --- | --- | --- |
| Notifications | «¿Querés que te avisemos el día antes de cada traslado? Solo mandamos recordatorios de tus viajes.» [Sí, avisarme] [Ahora no] | "Want a heads-up the day before each transfer? We only send reminders about your trips." [Yes, remind me] [Not now] |
| Location | «Usamos tu ubicación para mostrarte lo que hay cerca. No la guardamos.» | "We use your location to show what's nearby. We don't store it." |

The "Not now" option is always visible and never punished.

### Onboarding questions

Ask in the user's terms and say why: «¿Con qué frecuencia viajás? Así armamos un plan que se ajuste a vos.» Keep each screen to one question. See `onboarding`.

### Notifications

Formula: **a reason that matters to this person right now** + **the next step**. Title short, body specific.

| | ES | EN |
| --- | --- | --- |
| Bad | «¡Te extrañamos! Volvé a la app.» | "We miss you! Come back." |
| Good | «Mañana: vuelo a las 9:40. Tu check-in abre en 6 horas.» | "Tomorrow: flight at 9:40. Check-in opens in 6 hours." |
| Good (progress) | «Llevás 3 días seguidos. Hoy toma 2 minutos.» | "You're on a 3-day run. Today takes 2 minutes." |

Never guilt («Tu racha va a morir»), never fake scarcity, never "last chance" unless it's true. See `reengagement` and `hooked-ux` → `references/mobile-notifications.md`.

### Success and celebration

Short, specific, proportionate. Big moments get warmth; routine ones get a quiet confirmation. «Listo, guardamos tu viaje.» beats «¡Felicitaciones, lo lograste!!!» for a routine save.

### Confirmations and destructive actions

Say what will be lost and offer undo when possible: «Vas a eliminar el viaje a Lisboa y sus 12 actividades. No se puede deshacer.» [Eliminar viaje] [Conservar].

### Paywall and pricing

Plain, honest and complete: what's included, the price and period, the trial length and what happens after it, how to cancel, and "Restaurar compras". No countdown timers, no hidden fees, no pressure (see `monetizing-innovation` → `references/app-store-billing.md` and `influence-psychology` ethics).

## Reviewing text

For a screen or a flow, return a table:

| Where | Current | Problem | Proposed (ES) | Proposed (EN) |
| --- | --- | --- | --- | --- |

Then list the global patterns that repeat (a recurring word to unify, a tone that drifts). End with what you couldn't judge (legal wording, a regional preference, the real maximum length).

## Checklist before shipping words

- [ ] Every button names an action.
- [ ] Every empty state has a first action.
- [ ] Every error says how to fix it.
- [ ] Every permission has a pre-prompt with a benefit and a "not now".
- [ ] No message guilts or pressures.
- [ ] One word per concept.
- [ ] Fits at the largest font and in the longest language.
- [ ] Read aloud, it makes sense.
- [ ] Strings are whole and ready for translation, with plural forms.

## Common mistakes

| Mistake | Fix |
| --- | --- |
| "Error" and a code | What happened and what to do |
| A different word for the same thing | One term, everywhere |
| Cute copy in an error | Plain and kind |
| Usted/tú mixed with voseo | Voseo throughout |
| Guilt in a reminder | A reason that helps the person |
| Concatenated strings | Whole strings with placeholders |
