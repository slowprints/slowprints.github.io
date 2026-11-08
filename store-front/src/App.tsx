import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import ItemsComponent from "./components/items/ItemsComponent";
import ItemDetailComponent from "./components/items/ItemDetailComponent";

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/items" replace />} />
        <Route path="/items" element={<ItemsComponent />} />
        <Route path="/items/:id" element={<ItemDetailComponent />} />
        <Route path="*" element={<div className="container py-4">Page not found.</div>} />
      </Routes>
    </BrowserRouter>
  );
}
