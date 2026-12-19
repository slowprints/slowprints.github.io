import { Fragment, useEffect, useState } from "react";
import {
  retrieveAdminOrder,
  retrieveAdminOrders,
  type OrderDetails,
  type OrderSummary,
} from "../../api/OrderApiService";
import OrderLinesTable from "../orders/OrderLinesTable";
import { formatPrice } from "../../utils/money";
import "./admin.css";

type DetailState = { status: "loading" } | { status: "error" } | { status: "loaded"; order: OrderDetails };

// Admin page: every order; click a row to show its order item lines underneath
export default function AdminOrdersComponent() {
  const [orders, setOrders] = useState<OrderSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [expandedId, setExpandedId] = useState<number | null>(null);
  const [details, setDetails] = useState<Record<number, DetailState>>({}); // fetched once per order

  useEffect(() => {
    retrieveAdminOrders()
      .then((response) => setOrders(response.data))
      .catch((err) => {
        console.log(err);
        setError("Could not load orders.");
      })
      .finally(() => setLoading(false));
  }, []);

  function toggle(orderId: number) {
    if (expandedId === orderId) {
      setExpandedId(null);
      return;
    }
    setExpandedId(orderId);
    if (details[orderId]?.status === "loaded" || details[orderId]?.status === "loading") return;

    setDetails((d) => ({ ...d, [orderId]: { status: "loading" } }));
    retrieveAdminOrder(orderId)
      .then((response) => setDetails((d) => ({ ...d, [orderId]: { status: "loaded", order: response.data } })))
      .catch((err) => {
        console.log(err);
        setDetails((d) => ({ ...d, [orderId]: { status: "error" } }));
      });
  }

  if (loading) return <div className="container py-4">Loading...</div>;
  if (error) return <div className="container py-4"><div className="alert alert-danger">{error}</div></div>;

  return (
    <div className="container py-4">
      <h1 className="mb-3">Orders</h1>
      {orders.length === 0 ? (
        <p>No orders yet.</p>
      ) : (
        <div className="table-responsive">
          <table className="table align-middle admin-orders">
            <thead>
              <tr>
                <th scope="col">Order #</th>
                <th scope="col">Email</th>
                <th scope="col" className="text-end">Total</th>
              </tr>
            </thead>
            <tbody>
              {orders.map((order) => {
                const expanded = expandedId === order.orderId;
                const detail = details[order.orderId];
                return (
                  <Fragment key={order.orderId}>
                    <tr className={`order-row${expanded ? " table-active" : ""}`} onClick={() => toggle(order.orderId)}>
                      <td>
                        <button
                          type="button"
                          className="btn btn-link p-0 text-decoration-none order-toggle"
                          aria-expanded={expanded}
                          aria-controls={`order-lines-${order.orderId}`}
                          onClick={(e) => {
                            e.stopPropagation(); // the row's onClick would toggle it a second time
                            toggle(order.orderId);
                          }}
                        >
                          <span className="chevron" aria-hidden="true">{expanded ? "▾" : "▸"}</span>
                          #{order.orderId}
                        </button>
                      </td>
                      <td>{order.email ?? <span className="text-muted">unknown customer</span>}</td>
                      <td className="text-end">{formatPrice(order.grandTotal)}</td>
                    </tr>
                    {expanded && (
                      <tr id={`order-lines-${order.orderId}`} className="order-lines-row">
                        <td colSpan={3}>
                          {detail?.status === "loading" && <span className="text-muted">Loading items...</span>}
                          {detail?.status === "error" && <span className="text-danger">Could not load this order.</span>}
                          {detail?.status === "loaded" && (
                            <>
                              <p className="mb-2 small">
                                <span className="fw-semibold">Deliver to:</span>{" "}
                                {[detail.order.customer.firstName, detail.order.customer.lastName].filter(Boolean).join(" ")}
                                {detail.order.streetAddress ? ` · ${detail.order.streetAddress}` : " · no address on file"}
                              </p>
                              {detail.order.description && (
                                <p className="mb-2 small order-description">
                                  <span className="fw-semibold">Customer note:</span> {detail.order.description}
                                </p>
                              )}
                              <OrderLinesTable order={detail.order} />
                            </>
                          )}
                        </td>
                      </tr>
                    )}
                  </Fragment>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
