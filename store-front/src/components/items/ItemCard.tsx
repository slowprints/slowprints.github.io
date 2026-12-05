import { Link } from "react-router-dom";
import { formatPriceRange } from "../../utils/money";
import { siteUrl } from "../../utils/siteUrl";
import { formatPercent, rulesForPrice } from "../../utils/pricing";
import { useDiscountRules } from "../discount/DiscountRulesContext";
import type { ItemCardProps } from "./types";

// One item on the Items page; clicking it opens the item's detail page
export default function ItemCard({ item, lines, photo }: ItemCardProps) {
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
    <Link to={`/items/${item.id}`} className="item-card card h-100 text-decoration-none overflow-hidden">
      {photo ? (
        <img
          src={siteUrl(photo.url)}
          alt={photo.altText ?? item.name}
          className="item-card-photo"
          loading="lazy" // only download photos as they scroll into view
        />
      ) : (
        <div className="item-card-photo item-photo-placeholder" aria-hidden="true">No photo yet</div>
      )}
      <div className="card-body d-flex flex-column align-items-center justify-content-center text-center">
        <h5 className="card-title mb-1 text-capitalize">{item.name}</h5>
        <span className={price ? "fw-semibold" : "text-muted small"}>{price ?? "No price yet"}</span>
        {discountNotes.map((note) => (
          <span key={note.key} className="discount-note mt-2">
            {note.text.charAt(0).toUpperCase() + note.text.slice(1)}
          </span>
        ))}
      </div>
    </Link>
  );
}
