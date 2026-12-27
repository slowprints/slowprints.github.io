import { useEffect, useState } from "react";
import { retrieveAllItemLines, retrieveAllItemPhotos, retrieveAllItems } from "../../api/ItemApiService";
import ItemCard from "./ItemCard";
import type { Item, ItemLine, ItemPhoto } from "./types";
import "./items.css";

// Items page: every item as a card, with its price
export default function ItemsComponent() {
  const [items, setItems] = useState<Item[]>([]);
  const [linesByItem, setLinesByItem] = useState<Map<number, ItemLine[]>>(new Map());
  const [photosByItem, setPhotosByItem] = useState<Map<number, ItemPhoto[]>>(new Map());
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [slow, setSlow] = useState(false); // still loading after a few seconds

  // the free backend host sleeps when idle; after 4s, explain the wait instead of a bare "Loading..."
  useEffect(() => {
    if (!loading) return;
    const timer = setTimeout(() => setSlow(true), 4000);
    return () => clearTimeout(timer);
  }, [loading]);

  useEffect(() => {
    // one request each for items, every size/price, and every photo; grouped by item
    Promise.all([retrieveAllItems(), retrieveAllItemLines(), retrieveAllItemPhotos()])
      .then(([itemsResponse, linesResponse, photosResponse]) => {
        const grouped = new Map<number, ItemLine[]>();
        for (const line of linesResponse.data) {
          grouped.set(line.itemId, [...(grouped.get(line.itemId) ?? []), line]);
        }
        // photos arrive in display order (sort_order), so each item's list starts with its main photo
        const photos = new Map<number, ItemPhoto[]>();
        for (const photo of photosResponse.data) {
          photos.set(photo.itemId, [...(photos.get(photo.itemId) ?? []), photo]);
        }
        setItems(itemsResponse.data);
        setLinesByItem(grouped);
        setPhotosByItem(photos);
      })
      .catch((err) => {
        console.log(err);
        setError("Could not load items. Please refresh the page in a minute.");
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div className="container py-4" role="status">
        <div className="d-flex align-items-center gap-2">
          <span className="spinner-border spinner-border-sm" aria-hidden="true" />
          <span>Loading items...</span>
        </div>
        {slow && (
          <p className="text-muted mt-2 mb-0">
            Waking up the store server. The first visit after a quiet period can take up to a minute.
          </p>
        )}
      </div>
    );
  }
  if (error) return <div className="container py-4"><div className="alert alert-danger">{error}</div></div>;

  return (
    <div className="container py-4">
      <h1 className="mb-4">Items for sale</h1>
      {items.length === 0 ? (
        <p>No items yet.</p>
      ) : (
        <div className="row row-cols-2 row-cols-md-3 row-cols-lg-4 g-3">
          {items.map((item) => (
            <div className="col" key={item.id}>
              <ItemCard item={item} lines={linesByItem.get(item.id) ?? []} photos={photosByItem.get(item.id) ?? []} />
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
