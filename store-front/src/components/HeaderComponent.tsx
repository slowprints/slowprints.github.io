import { Link, NavLink } from "react-router-dom";
import { useCart } from "./cart/CartContext";

export default function HeaderComponent() {
  const { lineCount } = useCart();

  return (
    <header className="navbar navbar-expand bg-body-tertiary border-bottom sticky-top">
      <div className="container">
        <Link className="navbar-brand fw-semibold" to="/items">
          Store
        </Link>

        {/* top right: cart with number of lines in it */}
        <NavLink
          to="/cart"
          className="btn btn-outline-dark position-relative ms-auto"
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
    </header>
  );
}
