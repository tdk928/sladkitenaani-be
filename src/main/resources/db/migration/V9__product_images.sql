CREATE TABLE product_image (
    id         uuid PRIMARY KEY,
    product_id uuid         NOT NULL REFERENCES product (id),
    url        varchar(500) NOT NULL,
    position   integer      NOT NULL,
    CONSTRAINT product_image_position_uk UNIQUE (product_id, position)
);

INSERT INTO product_image (id, product_id, url, position)
SELECT gen_random_uuid(), id, image_url, 0 FROM product;
