import type { DiscountRule } from "../api/DiscountApiService";
import { toCents } from "./money";

// Client-side copy of the backend's DiscountService, so prices shown before checkout
// match what POST /checkout charges.
// Universal mode (any active universal rule, applyAll = true): price rules are switched off; the rules apply
//   to every item, but each item counts on its own: its quantity (all sizes and colours) picks its percent.
// Price mode (no universal rules):
//   - lines are grouped by unit price ("price bucket"), across different items
//   - a rule applies when the bucket's combined quantity >= minQuantity
//   - if several rules qualify for a bucket, the highest percent wins (they don't stack)
//   - each line's discount = its subtotal x percent, rounded half-up to the cent
// Mixture of colors (both modes): when the same item line (size) is in the cart in more than one colour
// combination, those lines' percent is cut by mixedReductionPercent (50 -> 10% becomes 5%).

export type PriceableLine = {
  unitPrice: number;
  quantity: number;
  itemId?: number; // universal mode counts quantity per item
  itemLineId?: number; // with colors: used to spot a mixture of colors
  colors?: string[];
};

export type PricedLine = {
  subtotalCents: number;
  discountCents: number;
  totalCents: number;
  percent: number; // 0 when no discount applies
  mixed: boolean; // part of a mixture of colors (percent already reduced)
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

const byThreshold = (a: DiscountRule, b: DiscountRule) => a.minQuantity - b.minQuantity;

// usable universal rules, smallest threshold first
export function universalRules(rules: DiscountRule[]): DiscountRule[] {
  return rules.filter((r) => isUsable(r) && r.applyAll).sort(byThreshold);
}

// true while any universal rule is on: price rules are then neither applied nor shown
export const isUniversalMode = (rules: DiscountRule[]) => universalRules(rules).length > 0;

// usable price rules (price mode only)
function priceRules(rules: DiscountRule[]): (DiscountRule & { price: number })[] {
  if (isUniversalMode(rules)) return [];
  return rules.filter((r): r is DiscountRule & { price: number } => isUsable(r) && !r.applyAll && r.price !== null);
}

// usable price rules for one unit price, smallest threshold first ([] in universal mode)
export function rulesForPrice(rules: DiscountRule[], price: number): DiscountRule[] {
  const cents = toCents(price);
  return priceRules(rules)
    .filter((r) => toCents(r.price) === cents)
    .sort(byThreshold);
}

// total quantity of every line
export const totalQuantity = (lines: PriceableLine[]) => lines.reduce((sum, l) => sum + l.quantity, 0);

// quantity of one item in these lines (all sizes and colours)
export const quantityOfItem = (lines: PriceableLine[], itemId: number) =>
  totalQuantity(lines.filter((l) => l.itemId === itemId));

// combined quantity per price bucket (key = unit price in cents)
export function quantityByPrice(lines: PriceableLine[]): Map<number, number> {
  const totals = new Map<number, number>();
  for (const line of lines) {
    const key = toCents(line.unitPrice);
    totals.set(key, (totals.get(key) ?? 0) + line.quantity);
  }
  return totals;
}

// item lines that appear with more than one colour combination (lines without a colour never count)
export function mixedItemLineIds(lines: PriceableLine[]): Set<number> {
  const combos = new Map<number, Set<string>>();
  for (const line of lines) {
    if (line.itemLineId === undefined || !line.colors?.length) continue;
    const set = combos.get(line.itemLineId) ?? new Set<string>();
    set.add(JSON.stringify(line.colors));
    combos.set(line.itemLineId, set);
  }
  return new Set([...combos].filter(([, set]) => set.size > 1).map(([id]) => id));
}

export function priceLines(lines: PriceableLine[], rules: DiscountRule[], mixedReductionPercent = 0): PricedCart {
  const universal = universalRules(rules);
  let percentFor: (line: PriceableLine) => number;

  if (universal.length > 0) {
    // universal mode: each item's own quantity picks the best percent for its lines
    // (a line without an itemId counts on its own)
    const qtyByItem = new Map<number, number>();
    for (const line of lines) {
      if (line.itemId !== undefined) qtyByItem.set(line.itemId, (qtyByItem.get(line.itemId) ?? 0) + line.quantity);
    }
    percentFor = (line) => {
      const qty = line.itemId !== undefined ? qtyByItem.get(line.itemId) ?? 0 : line.quantity;
      return universal.reduce(
        (max, r) => (qty >= r.minQuantity ? Math.max(max, clampPercent(r.discountPercent)) : max), 0);
    };
  } else {
    // price mode: best qualifying percent for each price bucket
    const bucketQty = quantityByPrice(lines);
    const percentByPrice = new Map<number, number>();
    for (const rule of priceRules(rules)) {
      const key = toCents(rule.price);
      if ((bucketQty.get(key) ?? 0) >= rule.minQuantity) {
        percentByPrice.set(key, Math.max(percentByPrice.get(key) ?? 0, clampPercent(rule.discountPercent)));
      }
    }
    percentFor = (line) => percentByPrice.get(toCents(line.unitPrice)) ?? 0;
  }

  const mixedIds = mixedItemLineIds(lines);
  const factor = 1 - clampPercent(mixedReductionPercent) / 100;
  const priced = lines.map((line) => {
    const subtotalCents = toCents(line.unitPrice) * line.quantity;
    const mixed = line.itemLineId !== undefined && mixedIds.has(line.itemLineId);
    const percent = mixed ? percentFor(line) * factor : percentFor(line);
    const discountCents = Math.round((subtotalCents * percent) / 100);
    return { subtotalCents, discountCents, totalCents: subtotalCents - discountCents, percent, mixed };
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

// delivery fee for a cart whose items cost itemsCents after discounts (same rule as the backend's DeliverySettings)
export const deliveryFeeCents = (itemsCents: number, delivery: { feeCents: number; freeFromCents: number }) =>
  itemsCents < delivery.freeFromCents ? delivery.feeCents : 0;
