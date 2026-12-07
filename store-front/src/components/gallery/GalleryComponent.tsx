import { useCallback, useEffect, useState } from "react";
import { galleryPhotos } from "./galleryPhotos";
import "./gallery.css";

// Gallery page: a grid of past creations. Clicking a photo opens it full size,
// with previous/next buttons (and arrow keys) to browse; Escape or the backdrop closes it.
export default function GalleryComponent() {
  const [openIndex, setOpenIndex] = useState<number | null>(null);
  const count = galleryPhotos.length;

  const close = useCallback(() => setOpenIndex(null), []);
  const step = useCallback(
    (by: number) => setOpenIndex((i) => (i === null ? null : (i + by + count) % count)),
    [count],
  );

  useEffect(() => {
    if (openIndex === null) return;
    function onKey(e: KeyboardEvent) {
      if (e.key === "Escape") close();
      else if (e.key === "ArrowRight") step(1);
      else if (e.key === "ArrowLeft") step(-1);
    }
    document.addEventListener("keydown", onKey);
    document.body.style.overflow = "hidden"; // no page scrolling behind the viewer
    return () => {
      document.removeEventListener("keydown", onKey);
      document.body.style.overflow = "";
    };
  }, [openIndex, close, step]);

  const open = openIndex === null ? null : galleryPhotos[openIndex];

  return (
    <div className="container py-4">
      <h1 className="h3 mb-1">Gallery</h1>
      <p className="text-secondary mb-4">Other things we've printed.</p>

      {count === 0 ? (
        <p className="text-secondary">Photos coming soon.</p>
      ) : (
        <div className="gallery-grid">
          {galleryPhotos.map((photo, i) => (
            <button
              key={photo.url}
              type="button"
              className="gallery-tile"
              onClick={() => setOpenIndex(i)}
              aria-label={`Open ${photo.caption || `photo ${i + 1}`}`}
            >
              <img src={photo.url} alt={photo.caption} loading="lazy" />
              {photo.caption && <span className="gallery-caption">{photo.caption}</span>}
            </button>
          ))}
        </div>
      )}

      {open && (
        <div className="gallery-viewer" role="dialog" aria-modal="true" aria-label={open.caption || "Photo"}
          onClick={close}>
          <figure className="gallery-viewer-figure" onClick={(e) => e.stopPropagation()}>
            <img src={open.url} alt={open.caption} />
            <figcaption>
              {open.caption}
              {count > 1 && <span className="ms-2 opacity-75">{openIndex! + 1} / {count}</span>}
            </figcaption>
          </figure>
          <button type="button" className="gallery-viewer-btn gallery-viewer-close" onClick={close}
            aria-label="Close">×</button>
          {count > 1 && (
            <>
              <button type="button" className="gallery-viewer-btn gallery-viewer-prev" aria-label="Previous photo"
                onClick={(e) => { e.stopPropagation(); step(-1); }}>‹</button>
              <button type="button" className="gallery-viewer-btn gallery-viewer-next" aria-label="Next photo"
                onClick={(e) => { e.stopPropagation(); step(1); }}>›</button>
            </>
          )}
        </div>
      )}
    </div>
  );
}
