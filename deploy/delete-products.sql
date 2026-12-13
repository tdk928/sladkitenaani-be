-- Ръчно трие всички продукти. Не се пуска от Flyway и не тръгва при deploy.
-- Поръчките остават: името и цената са записани в order_item, връзката към продукта се маха.
BEGIN;
DELETE FROM product_image;
UPDATE order_item SET product_id = NULL WHERE product_id IS NOT NULL;
DELETE FROM product;
COMMIT;
