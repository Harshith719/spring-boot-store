CREATE TABLE wishlist
(
    product_id BIGINT NOT NULL,
    user_id    BIGINT NOT NULL,
    CONSTRAINT pk_wish_list PRIMARY KEY (product_id, user_id)
);

ALTER TABLE wishlist
    ADD CONSTRAINT fk_wish_list_on_product FOREIGN KEY (product_id) REFERENCES products (id);

ALTER TABLE wishlist
    ADD CONSTRAINT fk_wish_list_on_user FOREIGN KEY (user_id) REFERENCES users (id);