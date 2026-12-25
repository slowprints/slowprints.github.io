import { apiClient } from "./ApiClient";
import type { Color } from "../components/items/types";

/* ---------- Checkout API Service ---------- */

// mirrors com.spring.store.checkout.CheckoutRequest
export type CheckoutRequest = {
  firstName: string;
  lastName: string;
  streetAddress: string; // delivery address
  email: string;
  description: string | null; // optional note from the customer
  lines: {
    itemLineId: number;
    quantity: number;
    color: Color | null; // the only colour, or the base colour of a dual-colour item; null for no-colour items
    topColor: Color | null; // dual-colour items only
    customText: string | null; // the customer's description; custom items only
    set: boolean; // ordered as a set; items that offer sets only
    setText: string | null; // what the set should include
  }[];
};

// mirrors com.spring.store.checkout.CheckoutResponse (totals include quantity discounts)
export type CheckoutResponse = {
  orderId: number;
  customerId: number;
  orderSubtotal: number;
  totalDiscount: number;
  grandTotal: number;
  confirmationEmail: boolean; // true when a confirmation email will be sent
};

// creates (or reuses, by email) the customer, then the order and its order item lines
export const submitCheckout = (request: CheckoutRequest) =>
  apiClient.post<CheckoutResponse>("/checkout", request);
