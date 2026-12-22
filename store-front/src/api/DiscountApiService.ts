import { apiClient } from "./ApiClient";

// mirrors com.spring.store.discount.DiscountRule
export type DiscountRule = {
  id: number;
  price: number | null; // price rules: which unit price the rule applies to (not an amount off); null for universal rules
  minQuantity: number; // quantity needed: of all cart lines at that price, or of the whole cart for universal rules
  discountPercent: number; // e.g. 10 = 10% off
  active: boolean;
  applyAll: boolean; // universal rule: counts every item and discounts every line; switches price rules off
};

export const retrieveAllDiscountRules = () => apiClient.get<DiscountRule[]>("/discountrules");
