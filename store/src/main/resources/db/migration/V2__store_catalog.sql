-- The store's catalog: items, their colors, sizes/prices, photos and discount rules.
-- Runs on Neon and on local H2. Ids are left to auto-generate (1, 2, 3... in insert order),
-- so the rows below get the ids noted in the comments on a fresh database.
-- To change the catalog later, add a new migration (e.g. V3__add_coaster.sql); don't edit this file.

-- items -> 1 bookmark, 2 keychain, 3 cup holder, 4 engraved tag (custom: takes engraving text/font)
INSERT INTO item (name, media, custom) VALUES ('bookmark', NULL, false);
INSERT INTO item (name, media, custom) VALUES ('keychain', NULL, false);
INSERT INTO item (name, media, custom) VALUES ('cup holder', NULL, false);
INSERT INTO item (name, media, custom) VALUES ('engraved tag', NULL, true);

-- colors each item comes in; columns: item_id, color (a Color enum name)
INSERT INTO item_color (item_id, color) VALUES (1, 'BLACK'), (1, 'WHITE'), (1, 'BLUE'), (1, 'GREEN'), (1, 'RED');
INSERT INTO item_color (item_id, color) VALUES (2, 'BLACK'), (2, 'WHITE'), (2, 'SILVER'), (2, 'BLUE'), (2, 'RED'), (2, 'PINK');
INSERT INTO item_color (item_id, color) VALUES (3, 'BLACK'), (3, 'WHITE'), (3, 'GREY'), (3, 'BROWN'), (3, 'RED');
INSERT INTO item_color (item_id, color) VALUES (4, 'SILVER'), (4, 'BLACK');

-- item lines (sizes & prices); columns: item_id, length, width, height, size, price
--   ids: 1 bookmark, 2 keychain size 2, 3 keychain size 1, 4 cup holder size 1, 5 cup holder size 2, 6 engraved tag
INSERT INTO item_line (item_id, length, width, height, size, price) VALUES (1, 12,  4,   0, 0, 1);
INSERT INTO item_line (item_id, length, width, height, size, price) VALUES (2, 5,   3,   0, 2, 0.5);
INSERT INTO item_line (item_id, length, width, height, size, price) VALUES (2, 3.5, 1.5, 0, 1, 0.4);
INSERT INTO item_line (item_id, length, width, height, size, price) VALUES (3, 7.5, 7.5, 6, 1, 2.5);
INSERT INTO item_line (item_id, length, width, height, size, price) VALUES (3, 8.5, 8.5, 6, 2, 3);
INSERT INTO item_line (item_id, length, width, height, size, price) VALUES (4, 4,   2,   0, 1, 5);

-- item photos; files live in store-front/public/photos (served at /photos/...)
-- columns: item_id, url, sort_order (0 = main photo on the item card), alt_text
INSERT INTO item_photo (item_id, url, sort_order, alt_text) VALUES
  (1, '/photos/bookmark.jpg', 0, 'Black and white bookmark with a honeycomb maze pattern'),
  (2, '/photos/keychain.jpg', 0, 'Watermelon keychains hanging on a market display rack'),
  (3, '/photos/cup%20holder.jpg', 0, 'Light blue honeycomb cup holder carrying a bubble tea, with brown strap clips');
-- not linked to an item yet (add these once the items exist):
--   /photos/charms.jpg, /photos/coaster.jpg, /photos/roller.jpg

-- discount rules; columns: price, min_quantity, discount_percent, active
-- all lines priced 0.50, combined quantity >= 5 -> 10% off
INSERT INTO discount_rule (price, min_quantity, discount_percent, active) VALUES (0.5, 5, 10, true);
