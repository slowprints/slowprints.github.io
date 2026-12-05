// The site's base path: "/" locally, "/slowprints/" on GitHub Pages (from vite.config.ts `base`).
const BASE = import.meta.env.BASE_URL;

// React Router's basename: "/slowprints" on GitHub Pages, undefined locally
export const routerBasename = BASE === "/" ? undefined : BASE.replace(/\/$/, "");

// Turns a site path stored in the database (e.g. "/photos/bookmark.jpg") into one that works under the
// base path ("/slowprints/photos/bookmark.jpg"). Full https:// URLs are returned unchanged.
export function siteUrl(path: string): string {
  if (!path.startsWith("/") || path.startsWith("//")) return path;
  return BASE.replace(/\/$/, "") + path;
}
