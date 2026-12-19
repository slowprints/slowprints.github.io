import { apiClient } from "./ApiClient";
import type { Color } from "../components/items/types";

/* ---------- Color API Service ---------- */

// mirrors com.spring.store.colors.StockColorResource.ColorOptions
export type ColorOptions = {
  perItem: boolean; // true: each item's own colors (Item.colors); false: the shared in-stock colors below
  available: Color[]; // in-stock colors from the "colors" table, in display order
};

export const retrieveColorOptions = () => apiClient.get<ColorOptions>("/colors");
