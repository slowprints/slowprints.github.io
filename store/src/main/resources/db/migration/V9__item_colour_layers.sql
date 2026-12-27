-- colour_layers replaces b_dual_colour and b_no_colour: how many colours an item is ordered in, bottom layer first.
--   0 = colour doesn't apply (no picker), 1 = one colour (default), 2 = base + top, up to 4 layers.
-- To change (Neon SQL Editor):
--   UPDATE item SET colour_layers = 3 WHERE id = 1;
ALTER TABLE item ADD COLUMN colour_layers INTEGER NOT NULL DEFAULT 1;
ALTER TABLE item ADD CONSTRAINT item_colour_layers_range CHECK (colour_layers BETWEEN 0 AND 4);
UPDATE item SET colour_layers = 2 WHERE b_dual_colour = TRUE;
UPDATE item SET colour_layers = 0 WHERE b_no_colour = TRUE;
ALTER TABLE item DROP COLUMN b_dual_colour;
ALTER TABLE item DROP COLUMN b_no_colour;

-- order lines: colors replaces color + top_color. Comma-separated Color names, bottom layer first,
-- e.g. 'BLACK' or 'BLACK,GREEN'; NULL when the item has no colour.
ALTER TABLE order_items_line ADD COLUMN colors VARCHAR(255);
UPDATE order_items_line SET colors = CASE
	WHEN color IS NULL THEN NULL
	WHEN top_color IS NULL THEN color
	ELSE color || ',' || top_color
END;
ALTER TABLE order_items_line DROP COLUMN color;
ALTER TABLE order_items_line DROP COLUMN top_color;
