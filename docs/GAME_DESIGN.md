# Volta ao Mundo: game design (v0.1, 2026-11-28)

The single source of truth for every agent. Evidence: docs/research/MARKET.md (19,008 store reviews). If a task contradicts this file, this file wins; ask the lead before changing it.

## Pitch

Dad and son drive an original electric pickup around the world. Each country is a short Enduro style race (day, night, rain, snow, fog, tunnels with headlights) where the speed keeps rising while you don't crash. Answers to quick English, Spanish and math questions are lanes on the road: you answer by steering, never by stopping. Kids and adults play the same game; a 2 to 5 minute session, one thumb, portrait.

## Pillars (from the research, in order of impact)

1. **One more try.** PLAY to racing in under 3 s. A race lasts 60 to 120 s. PLAY AGAIN restarts at once. No menus between races.
2. **One thumb, portrait.** Tap or hold the left/right half, or drag, to change lane. Nothing else is required. No small buttons, no tilt.
3. **Fair and readable.** No cheating AI, no game over, no lives. A crash costs speed and the combo, and the cause is clear on screen.
4. **Speed is the tension.** Enduro speed steps: +10% every 4.5 s without a crash, up to +50%. A crash costs two steps.
5. **Learning is a lane.** A question sign appears ahead, the answers are painted on 2 or 3 lanes, and you steer into one. Right: turbo, coins, the voice says the word. Wrong: a small slow down, and the voice says the right answer. Never a pop up, never a pause.
6. **Travel is the variety.** Each country changes the road, scenery, palette, weather, landmarks and vocabulary.
7. **Respect the player.** Zero ads, zero energy, zero waiting, zero premium currency, 100% offline, no login, no data collection. Progress is saved locally and never lost.
8. **A goal every race.** 3 stars per race (finish, overtake goal, learning goal), a personal best, and a ghost of the best run.
9. **Not babyish.** The question level comes from the player profile, chosen with one tap: CRIANÇA (5 to 7), JOVEM (8 to 12), ADULTO, or SÓ CORRER (no questions).

## Session flow (fixed, logical)

TITLE (big JOGAR, profile chip, 16/32 BITS chip) → WORLD MAP (the next country is preselected; one tap starts it) → 3-2-1 → RACE → RESULT (stars, time, overtakes, right answers, coins, new best; buttons DE NOVO and PRÓXIMO PAÍS) → the next race starts directly.

The first race (Brasil) is the invisible tutorial: the first 20 s have no traffic and only lane arrows, then one easy question, then traffic.

## Race anatomy (60 to 120 s)

- 3 or 4 legs. Each leg has its own weather or light from the country schedule, with a banner such as "NOITE!" or "NEVE!".
- 1 or 2 tunnels: it gets dark and the headlight bulb appears. A tap gives bright lights and coins; with no tap the lights turn on dim after 2 s.
- 4 to 6 question gates per race, never closer than 8 s apart, never inside a tunnel.
- Traffic gets denser in each leg. Near misses give +1 and a sparkle. Overtakes are counted ("PASSOU 10 CARROS!").
- Items (Mario Kart touch): boxes on the road give TURBO, ESCUDO (shield) or ÍMÃ (magnet for coins). One item at a time, used at once, no extra button.
- Finish line with the country's landmark behind it.

## Countries (fixed order, unlock by finishing the previous one)

| # | Country | Road and scenery | Weather schedule | Words |
|---|---|---|---|---|
| 1 | Brasil | coast, palm trees, Pão de Açúcar | day, sunset, night + tunnel, rain | pt to en basics |
| 2 | Estados Unidos | desert highway, NY skyline | day, noon, sunset, night | en |
| 3 | México | cactus, pyramids, colorful towns | sun, sunset, night | es |
| 4 | Canadá | pine forest, lakes | day, snow, night snow | en |
| 5 | Reino Unido | green fields, Big Ben | fog, rain, night | en |
| 6 | França | vineyards, Eiffel | day, sunset, night + tunnel | en/es |
| 7 | Espanha | Sagrada Família, olive trees | sun, noon, sunset | es |
| 8 | Itália | Colosseum, Pisa, hills | day, rain, sunset | en/es |
| 9 | Egito | sand, pyramids, Nile | noon (heat haze), sunset, night | en/es |
| 10 | Japão | Fuji, cherry trees, city lights | day, rain, night neon | en/es |
| 11 | Austrália | outback, Sydney | sun, sunset, night | en |
| 12 | Noruega / Polo Norte | ice, aurora | snow, night aurora, blizzard | en/es |

After country 12 a WORLD TOUR loop replays every country with denser traffic and harder questions.

## Questions (pure logic, edu/ package)

- **Math:** CRIANÇA: count 1 to 10 (pictures), a + b up to 10. JOVEM: + and − up to 100, simple ×. ADULTO: ×, ÷, two step sums, done fast at speed.
- **English / Spanish:** a picture or a Portuguese word on the sign, 2 or 3 written answers on the lanes (CRIANÇA gets 2 lanes and pictures). Vocabulary per country theme (car, road, food, animals, colors, numbers, places). The voice says the right word in its language after every gate.
- Adaptive: 3 right in a row moves up a little, 2 wrong moves down. Wrong answers come back later in the same session.

## Cars (garage, cosmetic first)

The PICAPE (original angular electric pickup) is the default, with dad and son in the cabin. Other cars are unlocked with stars, never with money: FUSCA, JIPE, BUGGY, VAN, and a SUPER PICAPE. Cars differ only a little in feel (grip on snow, top speed versus acceleration), never in a pay to win way. Colors and stickers are bought with coins. Who drives: dad, son, or both (both = dad steers and the son reads the questions aloud: a story touch, no extra control).

## Look and sound

16 bit pixel art by default; 32 BITS draws the HUD, the title and close ups at 2x/4x with the clean cartoon style (thick dark outlines, flat colors with one soft shade, round friendly faces). The game runs at 60 fps on old phones. Sounds use short synth sfx; the phone's offline TTS speaks the en/es/pt words.

## Architecture rules

SOLID, one responsibility per class, pure logic without android imports and with tests in tests/*Test.java (plain runner, scripts/test.sh). Every agent edits only the files of its task, adds tests, and reports the last test lines. Code, comments and docs are in English, with ":" and never " - " in comments; UI text is in Portuguese. No brands or copyrighted characters; nobody shirtless.
