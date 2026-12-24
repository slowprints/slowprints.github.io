import { useCallback, useEffect, useState } from "react";
import { retrieveInstagramPosts, retrieveYoutubeVideos, type GalleryLink } from "../../api/GalleryApiService";
import { instagramEmbed, youtubeEmbed } from "./embeds";
import { galleryPhotos } from "./galleryPhotos";
import "./gallery.css";

// Gallery page, in three sections:
//   Photos: a grid of past creations. Clicking a photo opens it full size, with previous/next buttons
//           (and arrow keys) to browse; Escape or the backdrop closes it.
//   Instagram / YouTube: embedded posts from the instagram and youtube tables.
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

      <h2 className="gallery-section-title mt-0">Photos</h2>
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

      <InstagramSection />
      <YoutubeSection />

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

// loads one list of links; null while loading, [] if empty, "error" if the request failed
function useLinks(load: () => Promise<{ data: GalleryLink[] }>) {
  const [links, setLinks] = useState<GalleryLink[] | null | "error">(null);
  useEffect(() => {
    load()
      .then((response) => setLinks(response.data))
      .catch((err) => {
        console.log(err);
        setLinks("error");
      });
  }, [load]);
  return links;
}

function SectionStatus({ links, empty }: { links: GalleryLink[] | null | "error"; empty: string }) {
  if (links === null) return <p className="text-secondary">Loading...</p>;
  if (links === "error") return <p className="text-secondary">Couldn't load these right now.</p>;
  return <p className="text-secondary">{empty}</p>;
}

function InstagramSection() {
  const links = useLinks(retrieveInstagramPosts);
  const posts = Array.isArray(links)
    ? links.flatMap((l) => {
        const embed = instagramEmbed(l.link);
        return embed ? [{ id: l.id, ...embed }] : [];
      })
    : [];

  return (
    <section aria-labelledby="gallery-instagram">
      <h2 id="gallery-instagram" className="gallery-section-title">Instagram</h2>
      {posts.length === 0 ? (
        <SectionStatus links={links} empty="Posts coming soon." />
      ) : (
        <div className="gallery-embed-grid">
          {posts.map((post) => (
            <div key={post.id} className="gallery-embed gallery-embed-instagram">
              <iframe src={post.src} title={`Instagram post ${post.id}`} loading="lazy" allowFullScreen />
              <a href={post.postUrl} target="_blank" rel="noopener noreferrer" className="small">Open on Instagram</a>
            </div>
          ))}
        </div>
      )}
    </section>
  );
}

function YoutubeSection() {
  const links = useLinks(retrieveYoutubeVideos);
  const videos = Array.isArray(links)
    ? links.flatMap((l) => {
        const embed = youtubeEmbed(l.link);
        return embed ? [{ id: l.id, ...embed }] : [];
      })
    : [];

  return (
    <section aria-labelledby="gallery-youtube">
      <h2 id="gallery-youtube" className="gallery-section-title">YouTube</h2>
      {videos.length === 0 ? (
        <SectionStatus links={links} empty="Videos coming soon." />
      ) : (
        <div className="gallery-embed-grid">
          {videos.map((video) => (
            <div key={video.id} className="gallery-embed">
              <div className={video.vertical ? "gallery-video gallery-video-vertical" : "gallery-video"}>
                <iframe
                  src={video.src}
                  title={`YouTube video ${video.id}`}
                  loading="lazy"
                  allow="accelerometer; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                  referrerPolicy="strict-origin-when-cross-origin"
                  allowFullScreen
                />
              </div>
              <a href={video.watchUrl} target="_blank" rel="noopener noreferrer" className="small">Watch on YouTube</a>
            </div>
          ))}
        </div>
      )}
    </section>
  );
}
