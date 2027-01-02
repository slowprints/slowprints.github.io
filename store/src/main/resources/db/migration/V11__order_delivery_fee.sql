-- delivery fee charged on the order, saved at checkout from app.delivery.* in application.properties
-- (so changing the fee later doesn't change past orders). Orders placed before this have no fee.
ALTER TABLE orders ADD COLUMN delivery_fee NUMERIC(10, 2) NOT NULL DEFAULT 0;
