# 3 lame.exe (Minecraft 1.12.2, Forge)

A horror mod where a stalker follows you around, leaves clues, and eventually hunts you.

## What it does
- **Stalking phase:** at night or in dark places a stalker spawns about 30 blocks away. It keeps its distance and
  freezes when you look at it. Stare at it for about 4 seconds and it blinks behind you.
- **Clues:** every 1-3 minutes while it is around, a sign appears near you (e.g. "my name is / harley mizen / winsley",
  "behind you", "dont look back", "3 lame.exe is watching"), or a red chat message says
  `my name is harley mizen winsley`, along with a cave sound.
- **Aggressive phase:** after 1.5-4 minutes it turns aggressive, screams, chases you, hits for 6 damage and blinds you.
  After about 75 seconds it backs off and starts stalking again.
- **Can't be killed normally.** Hitting it makes it blink away. `/kill @e[type=threelame.stalker]` or the void removes it.
- **Test commands (op):** `/threelame summon` and `/threelame clue`.

## Building it with GitHub (no installs needed)
1. Create a free GitHub account and make a new repository (any name).
2. Upload everything in this folder to it, including the `.github` folder and `src`.
   (If `.github` doesn't upload, use Add file > Create new file, type `.github/workflows/build.yml`,
   and paste in the contents of that file.)
3. Open the repo's **Actions** tab. The "Build mod" job starts by itself and takes a few minutes.
4. When it shows a green tick, open the run and download **3lame-exe-jar** under Artifacts. Unzip it to get the jar.
5. In the CurseForge launcher, make a Minecraft 1.12.2 + Forge profile, open its folder, and put the jar in `mods`.

If the job fails (red cross), open it and copy the error message so it can be fixed.

## Building it on your own PC
Install Java 8 and Gradle 4.9, then run `gradle setupDecompWorkspace build` in this folder.
The jar ends up in `build/libs`. `gradle runClient` starts a test game.

## Changing the monster's image
The stalker is a flat billboard that always faces you, using
`src/main/resources/assets/threelame/textures/entity/stalker.png`. Replace that file with any PNG.
A PNG with a transparent background looks best. The supplied image has a solid gradient background,
so the monster appears as a rectangle until you cut the background out.
If the image appears mirrored, swap the `0` and `1` in the u values in `RenderStalker.java`.
Size is set by `HEIGHT` and `ASPECT` at the top of that file.
