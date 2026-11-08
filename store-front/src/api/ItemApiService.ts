import { apiClient } from "./ApiClient";
import type { Item, ItemLine } from "../components/items/types";

/* ---------- Item API Service ---------- */

export const retrieveAllItems = () => apiClient.get<Item[]>("/item");

// backend returns an empty body (not 404) when the id doesn't exist
export const retrieveItem = (id: number) =>
  apiClient.get<Item | "" | null>(`/item/${id}`);

// all sizes/prices for one item
export const retrieveItemLines = (itemId: number) =>
  apiClient.get<ItemLine[]>(`/itemline/item/${itemId}`);
