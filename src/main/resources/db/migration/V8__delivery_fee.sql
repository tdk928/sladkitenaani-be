ALTER TABLE customer_order
    ADD COLUMN delivery_fee numeric(10, 2) NOT NULL DEFAULT 0;
