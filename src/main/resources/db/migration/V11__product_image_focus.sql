ALTER TABLE product_image ADD COLUMN focus_y smallint NOT NULL DEFAULT 50;
ALTER TABLE product_image ADD CONSTRAINT product_image_focus_y_chk CHECK (focus_y BETWEEN 0 AND 100);
