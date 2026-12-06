CREATE TABLE courier_office (
    id          bigserial PRIMARY KEY,
    courier     varchar(20)  NOT NULL,
    external_id varchar(40)  NOT NULL,
    name        varchar(200) NOT NULL,
    city        varchar(120) NOT NULL,
    city_key    varchar(120) NOT NULL,
    address     varchar(400) NOT NULL,
    CONSTRAINT courier_office_identity UNIQUE (courier, external_id)
);

CREATE INDEX courier_office_city ON courier_office (courier, city_key);
