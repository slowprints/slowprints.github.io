import { apiClient } from "./ApiClient";

// mirrors com.spring.store.info.InfoResource.StoreInfo: texts set in the backend's application.properties
// (app.info.*), the same ones the order confirmation email uses
export type StoreInfo = {
  nextSteps: string;
  payment: string; // followed by paymentEmail
  paymentEmail: string;
};

export const retrieveStoreInfo = () => apiClient.get<StoreInfo>("/info");
