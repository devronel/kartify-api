ALTER TABLE email_verification_tokens 
ADD revoked_at DATETIME AFTER consumed_at;