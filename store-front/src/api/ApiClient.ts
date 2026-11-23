import axios, { type AxiosInstance } from "axios";

export type Credentials = { username: string; password: string };

// shoppers browse as the backend's built-in read-only "guest" user (see SecurityConfig.userDetailsService)
export const GUEST_CREDENTIALS: Credentials = { username: "guest", password: "guest" };

// Spring Boot backend in ../store (run: ./mvnw spring-boot:run)
export const apiClient: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? "http://localhost:8080",
  auth: GUEST_CREDENTIALS,
});

// after admin login every request is sent as the admin; on logout, back to guest
export function setApiCredentials(credentials: Credentials | null) {
  apiClient.defaults.auth = credentials ?? GUEST_CREDENTIALS;
}
