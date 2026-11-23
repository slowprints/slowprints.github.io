import { createContext, useContext, useState, type ReactNode } from "react";
import { setApiCredentials, type Credentials } from "../../api/ApiClient";
import { checkLogin } from "../../api/AuthApiService";

/* ---------- Types ---------- */

type LoginResult = { ok: true } | { ok: false; message: string };

type AuthContextType = {
  adminUsername: string | null; // null when not logged in as admin
  isAdmin: boolean;
  login: (credentials: Credentials) => Promise<LoginResult>;
  logout: () => void;
};

/* ---------- Context ---------- */

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const useAuth = (): AuthContextType => {
  const context = useContext(AuthContext);
  if (!context) throw new Error("useAuth must be used within an AuthProvider");
  return context;
};

/* ---------- Provider ---------- */

// Admin login only. The password is kept in memory (never saved to the browser),
// so refreshing the page logs the admin out.
export default function AuthProvider({ children }: { children: ReactNode }) {
  const [adminUsername, setAdminUsername] = useState<string | null>(null);

  async function login(credentials: Credentials): Promise<LoginResult> {
    try {
      const response = await checkLogin(credentials);
      if (!response.data.roles.includes("ROLE_USER")) {
        return { ok: false, message: "That account isn't an admin account." };
      }
      setApiCredentials(credentials); // every request from now on is sent as the admin
      setAdminUsername(response.data.username);
      return { ok: true };
    } catch (err: unknown) {
      const status = (err as { response?: { status?: number } })?.response?.status;
      return {
        ok: false,
        message: status === 401 ? "Wrong username or password." : "Could not reach the server. Please try again.",
      };
    }
  }

  function logout() {
    setApiCredentials(null); // back to browsing as guest
    setAdminUsername(null);
  }

  return (
    <AuthContext.Provider value={{ adminUsername, isAdmin: adminUsername !== null, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}
