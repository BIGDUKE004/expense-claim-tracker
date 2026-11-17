ALTER TABLE employees
    ADD COLUMN access_key VARCHAR(255);

UPDATE employees
SET access_key = gen_random_uuid()::TEXT
WHERE access_key IS NULL;

ALTER TABLE employees
    ALTER COLUMN access_key SET NOT NULL;

ALTER TABLE employees
    ADD CONSTRAINT uk_employees_access_key UNIQUE (access_key);