import { Link } from "react-router-dom";
import type { ItemCardProps } from "./types";

// One item on the Items page; clicking it opens the item's detail page
export default function ItemCard({ item }: ItemCardProps) {
  return (
    <Link to={`/items/${item.id}`} className="item-card card h-100 text-decoration-none">
      <div className="card-body d-flex align-items-center justify-content-center">
        <h5 className="card-title mb-0 text-capitalize">{item.name}</h5>
      </div>
    </Link>
  );
}
