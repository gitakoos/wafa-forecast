// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

import { element, mount } from "./dom";

export type Page = "home" | "privacy";

interface Link {
  label: string;
  href: string;
  page?: Page;
}

const base = import.meta.env.BASE_URL;

export const urls = {
  home: base,
  features: `${base}#features`,
  download: `${base}#download`,
  releases: "https://github.com/gitakoos/wafa-forecast/releases/latest",
  privacy: `${base}privacy/`,
  source: "https://github.com/gitakoos/wafa-forecast",
  support: "https://buymeacoffee.com/akoos",
  license: "https://github.com/gitakoos/wafa-forecast/blob/main/LICENSE",
  fontLicense: `${base}fonts/OFL.txt`,
};

const navLinks: Link[] = [
  { label: "Features", href: urls.features },
  { label: "Privacy", href: urls.privacy, page: "privacy" },
  { label: "Source", href: urls.source },
];

const footerColumns: { title: string; links: Link[] }[] = [
  {
    title: "Site",
    links: [
      { label: "Download", href: urls.download },
      { label: "Features", href: urls.features },
      { label: "Privacy", href: urls.privacy, page: "privacy" },
    ],
  },
  {
    title: "Project",
    links: [
      { label: "Source", href: urls.source },
      { label: "MIT License", href: urls.license },
      { label: "Font license", href: urls.fontLicense },
    ],
  },
];

const svgNs = "http://www.w3.org/2000/svg";
const coffeePaths = ["M18 8h1a4 4 0 0 1 0 8h-1", "M2 8h16v9a4 4 0 0 1-4 4H6a4 4 0 0 1-4-4V8z", "M6 1v3", "M10 1v3", "M14 1v3"];

function coffeeIcon(): SVGSVGElement {
  const svg = document.createElementNS(svgNs, "svg");
  svg.setAttribute("viewBox", "0 0 24 24");
  svg.setAttribute("aria-hidden", "true");
  for (const d of coffeePaths) {
    const path = document.createElementNS(svgNs, "path");
    path.setAttribute("d", d);
    svg.append(path);
  }
  return svg;
}

function supportLink(className: string): HTMLAnchorElement {
  const node = element("a", { href: urls.support, className }, [coffeeIcon(), element("span", { textContent: "Support" })]);
  node.rel = "noopener";
  return node;
}

function anchor(link: Link, page: Page, className = ""): HTMLAnchorElement {
  const node = element("a", { href: link.href, textContent: link.label, className });
  if (link.href.startsWith("http")) node.rel = "noopener";
  if (link.page === page) node.setAttribute("aria-current", "page");
  return node;
}

function header(page: Page): Node[] {
  const home = element("a", { href: urls.home, textContent: "WAFA", className: "brand" });
  home.setAttribute("aria-label", "WAFA home");
  const brand = page === "home" ? element("h1", { className: "brand-wrap" }, [home]) : home;
  const nav = element("nav", {}, [
    element(
      "ul",
      {},
      navLinks.map((link) => element("li", {}, [anchor(link, page)])),
    ),
  ]);
  nav.setAttribute("aria-label", "Main");
  return [brand, element("p", { className: "tagline", textContent: "A weather app for Android." }), nav, supportLink("support-button")];
}

function footer(page: Page): Node[] {
  const columns = footerColumns.map((column) => {
    const title = element("h2", { textContent: column.title });
    return element("div", { className: "footer-col" }, [
      title,
      element(
        "ul",
        {},
        [
          ...column.links.map((link) => element("li", {}, [anchor(link, page)])),
          ...(column.title === "Project" ? [element("li", {}, [supportLink("footer-support")])] : []),
        ],
      ),
    ]);
  });
  const sitemap = element("nav", { className: "footer-nav" }, columns);
  sitemap.setAttribute("aria-label", "Site map");

  const mark = element("span", { className: "footer-mark", textContent: "WAFA" });
  mark.setAttribute("aria-hidden", "true");

  return [
    mark,
    element("div", { className: "footer-inner" }, [
      element("div", { className: "footer-brand" }, [
        element("a", { href: urls.home, textContent: "WAFA", className: "wordmark" }),
        element("p", {}, [
          element("span", { textContent: "A weather app for Android." }),
          element("span", { textContent: "No ads, no accounts, no tracking." }),
        ]),
      ]),
      sitemap,
    ]),
    element("div", { className: "footer-bottom" }, [
      element("span", { textContent: "© 2026 Akoos" }),
      anchor({ label: "MIT License", href: urls.license }, page),
    ]),
  ];
}

export function renderChrome(page: Page): void {
  mount("site-header", ...header(page));
  mount("site-footer", ...footer(page));
}
