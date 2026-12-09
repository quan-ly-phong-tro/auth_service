ALTER TABLE accounts DROP CONSTRAINT accounts_role_check;
ALTER TABLE accounts ADD CONSTRAINT accounts_role_check CHECK (role IN ('LANDLORD', 'TENANT', 'ADMIN'));

ALTER TABLE accounts ADD COLUMN phone VARCHAR(16);
ALTER TABLE accounts ADD CONSTRAINT accounts_phone_format CHECK (phone ~ '^[+][1-9][0-9]{8,14}$');
ALTER TABLE accounts ADD CONSTRAINT accounts_phone_key UNIQUE (phone);
