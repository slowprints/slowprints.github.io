import axios, { type AxiosInstance } from "axios";

// Spring Boot backend in ../store (run: ./mvnw spring-boot:run)
export const apiClient: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? "http://localhost:8080",
  // TODO: replace with a real login. For now, browse as the backend's built-in
  // read-only "guest" user (see SecurityConfig.userDetailsService).
  auth: { username: "guest", password: "guest" },
});
