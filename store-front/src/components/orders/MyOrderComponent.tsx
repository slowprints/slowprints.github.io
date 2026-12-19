import { Link, useLocation } from "react-router-dom";
import type { OrderDetails } from "../../api/OrderApiService";
import OrderLinesTable from "./OrderLinesTable";

// a customer's order, found on the Log in page with email + order number
export default function MyOrderComponent() {
  const order = (useLocation().state as { order?: OrderDetails } | null)?.order;

  // opened directly (no lookup result to show)
  if (!order) {
    return (
      <div className="container py-4">
        <p>Look up your order with your email and order number first.</p>
        <Link to="/login" className="btn btn-outline-dark">Find your order</Link>
      </div>
    );
  }

  const name = [order.customer.firstName, order.customer.lastName].filter(Boolean).join(" ");

  return (
    <div className="container py-4">
      <h1 className="mb-1">Order #{order.orderId}</h1>
      <p className="text-muted">
        {name && `${name} · `}{order.customer.email} · {order.processed ? "Processed" : "Received, not yet processed"}
      </p>
      {order.streetAddress && (
        <p><span className="fw-semibold">Delivery address:</span> {order.streetAddress}</p>
      )}
      {order.description && (
        <p className="order-description"><span className="fw-semibold">Your note:</span> {order.description}</p>
      )}
      <OrderLinesTable order={order} />
      <Link to="/login" className="btn btn-outline-dark mt-4">Look up another order</Link>
    </div>
  );
}
