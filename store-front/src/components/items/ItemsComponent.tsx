import { useEffect, useState } from "react";
import { retrieveAllItemLines, retrieveAllItems } from "../../api/ItemApiService";
import ItemCard from "./ItemCard";
import type { Item, ItemLine } from "./types";
import "./items.css";

// Items page: every item as a card, with its price
export default function ItemsComponent() {
  const [items, setItems] = useState<Item[]>([]);
  const [linesByItem, setLinesByItem] = useState<Map<number, ItemLine[]>>(new Map());
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    // one request for items + one for every size/price, grouped by item
    Promise.all([retrieveAllItems(), retrieveAllItemLines()])
      .then(([itemsResponse, linesResponse]) => {
        const grouped = new Map<number, ItemLine[]>();
        for (const line of linesResponse.data) {
          grouped.set(line.itemId, [...(grouped.get(line.itemId) ?? []), line]);
        }
        setItems(itemsResponse.data);
        setLinesByItem(grouped);
      })
      .catch((err) => {
        console.log(err);
        setError("Could not load items. Is the backend running on port 8080?");
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="container py-4">Loading...</div>;
  if (error) return <div className="container py-4"><div className="alert alert-danger">{error}</div></div>;

  return (
    <div className="container py-4">
      <h1 className="mb-4">Items</h1>
      {items.length === 0 ? (
        <p>No items yet.</p>
      ) : (
        <div className="row row-cols-2 row-cols-md-3 row-cols-lg-4 g-3">
          {items.map((item) => (
            <div className="col" key={item.id}>
              <ItemCard item={item} lines={linesByItem.get(item.id) ?? []} />
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
