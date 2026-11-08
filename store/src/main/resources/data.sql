-- items (explicit ids 1,2,3 so item lines can reference them)
INSERT INTO item (id, name, media, custom) VALUES (1, 'bookmark', NULL, false);
INSERT INTO item (id, name, media, custom) VALUES (2, 'keychain', NULL, false);
INSERT INTO item (id, name, media, custom) VALUES (3, 'cup holder', NULL, false);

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

-- orders
INSERT INTO orders (id, username, email, b_processed) VALUES (1, 'keith', 'ketih+test@gmail.com', false);
INSERT INTO orders (id, username, email, b_processed) VALUES (2, 'luffy', 'luffy+test@gmail.com', false);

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

-- custom item demo: a custom item, its line (-> item_line_id 6), and a personalized order line
INSERT INTO item (id, name, media, custom) VALUES (4, 'engraved tag', NULL, true);
INSERT INTO item_line (item_id, length, width, height, size, price) VALUES (4, 4, 2, 0, 1, 5);
INSERT INTO order_items_line (order_id, item_line_id, quantity, color, custom_text, custom_font)
  VALUES (2, 6, 1, 'SILVER', 'Luffy', 'SCRIPT');
