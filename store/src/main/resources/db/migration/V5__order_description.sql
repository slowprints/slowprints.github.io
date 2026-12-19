-- optional note the customer writes at checkout (requests, delivery instructions, ...)
ALTER TABLE orders ADD COLUMN description VARCHAR(1000);
