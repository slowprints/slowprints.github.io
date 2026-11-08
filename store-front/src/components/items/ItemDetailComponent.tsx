import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { retrieveItem, retrieveItemLines } from "../../api/ItemApiService";
import type { Item, ItemLine } from "./types";

const formatPrice = (price: number) => `$${price.toFixed(2)}`;

// Child page of Items: base info for one item (name + price per size)
export default function ItemDetailComponent() {
  const { id } = useParams<{ id: string }>();

  const [item, setItem] = useState<Item | null>(null);
  const [lines, setLines] = useState<ItemLine[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    setLoading(true);
    setError(null);

    Promise.all([retrieveItem(Number(id)), retrieveItemLines(Number(id))])
      .then(([itemResponse, linesResponse]) => {
        if (!itemResponse.data) {
          setError(`Item ${id} not found.`);
          return;
        }
        setItem(itemResponse.data);
        setLines([...linesResponse.data].sort((a, b) => a.size - b.size));
      })
      .catch((err) => {
        console.log(err);
        setError("Could not load this item.");
      })
      .finally(() => setLoading(false));
  }, [id]);

  return (
    <div className="container py-4">
      <Link to="/items" className="d-inline-block mb-3">
        &larr; All items
      </Link>

      {loading && <div>Loading...</div>}
      {!loading && error && <div className="alert alert-danger">{error}</div>}

      {!loading && !error && item && (
        <>
          <h1 className="text-capitalize">{item.name}</h1>

          {lines.length === 0 && <p className="text-muted">No price set yet.</p>}

          {lines.length === 1 && (
            <p className="fs-4">{formatPrice(lines[0].price)}</p>
          )}

          {lines.length > 1 && (
            <table className="table w-auto">
              <thead>
                <tr>
                  <th>Size</th>
                  <th>Price</th>
                </tr>
              </thead>
              <tbody>
                {lines.map((line) => (
                  <tr key={line.itemLineId}>
                    <td>{line.size}</td>
                    <td>{formatPrice(line.price)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </>
      )}
    </div>
  );
}
