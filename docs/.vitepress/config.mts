import { defineConfig } from "vitepress";
import { site, writeFilesForAi } from "./ai.mts";
import { sidebar } from "./sidebar.mts";

export default defineConfig({
  title: "Plethora",
  description: "Documentation of Plethora for Minecraft 26.3, an addon for CC: Tweaked.",
  lang: "en",
  base: site.pathname,
  // Notes are part of the reference pages, and are not pages by themselves
  srcExclude: ["notes/**", "README.md"],
  cleanUrls: true,
  // Programs are copied to the website afterwards, see writeFilesForAi
  ignoreDeadLinks: [/\/examples\/\w+\.lua$/],

  head: [["link", { rel: "icon", href: `${site.pathname}icon.png` }]],

  // Tell AI tools where to find each page as plain Markdown
  transformHead: ({ page }) => [
    ["link", { rel: "alternate", type: "text/markdown", href: `${site.pathname}${page}` }],
  ],

  markdown: {
    // Use the same anchors as GitHub, so links work there too
    anchor: { slugify: (title) => title.trim().toLowerCase().replace(/[^\w\- ]/g, "").replaceAll(" ", "-") },
  },

  themeConfig: {
    logo: "/icon.png",
    search: { provider: "local" },
    outline: [2, 3],
    sidebar,
    nav: [
      { text: "Guide", link: "/guide/getting-started", activeMatch: "/guide/" },
      { text: "Items", link: "/items/scanner", activeMatch: "/items/" },
      { text: "Reference", link: "/reference/modules", activeMatch: "/reference/" },
      { text: "Minecraft 26.3", link: "https://github.com/Wendelstein7/Plethora-Fabric/releases" },
    ],
    socialLinks: [{ icon: "github", link: "https://github.com/Wendelstein7/Plethora-Fabric" }],
    editLink: {
      pattern: ({ filePath }) => {
        // Reference pages are generated, so link to the notes they are made of
        const file = filePath.replace(/^(items|reference)\//, "notes/");
        return `https://github.com/Wendelstein7/Plethora-Fabric/edit/26.3/docs/${file}`;
      },
      text: "Improve this page",
    },
  },

  buildEnd: writeFilesForAi,
});
