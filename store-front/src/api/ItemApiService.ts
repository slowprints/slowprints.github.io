import { apiClient } from "./ApiClient";
import type { Item, ItemLine, ItemPhoto } from "../components/items/types";

/* ---------- Item API Service ---------- */

export const retrieveAllItems = () => apiClient.get<Item[]>("/item");

// backend returns an empty body (not 404) when the id doesn't exist
export const retrieveItem = (id: number) =>
  apiClient.get<Item | "" | null>(`/item/${id}`);

// every size/price of every item (used for prices on the Items page)
export const retrieveAllItemLines = () => apiClient.get<ItemLine[]>("/itemline");

// all sizes/prices for one item
export const retrieveItemLines = (itemId: number) =>
  apiClient.get<ItemLine[]>(`/itemline/item/${itemId}`);

// every photo of every item, in display order (main photo first per item)
export const retrieveAllItemPhotos = () => apiClient.get<ItemPhoto[]>("/itemphoto");

// one item's photos, in display order
export const retrieveItemPhotos = (itemId: number) =>
  apiClient.get<ItemPhoto[]>(`/itemphoto/item/${itemId}`);
