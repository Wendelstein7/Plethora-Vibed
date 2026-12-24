# Documentation

The website with the documentation of Plethora, made with [VitePress](https://vitepress.dev).

- `guide/`: guides, written by hand.
- `examples/`: complete programs. Our tests run all of these.
- `notes/`: explanations of each method and field, as well as recorded examples of metadata.
- `public/images/items`, `recipes` and `pages`: **pictures**, which are taken by one of the client tests.
- `items/`, `reference/` and `public/plethora.lua`: **generated**, so don't change these. They combine `notes/` with the
  descriptions in the code, and with recipes and slots from the game.

After changing a method or its notes, run this in the root of the project:

```bash
./gradlew generateDocs
```

After changing how something looks, or one of the recipes, also take the pictures again. This opens the game for about a
minute:

```bash
./gradlew generateDocsPictures
```

`./gradlew runGameTest` fails if these files are outdated, if a method, parameter or field is not explained, or if an
example uses a method which does not exist.

To look at the website while working on it:

```bash
npm ci
npm run dev
```

`npm run build` also writes the files for AI: `llms.txt`, `llms-full.txt` and every page as Markdown. The address of the
website can be changed with `DOCS_URL`.

Use relative links with `.md`, such as `../guide/energy.md`. These work on the website as well as on GitHub.
