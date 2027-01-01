-- custom items (custom = TRUE) show a "Describe your ..." box on the item page.
-- b_custom_required: TRUE = the description must be filled in before adding to cart;
-- FALSE (default) = the description is optional.
--   UPDATE item SET b_custom_required = TRUE WHERE id = 4;
-- Ignored for items that aren't custom.
ALTER TABLE item ADD COLUMN b_custom_required BOOLEAN NOT NULL DEFAULT FALSE;
