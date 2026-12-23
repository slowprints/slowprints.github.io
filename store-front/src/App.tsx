import type { ReactNode } from "react";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import HeaderComponent from "./components/HeaderComponent";
import AdminOrdersComponent from "./components/admin/AdminOrdersComponent";
import AuthProvider, { useAuth } from "./components/auth/AuthContext";
import LoginComponent from "./components/auth/LoginComponent";
import CartProvider from "./components/cart/CartContext";
import CartComponent from "./components/cart/CartComponent";
import InfoComponent from "./components/info/InfoComponent";
import GalleryComponent from "./components/gallery/GalleryComponent";
import DiscountRulesProvider from "./components/discount/DiscountRulesContext";
import ItemsComponent from "./components/items/ItemsComponent";
import ItemDetailComponent from "./components/items/ItemDetailComponent";
import MyOrderComponent from "./components/orders/MyOrderComponent";
import { routerBasename } from "./utils/siteUrl";

// admin-only pages: anyone else is sent to the login page
// (the backend also rejects non-admin requests, so this is for convenience, not security)
function AdminRoute({ children }: { children: ReactNode }) {
  const { isAdmin } = useAuth();
  return isAdmin ? children : <Navigate to="/login" replace />;
}

export default function App() {
  return (
    <AuthProvider>
      <DiscountRulesProvider>
        <CartProvider>
          <BrowserRouter basename={routerBasename}>
            <HeaderComponent />
            <Routes>
              <Route path="/" element={<Navigate to="/items" replace />} />
              <Route path="/items" element={<ItemsComponent />} />
              <Route path="/items/:id" element={<ItemDetailComponent />} />
              <Route path="/cart" element={<CartComponent />} />
              <Route path="/login" element={<LoginComponent />} />
              <Route path="/gallery" element={<GalleryComponent />} />
              <Route path="/info" element={<InfoComponent />} />
              {/* old address of the Info page */}
              <Route path="/contact" element={<Navigate to="/info" replace />} />
              <Route path="/my-order"element={<MyOrderComponent />} />
              <Route path="/admin/orders" element={<AdminRoute><AdminOrdersComponent /></AdminRoute>} />
              <Route path="*" element={<div className="container py-4">Page not found.</div>} />
            </Routes>
          </BrowserRouter>
        </CartProvider>
      </DiscountRulesProvider>
    </AuthProvider>
  );
}
