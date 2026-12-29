ALTER TABLE orders
    ADD COLUMN razorpay_order_id VARCHAR(255) NULL AFTER total_price,
    ADD CONSTRAINT uq_orders_razorpay_order_id UNIQUE (razorpay_order_id);