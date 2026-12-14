ALTER TABLE product ADD COLUMN deleted_on timestamptz NULL;

UPDATE product
SET deleted_on = NOW()
WHERE active = FALSE
  AND deleted_on IS NULL;
