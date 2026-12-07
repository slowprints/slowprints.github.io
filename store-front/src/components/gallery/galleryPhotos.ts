// Every image in src/assets/gallery/, found at build time. Vite gives each one a URL that already
// includes the site's base path, so they work locally and on GitHub Pages.
const files = import.meta.glob<string>("../../assets/gallery/*.{jpg,jpeg,png,webp,gif,avif,JPG,JPEG,PNG,WEBP}", {
  eager: true,
  query: "?url",
  import: "default",
});

export type GalleryPhoto = {
  url: string;
  caption: string;
};

// "02-blue_dragon.jpg" -> "Blue dragon"
function captionFrom(path: string): string {
  const name = path
    .split("/")
    .pop()!
    .replace(/\.[^.]+$/, "")
    .replace(/^\d+[\s._-]*/, "")
    .replace(/[_-]+/g, " ")
    .trim();
  return name ? name.charAt(0).toUpperCase() + name.slice(1) : "";
}

export const galleryPhotos: GalleryPhoto[] = Object.keys(files)
  .sort((a, b) => a.localeCompare(b, undefined, { numeric: true, sensitivity: "base" }))
  .map((path) => ({ url: files[path], caption: captionFrom(path) }));
