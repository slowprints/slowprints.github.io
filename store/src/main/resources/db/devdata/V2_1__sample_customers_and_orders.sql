-- SAMPLE DATA FOR LOCAL DEVELOPMENT ONLY (in-memory H2).
-- This folder is not used on Neon, so these fake customers and orders never reach the real database
-- (see NeonDatabaseEnvironmentPostProcessor: spring.flyway.locations=classpath:db/migration there).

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

-- 5x keychain size 2 ($0.50) on order 1, so the 10% discount fires out of the box:
-- with the qty-3 line above, order 1 has 8 units at $0.50 (>= 5)
INSERT INTO order_items_line (order_id, item_line_id, quantity, color) VALUES (1, 2, 5, 'BLACK');

-- a personalized line for the custom engraved tag (item line 6)
INSERT INTO order_items_line (order_id, item_line_id, quantity, color, custom_text, custom_font)
  VALUES (2, 6, 1, 'SILVER', 'Luffy', 'SCRIPT');
