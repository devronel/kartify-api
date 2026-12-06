ALTER TABLE payments 
ADD expires_at DATETIME AFTER idempotency_key;

CREATE INDEX idx_payments_status_expires_at ON payments(status, expires_at);