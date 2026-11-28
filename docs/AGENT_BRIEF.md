# Brief for every agent working on G11k

Read first: docs/GAME_DESIGN.md (what to build, wins over everything), docs/ARCHITECTURE.md (packages, extension points), and the classes you will touch. Root: /home/edson-silva/Documents/DowJones/ProjetosPollux/tasks/active/G12Base/G11k.

Rules:
- Edit ONLY the files your task owns (listed in your task). Other agents work at the same time on other files. If you truly need a change in a file you do not own, do not make it: describe it in your report.
- SOLID: one responsibility per class, small classes. Pure logic (no android imports) in the pure packages, tested in tests/*Test.java with tests/Check.java (plain runner). `bash scripts/test.sh` must pass. While other agents edit, an unrelated failure may appear for a minute: re-run before blaming yourself.
- Portrait, 180 virtual px wide, 320 to 400 tall, one thumb. Never pause the race. No game over.
- Code, comments and docs in English; comments use ":" and never " - "; UI text in Portuguese (the pixel font has no % ( ) / = characters: check render/FontOrder.java before writing UI text).
- No brands or copyrighted characters (the pickup is our original electric pickup). No religious statues. Nobody shirtless.
- Art: 16 bit pixel art in tools/*.py (PIL). Clean cartoon style: thick dark outlines, flat colors with one soft shade, round friendly faces.
- Do not run git, do not commit, do not run scripts/send-apk.sh, do not start an emulator. A full build (`ANDROID_HOME=~/Android/Sdk bash scripts/build-apk.sh`) is allowed only at the end, to prove your Android code compiles; if it fails because of another agent's file, say so.
- Report in under 25 lines: files touched, last test lines, build result, what the lead must wire or check.
