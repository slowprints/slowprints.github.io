import { useState } from "react";
import type { ItemPhoto } from "./types";
import { siteUrl } from "../../utils/siteUrl";

type ItemGalleryProps = {
  photos: ItemPhoto[]; // in display order
  itemName: string;
};

// Item page photos: one large photo, plus clickable thumbnails when there's more than one
export default function ItemGallery({ photos, itemName }: ItemGalleryProps) {
  const [selectedIndex, setSelectedIndex] = useState(0);

  if (photos.length === 0) {
    return <div className="item-gallery-main item-photo-placeholder" aria-hidden="true">No photo yet</div>;
  }

  const index = Math.min(selectedIndex, photos.length - 1);
  const selected = photos[index];

  return (
    <div className="item-gallery">
      <img src={siteUrl(selected.url)} alt={selected.altText ?? itemName} className="item-gallery-main" />
      {photos.length > 1 && (
        <div className="d-flex flex-wrap gap-2 mt-2" role="group" aria-label="Photos">
          {photos.map((photo, i) => (
            <button
              key={photo.id}
              type="button"
              className={`item-gallery-thumb${i === index ? " selected" : ""}`}
              aria-label={`Show photo ${i + 1} of ${photos.length}`}
              aria-pressed={i === index}
              onClick={() => setSelectedIndex(i)}
            >
              <img src={siteUrl(photo.url)} alt="" loading="lazy" />
            </button>
          ))}
        </div>
      )}
    </div>
  );
}
