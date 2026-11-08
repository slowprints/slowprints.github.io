import { useEffect, useState } from "react";
import { retrieveAllItems } from "../../api/ItemApiService";
import ItemCard from "./ItemCard";
import type { Item } from "./types";
import "./items.css";

// Items page: every item as a card
export default function ItemsComponent() {
  const [items, setItems] = useState<Item[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    retrieveAllItems()
      .then((response) => setItems(response.data))
      .catch((err) => {
        console.log(err);
        setError("Could not load items. Is the backend running on port 8080?");
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="container py-4">Loading...</div>;
  if (error) return <div className="container py-4 alert alert-danger">{error}</div>;

  return (
    <div className="container py-4">
      <h1 className="mb-4">Items</h1>
      {items.length === 0 ? (
        <p>No items yet.</p>
      ) : (
        <div className="row row-cols-2 row-cols-md-3 row-cols-lg-4 g-3">
          {items.map((item) => (
            <div className="col" key={item.id}>
              <ItemCard item={item} />
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
