import { startTransition } from "react";
import { Link, NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "./auth/AuthContext";
import { useCart } from "./cart/CartContext";
import { siteUrl } from "../utils/siteUrl";

export default function HeaderComponent() {
  const { lineCount } = useCart();
  const { isAdmin, adminUsername, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    navigate("/items");
    // React Router applies navigation as a transition; log out in the same transition so both land
    // together. Otherwise the admin page briefly sees "not admin" and redirects to /login instead.
    startTransition(() => logout());
  }

  return (
    <header className="site-header navbar navbar-expand bg-body-tertiary border-bottom sticky-top">
      <div className="container">
        <Link className="navbar-brand py-0" to="/items">
          <img src={siteUrl("/logo.png")} alt="Slow Prints" className="site-logo" />
        </Link>
        <nav className="navbar-nav">
          <NavLink to="/gallery" className="nav-link">
            Gallery
          </NavLink>
        </nav>

        {/* top right: contact, login (or admin links), then cart */}
        <div className="d-flex align-items-center gap-2 ms-auto">
          {/* phones show just the envelope, to keep the header on one line */}
          <NavLink to="/contact" className="btn btn-outline-secondary d-inline-flex align-items-center" aria-label="Contact">
            <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor" aria-hidden="true" className="d-sm-none">
              <path d="M0 4a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H2a2 2 0 0 1-2-2zm2-1a1 1 0 0 0-1 1v.217l7 4.2 7-4.2V4a1 1 0 0 0-1-1zm13 2.383-4.708 2.825L15 11.105zm-.034 6.876-5.64-3.471L8 9.583l-1.326-.795-5.64 3.47A1 1 0 0 0 2 13h12a1 1 0 0 0 .966-.741M1 11.105l4.708-2.897L1 5.383z" />
            </svg>
            <span className="d-none d-sm-inline">Contact</span>
          </NavLink>
          {isAdmin ? (
            <>
              <NavLink to="/admin/orders" className="btn btn-dark">
                Orders
              </NavLink>
              <button type="button" className="btn btn-outline-secondary" onClick={handleLogout}
                title={`Logged in as ${adminUsername}`}>
                Log out
              </button>
            </>
          ) : (
            <NavLink to="/login" className="btn btn-outline-secondary">
              Log in
            </NavLink>
          )}

          {/* cart with number of lines in it */}
          <NavLink
            to="/cart"
            className="btn btn-outline-dark position-relative"
            aria-label={`Cart, ${lineCount} item${lineCount === 1 ? "" : "s"}`}
          >
            <svg width="18" height="18" viewBox="0 0 16 16" fill="currentColor" aria-hidden="true" className="me-1">
              <path d="M0 1.5A.5.5 0 0 1 .5 1H2a.5.5 0 0 1 .485.379L2.89 3H14.5a.5.5 0 0 1 .491.592l-1.5 8A.5.5 0 0 1 13 12H4a.5.5 0 0 1-.491-.408L2.01 3.607 1.61 2H.5a.5.5 0 0 1-.5-.5M3.102 4l1.313 7h8.17l1.313-7zM5 12a2 2 0 1 0 0 4 2 2 0 0 0 0-4m7 0a2 2 0 1 0 0 4 2 2 0 0 0 0-4m-7 1a1 1 0 1 1 0 2 1 1 0 0 1 0-2m7 0a1 1 0 1 1 0 2 1 1 0 0 1 0-2" />
            </svg>
            Cart
            {lineCount > 0 && (
              <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                {lineCount}
              </span>
            )}
          </NavLink>
        </div>
      </div>
    </header>
  );
}
