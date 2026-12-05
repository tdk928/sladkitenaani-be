CREATE SEQUENCE order_number_seq START WITH 1001 INCREMENT BY 1;

CREATE TABLE user_account (
    id            uuid PRIMARY KEY,
    first_name    varchar(80)  NOT NULL,
    middle_name   varchar(80),
    last_name     varchar(80)  NOT NULL,
    email         varchar(255) NOT NULL,
    password_hash varchar(100) NOT NULL,
    phone         varchar(20)  NOT NULL,
    city          varchar(120) NOT NULL,
    address       varchar(240),
    role          varchar(20)  NOT NULL,
    created_at    timestamptz  NOT NULL,
    CONSTRAINT user_account_email_uk UNIQUE (email),
    CONSTRAINT user_account_phone_uk UNIQUE (phone)
);

CREATE TABLE product (
    id          uuid PRIMARY KEY,
    name        varchar(120)   NOT NULL,
    description varchar(500)   NOT NULL,
    price       numeric(10, 2) NOT NULL,
    image_url   varchar(500)   NOT NULL,
    unit_label  varchar(80)    NOT NULL,
    occasion    varchar(30)    NOT NULL,
    active      boolean        NOT NULL,
    sort_order  integer        NOT NULL
);

CREATE TABLE customer_order (
    id                    uuid PRIMARY KEY,
    order_number          varchar(20)    NOT NULL,
    user_id               uuid REFERENCES user_account (id),
    placed_as_guest       boolean        NOT NULL,
    first_name            varchar(80)    NOT NULL,
    middle_name           varchar(80),
    last_name             varchar(80)    NOT NULL,
    phone                 varchar(20)    NOT NULL,
    email                 varchar(255),
    city                  varchar(120)   NOT NULL,
    address               varchar(240)   NOT NULL,
    delivery_method       varchar(30)    NOT NULL,
    office_name           varchar(160),
    ready_on              date           NOT NULL,
    note                  varchar(500),
    status                varchar(30)    NOT NULL,
    total                 numeric(10, 2) NOT NULL,
    created_at            timestamptz    NOT NULL,
    CONSTRAINT customer_order_number_uk UNIQUE (order_number)
);

CREATE INDEX customer_order_phone_idx ON customer_order (phone);
CREATE INDEX customer_order_user_idx ON customer_order (user_id);

CREATE TABLE order_item (
    id           uuid PRIMARY KEY,
    order_id     uuid           NOT NULL REFERENCES customer_order (id) ON DELETE CASCADE,
    product_id   uuid REFERENCES product (id),
    product_name varchar(120)   NOT NULL,
    unit_price   numeric(10, 2) NOT NULL,
    quantity     integer        NOT NULL CHECK (quantity > 0)
);
