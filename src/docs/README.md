# How the documentation is made

**Looking for the documentation itself? [Read it here](../../docs/README.md).**

The finished pages are in [`docs`](../../docs/README.md). Some of these are written by hand. The others are generated: they
combine the files in this folder with descriptions in the code, and with recipes and slots from the game.

| To change | Edit |
| --- | --- |
| A guide | The page itself, in `docs/guide` |
| An example | The program and the list, in `docs/examples` |
| The page of an item, or a page of the reference | The file with the same name in this folder |
| The short description of a method | The method in the code |
| The title, description or order of a page | `Navigation.kt`, in `src/gametest` |
| The facts at the start of the files for AI | `ai.md` in this folder |

Then run this in the root of the project:

```bash
./gradlew generateDocs
```

This also updates the links at the top and bottom of each page, the lists of pages, `llms.txt`, `llms-full.txt` and the
types in `plethora.lua`.

After changing how something looks, or one of the recipes, also take the pictures again. This opens the game for about a
minute:

```bash
./gradlew generateDocsPictures
```

`./gradlew runGameTest` runs all example programs. It fails if anything is outdated or not explained, or if a link or
picture is missing.

## Writing

- Link to the finished pages, such as `../../docs/guide/energy.md`. The generator changes these to work from the page
  itself.
- A line with nothing but a link to a program is replaced by its code.
- Each file starts with a warning, for those who find it by searching. The generator adds this, and leaves it out of the
  finished pages.
- `shared-2d.md` and `shared-3d.md` explain methods which several objects have, and `parameters.md` explains parameters
  which mean the same everywhere.
- `recorded` has real metadata from the game, which is recorded while generating.
