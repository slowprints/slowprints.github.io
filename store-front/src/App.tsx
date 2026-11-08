import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import HeaderComponent from "./components/HeaderComponent";
import CartProvider from "./components/cart/CartContext";
import CartComponent from "./components/cart/CartComponent";
import DiscountRulesProvider from "./components/discount/DiscountRulesContext";
import ItemsComponent from "./components/items/ItemsComponent";
import ItemDetailComponent from "./components/items/ItemDetailComponent";

export default function App() {
  return (
    <DiscountRulesProvider>
      <CartProvider>
        <BrowserRouter>
          <HeaderComponent />
          <Routes>
            <Route path="/" element={<Navigate to="/items" replace />} />
            <Route path="/items" element={<ItemsComponent />} />
            <Route path="/items/:id" element={<ItemDetailComponent />} />
            <Route path="/cart" element={<CartComponent />} />
            <Route path="*" element={<div className="container py-4">Page not found.</div>} />
          </Routes>
        </BrowserRouter>
      </CartProvider>
    </DiscountRulesProvider>
  );
}
