import { apiClient } from "./ApiClient";

// mirrors com.spring.store.discount.DiscountRule
export type DiscountRule = {
  id: number;
  price: number; // which unit price the rule applies to (not an amount off)
  minQuantity: number; // combined quantity of all cart lines at that price needed to qualify
  discountPercent: number; // e.g. 10 = 10% off
  active: boolean;
};

export const retrieveAllDiscountRules = () => apiClient.get<DiscountRule[]>("/discountrules");
