-- NOTE: ids are left to auto-generate (1, 2, 3... in insert order). Inserting explicit ids
-- into H2 identity columns doesn't advance the counter, so the next row the app creates
-- (e.g. an order from POST /checkout) would collide with id 1.

-- items -> ids 1..3 (item 4 is added in the custom item demo at the bottom)
INSERT INTO item (name, media, custom) VALUES ('bookmark', NULL, false);
INSERT INTO item (name, media, custom) VALUES ('keychain', NULL, false);
INSERT INTO item (name, media, custom) VALUES ('cup holder', NULL, false);

-- colors each item comes in; columns: item_id, color (a Color enum name)
INSERT INTO item_color (item_id, color) VALUES (1, 'BLACK'), (1, 'WHITE'), (1, 'BLUE'), (1, 'GREEN'), (1, 'RED');
INSERT INTO item_color (item_id, color) VALUES (2, 'BLACK'), (2, 'WHITE'), (2, 'SILVER'), (2, 'BLUE'), (2, 'RED'), (2, 'PINK');
INSERT INTO item_color (item_id, color) VALUES (3, 'BLACK'), (3, 'WHITE'), (3, 'GREY'), (3, 'BROWN'), (3, 'RED');

-- item photos; files live in store-front/public/photos (served at /photos/...)
-- columns: item_id, url, sort_order (0 = main photo on the item card), alt_text
INSERT INTO item_photo (item_id, url, sort_order, alt_text) VALUES
  (1, '/photos/bookmark.jpg', 0, 'Black and white bookmark with a honeycomb maze pattern'),
  (2, '/photos/keychain.jpg', 0, 'Watermelon keychains hanging on a market display rack'),
  (3, '/photos/cup%20holder.jpg', 0, 'Light blue honeycomb cup holder carrying a bubble tea, with brown strap clips');
-- not linked to an item yet (add these once the items exist):
--   /photos/charms.jpg, /photos/coaster.jpg, /photos/roller.jpg

-- item lines (sizes & prices); item_id is the parent item id
-- columns: item_id, length, width, height, size, price
INSERT INTO item_line (item_id, length, width, height, size, price) VALUES (1, 12,  4,   0, 0, 1);
INSERT INTO item_line (item_id, length, width, height, size, price) VALUES (2, 5,   3,   0, 2, 0.5);
INSERT INTO item_line (item_id, length, width, height, size, price) VALUES (2, 3.5, 1.5, 0, 1, 0.4);
INSERT INTO item_line (item_id, length, width, height, size, price) VALUES (3, 7.5, 7.5, 6, 1, 2.5);
INSERT INTO item_line (item_id, length, width, height, size, price) VALUES (3, 8.5, 8.5, 6, 2, 3);

-- item_line ids (auto-generated in insert order):
--   1 = bookmark         (item 1)
--   2 = keychain size 2  (item 2)
--   3 = keychain size 1  (item 2)
--   4 = cup holder size 1 (item 3)
--   5 = cup holder size 2 (item 3)

-- customers -> ids 1 = keith, 2 = luffy
INSERT INTO customer (first_name, last_name, email) VALUES ('Keith', 'Dang', 'ketih+test@gmail.com');
INSERT INTO customer (first_name, last_name, email) VALUES ('Monkey D.', 'Luffy', 'luffy+test@gmail.com');

-- orders -> ids 1, 2; customer_id is the customer who placed it, street_address is where it's delivered
INSERT INTO orders (customer_id, street_address, b_processed) VALUES (1, '123 Maple St, Toronto, ON M5V 2T6', false);
INSERT INTO orders (customer_id, street_address, b_processed) VALUES (2, '1 Thousand Sunny Way, Vancouver, BC V6B 1A1', false);

-- order item lines; columns: order_id, item_line_id, quantity, color
-- order 1 (keith)
INSERT INTO order_items_line (order_id, item_line_id, quantity, color) VALUES (1, 2, 3, 'BLACK'); -- keychain size 2
INSERT INTO order_items_line (order_id, item_line_id, quantity, color) VALUES (1, 4, 2, 'WHITE'); -- cup holder size 1
-- order 2 (luffy)
INSERT INTO order_items_line (order_id, item_line_id, quantity, color) VALUES (2, 1, 4, 'BLUE');  -- bookmark
INSERT INTO order_items_line (order_id, item_line_id, quantity, color) VALUES (2, 5, 2, 'RED');   -- cup holder size 2

-- demo line so a discount fires out of the box: 5x keychain size 2 ($0.50) on order 1
-- combined with the qty-3 keychain line above, order 1's $0.50 bucket = 8 (>= 5)
INSERT INTO order_items_line (order_id, item_line_id, quantity, color) VALUES (1, 2, 5, 'BLACK');

-- discount rules; columns: price, min_quantity, discount_percent, active
-- all lines priced 0.5, combined qty >= 5 -> 10% off
INSERT INTO discount_rule (price, min_quantity, discount_percent, active)
  VALUES (0.5, 5, 10, true);

-- custom item demo: a custom item (-> item id 4), its colors, its line (-> item_line_id 6),
-- and a personalized order line
INSERT INTO item (name, media, custom) VALUES ('engraved tag', NULL, true);
INSERT INTO item_color (item_id, color) VALUES (4, 'SILVER'), (4, 'BLACK');
INSERT INTO item_line (item_id, length, width, height, size, price) VALUES (4, 4, 2, 0, 1, 5);
INSERT INTO order_items_line (order_id, item_line_id, quantity, color, custom_text, custom_font)
  VALUES (2, 6, 1, 'SILVER', 'Luffy', 'SCRIPT');
