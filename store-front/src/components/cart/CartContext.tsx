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
  colors: Color[]; // one per colour layer, bottom layer first; empty for items without a colour
  // optional so carts saved before these existed still load
  customText?: string | null; // the customer's description of a custom item
  set?: boolean; // ordered as a set
  setText?: string | null; // what the set should include
};

type CartContextType = {
  lines: CartLine[];
  lineCount: number; // number of lines, not total quantity: 3 bookmarks + 2 cups = 2 (header badge)
  addToCart: (line: CartLine) => void;
  updateQuantity: (key: string, quantity: number) => void;
  removeLine: (key: string) => void;
  clearCart: () => void;
};

/* ---------- Storage ---------- */

// the cart lives in the browser until checkout, so it survives page refreshes
const STORAGE_KEY = "store.cart";

// carts saved before colour layers stored { color, topColor } instead of colors
type SavedLine = CartLine & { color?: Color | null; topColor?: Color | null };

function upgradeLine({ color, topColor, ...line }: SavedLine): CartLine {
  if (Array.isArray(line.colors)) return line;
  return { ...line, colors: [color, topColor].filter((c): c is Color => !!c) };
}

function loadCart(): CartLine[] {
  try {
    const parsed = JSON.parse(localStorage.getItem(STORAGE_KEY) ?? "[]");
    return Array.isArray(parsed) ? parsed.map(upgradeLine) : [];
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

// lines with the same size, colours, description and set choice are merged; anything different is its own row
export const lineKey = (line: CartLine) =>
  JSON.stringify([
    line.itemLineId,
    line.colors, // order matters: black under white isn't white under black
    line.customText ?? null,
    !!line.set,
    line.set ? line.setText ?? null : null,
  ]);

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

  // same line already in the cart -> just add to its quantity
  function addToCart(newLine: CartLine) {
    const key = lineKey(newLine);
    setLines((current) => {
      const existing = current.find((l) => lineKey(l) === key);
      if (!existing) return [...current, newLine];
      return current.map((l) =>
        l === existing ? { ...l, quantity: l.quantity + newLine.quantity } : l
      );
    });
  }

  function updateQuantity(key: string, quantity: number) {
    setLines((current) => current.map((l) => (lineKey(l) === key ? { ...l, quantity } : l)));
  }

  function removeLine(key: string) {
    setLines((current) => current.filter((l) => lineKey(l) !== key));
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
