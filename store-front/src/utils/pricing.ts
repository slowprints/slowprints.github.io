import type { DiscountRule } from "../api/DiscountApiService";
import { toCents } from "./money";

// Client-side copy of the backend's DiscountService, so prices shown before checkout
// match what POST /checkout charges:
//   - lines are grouped by unit price ("price bucket"), across different items
//   - a rule applies when the bucket's combined quantity >= minQuantity
//   - if several rules qualify for a bucket, the highest percent wins (they don't stack)
//   - each line's discount = its subtotal x percent, rounded half-up to the cent

export type PriceableLine = { unitPrice: number; quantity: number };

export type PricedLine = {
  subtotalCents: number;
  discountCents: number;
  totalCents: number;
  percent: number; // 0 when no discount applies
};

export type PricedCart = {
  lines: PricedLine[]; // same order as the input
  subtotalCents: number;
  discountCents: number;
  totalCents: number;
};

// inactive rules and rules with no real threshold/discount are ignored (same as the backend)
const isUsable = (rule: DiscountRule) =>
  rule.active && rule.minQuantity >= 1 && rule.discountPercent > 0;

const clampPercent = (percent: number) => Math.min(Math.max(percent, 0), 100);

// usable rules for one unit price, smallest threshold first
export function rulesForPrice(rules: DiscountRule[], price: number): DiscountRule[] {
  const cents = toCents(price);
  return rules
    .filter((r) => isUsable(r) && toCents(r.price) === cents)
    .sort((a, b) => a.minQuantity - b.minQuantity);
}

// combined quantity per price bucket (key = unit price in cents)
export function quantityByPrice(lines: PriceableLine[]): Map<number, number> {
  const totals = new Map<number, number>();
  for (const line of lines) {
    const key = toCents(line.unitPrice);
    totals.set(key, (totals.get(key) ?? 0) + line.quantity);
  }
  return totals;
}

export function priceLines(lines: PriceableLine[], rules: DiscountRule[]): PricedCart {
  const bucketQty = quantityByPrice(lines);

  // best qualifying percent for each bucket
  const percentByPrice = new Map<number, number>();
  for (const rule of rules) {
    if (!isUsable(rule)) continue;
    const key = toCents(rule.price);
    if ((bucketQty.get(key) ?? 0) >= rule.minQuantity) {
      percentByPrice.set(key, Math.max(percentByPrice.get(key) ?? 0, clampPercent(rule.discountPercent)));
    }
  }

  const priced = lines.map((line) => {
    const subtotalCents = toCents(line.unitPrice) * line.quantity;
    const percent = percentByPrice.get(toCents(line.unitPrice)) ?? 0;
    const discountCents = Math.round((subtotalCents * percent) / 100);
    return { subtotalCents, discountCents, totalCents: subtotalCents - discountCents, percent };
  });

  const sum = (pick: (l: PricedLine) => number) => priced.reduce((s, l) => s + pick(l), 0);
  return {
    lines: priced,
    subtotalCents: sum((l) => l.subtotalCents),
    discountCents: sum((l) => l.discountCents),
    totalCents: sum((l) => l.totalCents),
  };
}

// "10%" / "12.5%"
export const formatPercent = (percent: number) => `${Number(percent.toFixed(2))}%`;
