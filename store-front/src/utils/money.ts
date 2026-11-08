// work in whole cents so 3 x $0.10 is exactly $0.30 (no floating-point drift)
export const toCents = (price: number) => Math.round(price * 100);

export const formatCents = (cents: number) => `$${(cents / 100).toFixed(2)}`;

export const formatPrice = (price: number) => formatCents(toCents(price));

// "$1.00" for one price, "$0.40 – $0.50" for a range, null when there are no prices
export const formatPriceRange = (prices: number[]) => {
  if (prices.length === 0) return null;
  const min = Math.min(...prices);
  const max = Math.max(...prices);
  return min === max ? formatPrice(min) : `${formatPrice(min)} – ${formatPrice(max)}`;
};
