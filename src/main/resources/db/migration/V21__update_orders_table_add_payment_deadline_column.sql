ALTER TABLE orders 
ADD payment_deadline DATETIME AFTER notes;

CREATE INDEX idx_order_status_payment_deadline ON orders(status, payment_deadline);