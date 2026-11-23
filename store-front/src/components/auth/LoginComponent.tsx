import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { lookupOrder } from "../../api/OrderApiService";
import { useAuth } from "./AuthContext";

// Two ways in: customers find an order with email + order number; the admin logs in
export default function LoginComponent() {
  const navigate = useNavigate();
  const { isAdmin, adminUsername, login } = useAuth();

  // customer: find my order
  const [email, setEmail] = useState("");
  const [orderNumber, setOrderNumber] = useState("");
  const [lookupError, setLookupError] = useState<string | null>(null);
  const [lookingUp, setLookingUp] = useState(false);

  // admin login
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [loginError, setLoginError] = useState<string | null>(null);
  const [loggingIn, setLoggingIn] = useState(false);

  function handleLookup(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const orderId = Number.parseInt(orderNumber.replace("#", ""), 10);
    if (!Number.isInteger(orderId) || orderId < 1) {
      setLookupError("Enter the order number from your confirmation, e.g. 12.");
      return;
    }
    setLookingUp(true);
    setLookupError(null);
    lookupOrder(email.trim(), orderId)
      .then((response) => navigate("/my-order", { state: { order: response.data } }))
      .catch((err) => {
        console.log(err);
        setLookupError(err?.response?.data?.message ?? "Could not look up your order. Please try again.");
      })
      .finally(() => setLookingUp(false));
  }

  async function handleLogin(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setLoggingIn(true);
    setLoginError(null);
    const result = await login({ username: username.trim(), password });
    setLoggingIn(false);
    if (result.ok) {
      navigate("/admin/orders");
    } else {
      setLoginError(result.message);
      setPassword("");
    }
  }

  return (
    <div className="container py-4">
      <h1 className="mb-4">Log in</h1>
      <div className="row g-4">
        {/* Customers */}
        <div className="col-md-6">
          <div className="card h-100">
            <div className="card-body">
              <h2 className="h5">Find your order</h2>
              <p className="text-muted small">Use the email you checked out with and your order number.</p>
              <form onSubmit={handleLookup} noValidate>
                <div className="mb-3">
                  <label htmlFor="lookupEmail" className="form-label">Email</label>
                  <input id="lookupEmail" type="email" className="form-control" required autoComplete="email"
                    value={email} onChange={(e) => setEmail(e.target.value)} />
                </div>
                <div className="mb-3">
                  <label htmlFor="orderNumber" className="form-label">Order number</label>
                  <input id="orderNumber" className="form-control" required inputMode="numeric" placeholder="e.g. 12"
                    value={orderNumber} onChange={(e) => setOrderNumber(e.target.value)} />
                </div>
                {lookupError && <div className="alert alert-danger py-2" role="alert">{lookupError}</div>}
                <button type="submit" className="btn btn-primary" disabled={lookingUp || !email.trim() || !orderNumber.trim()}>
                  {lookingUp ? "Looking up..." : "Find order"}
                </button>
              </form>
            </div>
          </div>
        </div>

        {/* Admin */}
        <div className="col-md-6">
          <div className="card h-100">
            <div className="card-body">
              <h2 className="h5">Admin login</h2>
              {isAdmin ? (
                <>
                  <p>You're logged in as <strong>{adminUsername}</strong>.</p>
                  <Link to="/admin/orders" className="btn btn-dark">Go to orders</Link>
                </>
              ) : (
                <form onSubmit={handleLogin}>
                  <div className="mb-3">
                    <label htmlFor="username" className="form-label">Username</label>
                    <input id="username" className="form-control" required autoComplete="username"
                      value={username} onChange={(e) => setUsername(e.target.value)} />
                  </div>
                  <div className="mb-3">
                    <label htmlFor="password" className="form-label">Password</label>
                    <input id="password" type="password" className="form-control" required autoComplete="current-password"
                      value={password} onChange={(e) => setPassword(e.target.value)} />
                  </div>
                  {loginError && <div className="alert alert-danger py-2" role="alert">{loginError}</div>}
                  <button type="submit" className="btn btn-dark" disabled={loggingIn || !username.trim() || !password}>
                    {loggingIn ? "Logging in..." : "Log in"}
                  </button>
                </form>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
