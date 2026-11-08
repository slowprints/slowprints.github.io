import { createContext, useContext, useEffect, useState, type ReactNode } from "react";
import type { Color } from "../items/types";

/* ---------- Types ---------- */

// one row in the cart; becomes an order_items_line when the cart is submitted
export type CartLine = {
  itemLineId: number;
  itemId: number;
  itemName: string;
  sizeLabel: string | null; // e.g. "Size 2"; null when the item only comes in one size
  unitPrice: number;
  quantity: number;
  color: Color;
};

type CartContextType = {
  lines: CartLine[];
  lineCount: number; // number of lines, not total quantity: 3 bookmarks + 2 cups = 2 (header badge)
  addToCart: (line: CartLine) => void;
  updateQuantity: (itemLineId: number, color: Color, quantity: number) => void;
  removeLine: (itemLineId: number, color: Color) => void;
  clearCart: () => void;
};

/* ---------- Storage ---------- */

// the cart lives in the browser until checkout, so it survives page refreshes
const STORAGE_KEY = "store.cart";

function loadCart(): CartLine[] {
  try {
    const parsed = JSON.parse(localStorage.getItem(STORAGE_KEY) ?? "[]");
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

function saveCart(lines: CartLine[]) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(lines));
  } catch {
    // storage blocked (e.g. private mode): the cart still works for this visit
  }
}

const sameLine = (line: CartLine, itemLineId: number, color: Color) =>
  line.itemLineId === itemLineId && line.color === color;

/* ---------- Context ---------- */

const CartContext = createContext<CartContextType | undefined>(undefined);

export const useCart = (): CartContextType => {
  const context = useContext(CartContext);
  if (!context) throw new Error("useCart must be used within a CartProvider");
  return context;
};

/* ---------- Provider ---------- */

export default function CartProvider({ children }: { children: ReactNode }) {
  const [lines, setLines] = useState<CartLine[]>(loadCart);

  useEffect(() => saveCart(lines), [lines]);

  // same size + same color already in the cart -> just add to its quantity
  function addToCart(newLine: CartLine) {
    setLines((current) => {
      const existing = current.find((l) => sameLine(l, newLine.itemLineId, newLine.color));
      if (!existing) return [...current, newLine];
      return current.map((l) =>
        l === existing ? { ...l, quantity: l.quantity + newLine.quantity } : l
      );
    });
  }

  function updateQuantity(itemLineId: number, color: Color, quantity: number) {
    setLines((current) =>
      current.map((l) => (sameLine(l, itemLineId, color) ? { ...l, quantity } : l))
    );
  }

  function removeLine(itemLineId: number, color: Color) {
    setLines((current) => current.filter((l) => !sameLine(l, itemLineId, color)));
  }

  function clearCart() {
    setLines([]);
  }

  const lineCount = lines.length;

  return (
    <CartContext.Provider
      value={{ lines, lineCount, addToCart, updateQuantity, removeLine, clearCart }}
    >
      {children}
    </CartContext.Provider>
  );
}
