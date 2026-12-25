-- b_no_colour: colour doesn't apply to this item. The item page hides the colour picker and the order line
-- is saved with no colour (order_items_line.color stays empty). Takes priority over b_dual_colour.
-- To switch on (Neon SQL Editor):
--   UPDATE item SET b_no_colour = TRUE WHERE id = 4;
ALTER TABLE item ADD COLUMN b_no_colour BOOLEAN NOT NULL DEFAULT FALSE;
