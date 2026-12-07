-- a description shown on each item's page; null until one is written.
-- To set one (in the Neon SQL Editor, or in a later migration):
--   UPDATE item SET description = 'Your text here' WHERE id = 1;
-- Line breaks in the text show as line breaks on the page.
ALTER TABLE item ADD COLUMN description VARCHAR(2000);
