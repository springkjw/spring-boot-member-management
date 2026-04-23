ALTER TABLE member
    ADD COLUMN encoded_password VARCHAR(255) NOT NULL AFTER name;
