import { useRef, useState, type KeyboardEvent, type TouchEvent } from "react";
import type { ItemPhoto } from "./types";
import { siteUrl } from "../../utils/siteUrl";

type ItemGalleryProps = {
  photos: ItemPhoto[]; // in display order (item_photo.sort_order)
  itemName: string;
};

const SWIPE_MIN_PX = 40; // how far a finger must move sideways to count as a swipe

// Item page photos. One photo: just the photo. Several: a carousel with previous/next arrows
// (wrapping around), swipe on touch screens, left/right arrow keys, a "2 / 4" counter and thumbnails.
export default function ItemGallery({ photos, itemName }: ItemGalleryProps) {
  const [selectedIndex, setSelectedIndex] = useState(0);
  const touchStartX = useRef<number | null>(null);

  if (photos.length === 0) {
    return <div className="item-gallery-main item-photo-placeholder" aria-hidden="true">No photo yet</div>;
  }

  const count = photos.length;
  const index = Math.min(selectedIndex, count - 1);
  const selected = photos[index];
  const go = (by: number) => setSelectedIndex((index + by + count) % count);

  function onKeyDown(e: KeyboardEvent) {
    if (e.key === "ArrowLeft") { e.preventDefault(); go(-1); }
    else if (e.key === "ArrowRight") { e.preventDefault(); go(1); }
  }

  function onTouchEnd(e: TouchEvent) {
    if (touchStartX.current === null) return;
    const moved = e.changedTouches[0].clientX - touchStartX.current;
    touchStartX.current = null;
    if (Math.abs(moved) >= SWIPE_MIN_PX) go(moved < 0 ? 1 : -1); // swipe left = next photo
  }

  if (count === 1) {
    return (
      <div className="item-gallery">
        <img src={siteUrl(selected.url)} alt={selected.altText ?? itemName} className="item-gallery-main" />
      </div>
    );
  }

  return (
    <div className="item-gallery">
      <div
        className="item-carousel"
        role="region"
        aria-roledescription="carousel"
        aria-label={`${itemName} photos`}
        tabIndex={0}
        onKeyDown={onKeyDown}
        onTouchStart={(e) => (touchStartX.current = e.touches[0].clientX)}
        onTouchEnd={onTouchEnd}
      >
        <img
          src={siteUrl(selected.url)}
          alt={selected.altText ?? `${itemName}, photo ${index + 1} of ${count}`}
          className="item-gallery-main"
          draggable={false}
        />
        <button type="button" className="item-carousel-btn item-carousel-prev" aria-label="Previous photo"
          onClick={() => go(-1)}>‹</button>
        <button type="button" className="item-carousel-btn item-carousel-next" aria-label="Next photo"
          onClick={() => go(1)}>›</button>
        <span className="item-carousel-count" aria-live="polite">{index + 1} / {count}</span>
      </div>

      <div className="d-flex flex-wrap gap-2 mt-2" role="group" aria-label="Photos">
        {photos.map((photo, i) => (
          <button
            key={photo.id}
            type="button"
            className={`item-gallery-thumb${i === index ? " selected" : ""}`}
            aria-label={`Show photo ${i + 1} of ${count}`}
            aria-pressed={i === index}
            onClick={() => setSelectedIndex(i)}
          >
            <img src={siteUrl(photo.url)} alt="" loading="lazy" />
          </button>
        ))}
      </div>

      {/* load the other photos now, so the next/previous click shows them instantly */}
      <div hidden>
        {photos.map((photo) => <img key={photo.id} src={siteUrl(photo.url)} alt="" />)}
      </div>
    </div>
  );
}
