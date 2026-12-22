-- Universal quantity discounts: "buy X items of anything, get Y% off".
-- b_apply_all = true -> the rule counts every line in the order and applies to all items; price is unused (leave it empty).
-- While any active universal rule exists, the price-based rules (b_apply_all = false) are switched off - kept for later,
-- but not applied or shown (see DiscountService).
ALTER TABLE discount_rule ADD COLUMN b_apply_all BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE discount_rule ALTER COLUMN price DROP NOT NULL;
ALTER TABLE discount_rule ADD CONSTRAINT discount_rule_price_or_all CHECK (b_apply_all OR price IS NOT NULL);
