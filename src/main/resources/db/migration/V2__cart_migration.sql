create table cart
(
    id BINARY(16) NOT NULL default (UUID_TO_BIN(uuid()))
        primary key,
    date_created date not null
);

create table cart_item
(
    id       BIGINT auto_increment
        primary key,
    cart     BINARY(16) not null,
    product  BIGINT      not null,
    quantity INTEGER     not null,
    constraint cart_item_cart_id_fk
        foreign key (cart) references cart (id),
    constraint cart_item_products_id_fk
        foreign key (product) references products (id)
);

