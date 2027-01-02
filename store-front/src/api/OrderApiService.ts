import { apiClient } from "./ApiClient";
import type { Color } from "../components/items/types";

/* ---------- Types (mirror com.spring.store.orderview) ---------- */

export type OrderDetailsLine = {
  orderItemsLineId: number;
  itemLineId: number;
  itemId: number | null;
  itemName: string;
  size: number | null;
  multipleSizes: boolean; // show "Size N" only when the item comes in several sizes
  quantity: number;
  colors: Color[]; // one per colour layer, bottom layer first; empty for items without a colour
  customText: string | null; // the customer's description of a custom item
  customFont: string | null;
  set: boolean; // ordered as a set
  setText: string | null; // what the set should include
  unitPrice: number;
  lineSubtotal: number;
  discountPercent: number;
  discountAmount: number;
  lineTotal: number;
};

export type OrderDetails = {
  orderId: number;
  processed: boolean;
  customer: { firstName: string | null; lastName: string | null; email: string | null };
  streetAddress: string | null; // delivery address (null for orders placed before addresses existed)
  description: string | null; // the customer's note from checkout
  lines: OrderDetailsLine[];
  orderSubtotal: number;
  totalDiscount: number;
  deliveryFee: number; // 0 when delivery was free
  grandTotal: number; // after quantity discounts, plus the delivery fee, plus the delivery fee
};

export type OrderSummary = {
  orderId: number;
  email: string | null;
  firstName: string | null;
  lastName: string | null;
  processed: boolean;
  lineCount: number;
  grandTotal: number; // after quantity discounts
};

/* ---------- Customer ---------- */

// email + order number -> that order (404 if they don't match)
export const lookupOrder = (email: string, orderId: number) =>
  apiClient.post<OrderDetails>("/orders/lookup", { email, orderId });

/* ---------- Admin (requires the admin login) ---------- */

export const retrieveAdminOrders = () => apiClient.get<OrderSummary[]>("/admin/orders");

export const retrieveAdminOrder = (orderId: number) =>
  apiClient.get<OrderDetails>(`/admin/orders/${orderId}`);
