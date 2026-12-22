import { useState } from "react";
import { Link } from "react-router-dom";
import { formatPriceRange } from "../../utils/money";
import { siteUrl } from "../../utils/siteUrl";
import { formatPercent, rulesForPrice } from "../../utils/pricing";
import { useDiscountRules } from "../discount/DiscountRulesContext";
import type { ItemCardProps, ItemPhoto } from "./types";
import { usePhotoCarousel } from "./usePhotoCarousel";

// One item on the Items page; clicking anywhere on it (except the photo arrows) opens the item's page.
// The item name is the link; Bootstrap's stretched-link makes it cover the whole card.
export default function ItemCard({ item, lines, photos }: ItemCardProps) {
  const rules = useDiscountRules();
  const price = formatPriceRange(lines.map((l) => l.price));

  // a note for every size whose price matches a discount rule
  const discountNotes = lines.flatMap((line) =>
    rulesForPrice(rules, line.price).map((rule) => ({
      key: `${line.itemLineId}-${rule.id}`,
      text: `${lines.length > 1 ? `Size ${line.size}: ` : ""}buy ${rule.minQuantity}+, save ${formatPercent(rule.discountPercent)}`,
    }))
  );

  return (
    <div className="item-card card h-100 overflow-hidden">
      <CardPhotos photos={photos} itemName={item.name} />
      <div className="card-body d-flex flex-column align-items-center justify-content-center text-center">
        <h5 className="card-title mb-1 text-capitalize">
          <Link to={`/items/${item.id}`} className="stretched-link item-card-link">{item.name}</Link>
        </h5>
        <span className={price ? "fw-semibold" : "text-muted small"}>{price ?? "No price yet"}</span>
        {discountNotes.map((note) => (
          <span key={note.key} className="discount-note mt-2">
            {note.text.charAt(0).toUpperCase() + note.text.slice(1)}
          </span>
        ))}
      </div>
    </div>
  );
}

// The card's photo. Several photos: small previous/next arrows (on hover with a mouse, always on
// touch screens), swipe, left/right arrow keys while an arrow has focus, and dots for which photo is showing.
function CardPhotos({ photos, itemName }: { photos: ItemPhoto[]; itemName: string }) {
  const { index, go, onKeyDown, swipeHandlers } = usePhotoCarousel(photos.length);
  const [warm, setWarm] = useState(false); // load the other photos once someone shows interest

  if (photos.length === 0) {
    return <div className="item-card-photo item-photo-placeholder" aria-hidden="true">No photo yet</div>;
  }

  const count = photos.length;
  const photo = photos[index];
  const img = (
    <img
      src={siteUrl(photo.url)}
      alt={photo.altText ?? (count > 1 ? `${itemName}, photo ${index + 1} of ${count}` : itemName)}
      className="item-card-photo"
      loading="lazy" // only download photos as they scroll into view
      draggable={false}
    />
  );
  if (count === 1) return img;

  // the arrows sit above the card's stretched link, so clicking them changes the photo instead of opening the item
  const step = (by: number) => { setWarm(true); go(by); };
  return (
    <div
      className="item-card-carousel"
      onKeyDown={onKeyDown}
      onPointerEnter={() => setWarm(true)}
      onTouchStart={(e) => { setWarm(true); swipeHandlers.onTouchStart(e); }}
      onTouchEnd={swipeHandlers.onTouchEnd}
    >
      {img}
      <button type="button" className="item-card-carousel-btn prev" aria-label={`Previous ${itemName} photo`}
        onClick={() => step(-1)}>‹</button>
      <button type="button" className="item-card-carousel-btn next" aria-label={`Next ${itemName} photo`}
        onClick={() => step(1)}>›</button>
      <div className="item-card-dots" aria-hidden="true">
        {photos.map((p, i) => <span key={p.id} className={i === index ? "active" : undefined} />)}
      </div>
      <span className="visually-hidden" aria-live="polite">Photo {index + 1} of {count}</span>
      {warm && (
        <div hidden>
          {photos.map((p) => <img key={p.id} src={siteUrl(p.url)} alt="" />)}
        </div>
      )}
    </div>
  );
}
