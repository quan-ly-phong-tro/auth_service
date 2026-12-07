ALTER TABLE accounts
    ADD COLUMN created_by_landlord_id UUID REFERENCES accounts (id),
    ADD CONSTRAINT accounts_landlord_provisioning CHECK (
        created_by_landlord_id IS NULL OR (role = 'TENANT' AND created_by_landlord_id <> id)
    );

CREATE INDEX accounts_created_by_landlord_idx ON accounts (created_by_landlord_id)
    WHERE created_by_landlord_id IS NOT NULL;
