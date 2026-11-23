import { apiClient, type Credentials } from "./ApiClient";

// mirrors com.spring.store.auth.AuthResource.Me
export type Me = {
  username: string;
  roles: string[]; // e.g. ["ROLE_USER"] for the admin, ["ROLE_GUEST"] for guest
};

// checks a username/password without changing who the app is logged in as (401 if wrong)
export const checkLogin = (credentials: Credentials) =>
  apiClient.get<Me>("/auth/me", { auth: credentials });
