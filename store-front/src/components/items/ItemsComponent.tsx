import { useEffect, useState } from "react";
import { retrieveAllItemLines, retrieveAllItemPhotos, retrieveAllItems } from "../../api/ItemApiService";
import ItemCard from "./ItemCard";
import type { Item, ItemLine, ItemPhoto } from "./types";
import "./items.css";

// Items page: every item as a card, with its price
export default function ItemsComponent() {
  const [items, setItems] = useState<Item[]>([]);
  const [linesByItem, setLinesByItem] = useState<Map<number, ItemLine[]>>(new Map());
  const [mainPhotoByItem, setMainPhotoByItem] = useState<Map<number, ItemPhoto>>(new Map());
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    // one request each for items, every size/price, and every photo; grouped by item
    Promise.all([retrieveAllItems(), retrieveAllItemLines(), retrieveAllItemPhotos()])
      .then(([itemsResponse, linesResponse, photosResponse]) => {
        const grouped = new Map<number, ItemLine[]>();
        for (const line of linesResponse.data) {
          grouped.set(line.itemId, [...(grouped.get(line.itemId) ?? []), line]);
        }
        // photos arrive in display order, so the first one seen per item is its main photo
        const mainPhotos = new Map<number, ItemPhoto>();
        for (const photo of photosResponse.data) {
          if (!mainPhotos.has(photo.itemId)) mainPhotos.set(photo.itemId, photo);
        }
        setItems(itemsResponse.data);
        setLinesByItem(grouped);
        setMainPhotoByItem(mainPhotos);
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
              <ItemCard item={item} lines={linesByItem.get(item.id) ?? []} photo={mainPhotoByItem.get(item.id) ?? null} />
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
