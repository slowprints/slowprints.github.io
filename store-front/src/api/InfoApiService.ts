import { apiClient } from "./ApiClient";

// mirrors com.spring.store.info.InfoResource.StoreInfo: texts set in the backend's application.properties
// (app.info.*), the same ones the order confirmation email uses
export type StoreInfo = {
  nextSteps: string;
  payment: string; // followed by paymentEmail
  paymentEmail: string;
  mixedColors: string | null; // note on the reduced discount for a mixture of colors
  mixedColorsReductionPercent: number; // 50: a mixture of colors gets half the quantity discount
};

export const retrieveStoreInfo = () => apiClient.get<StoreInfo>("/info");
