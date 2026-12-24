import { cpSync, existsSync, mkdirSync, readFileSync, writeFileSync } from "node:fs";
import { dirname, join } from "node:path";
import type { SiteConfig } from "vitepress";
import { sidebar } from "./sidebar.mts";

/** Where the website is hosted. This is used for links in the files for AI, as these are read outside of the website. */
export const site = new URL(process.env.DOCS_URL ?? "https://wendelstein7.github.io/Plethora-Fabric/");

/** Turn the source of a page into plain Markdown, which makes sense without the rest of the website. */
function plainMarkdown(root: string, source: string): string {
  return source
    .replace(/^---\n.*?\n---\n/s, "")
    .replace(/<!--.*?-->\n*/gs, "")
    .replace(/^<<< @\/(.+)$/gm, (_, file) => `\`\`\`lua\n${readFileSync(join(root, file), "utf8").trim()}\n\`\`\``)
    .replace(/^::: \w+ (.+)\n(.*?)\n:::$/gms, "**$1:** $2")
    .replace(/^!\[.*\n\n?/gm, "")
    .replace(/\]\(\.\.\/((guide|items|reference|examples)\/)/g, `](${site}$1`)
    .trim() + "\n";
}

function frontmatter(source: string, key: string): string {
  return source.match(new RegExp(`^${key}: (.+)$`, "m"))?.[1] ?? "";
}

/** Links to a heading are not checked by VitePress, so do so ourselves. */
function checkLinks(config: SiteConfig, pages: string[]) {
  const html = (page: string) => readFileSync(join(config.outDir, `${page}.html`), "utf8");
  for (const page of pages) {
    for (const [, target, hash] of html(page).matchAll(/href="([^"#]*)#([^"]+)"/g)) {
      if (target.startsWith("http")) continue;
      const path = target === "" ? page : new URL(target, site + page).pathname.replace(site.pathname, "");
      if (!html(path).includes(`id="${decodeURIComponent(hash)}"`)) {
        throw new Error(`${page} links to ${path}#${hash}, which does not exist`);
      }
    }
  }
}

/**
 * Write our documentation in the formats AI tools can use best:
 * - Every page as Markdown, at the same address with `.md` at the end.
 * - `llms.txt`, with the most important facts and a list of all pages. See https://llmstxt.org.
 * - `llms-full.txt`, with everything in a single file.
 */
export function writeFilesForAi(config: SiteConfig) {
  const root = config.root;
  const facts = readFileSync(join(root, "notes/ai.md"), "utf8").trim();
  const index = [facts];
  const everything = [facts];

  for (const { text, items } of sidebar) {
    index.push(`## ${text}`);
    const list: string[] = [];
    for (const item of items) {
      const source = readFileSync(join(root, `${item.link}.md`), "utf8");
      const markdown = plainMarkdown(root, source);
      const file = join(config.outDir, `${item.link}.md`);
      mkdirSync(dirname(file), { recursive: true });
      writeFileSync(file, markdown);

      const url = `${site}${item.link.slice(1)}.md`;
      list.push(`- [${frontmatter(source, "title")}](${url}): ${frontmatter(source, "description")}`);
      everything.push(`<!-- ${url} -->\n\n${markdown.trim()}`);
    }
    index.push(list.join("\n"));
  }
  index.push(
    "## Optional",
    `- [Everything in one file](${site}llms-full.txt): All pages above.\n` +
    `- [Lua type definitions](${site}plethora.lua): All methods and fields, for the Lua language server.`,
  );

  // Pages link to these, so they can be downloaded
  cpSync(join(root, "examples"), join(config.outDir, "examples"), { recursive: true });

  writeFileSync(join(config.outDir, "llms.txt"), index.join("\n\n") + "\n");
  writeFileSync(join(config.outDir, "llms-full.txt"), everything.join("\n\n---\n\n") + "\n");

  const pages = sidebar.flatMap(({ items }) => items.map(({ link }) => link.slice(1)));
  if (pages.some((page) => !existsSync(join(config.outDir, `${page}.html`)))) throw new Error("A page is missing");
  checkLinks(config, pages);
}
