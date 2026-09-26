create table profile
(
    id             BIGINT                     not null,
    bio            TEXT               null,
    phone_number   VARCHAR(15)               null,
    date_of_birth  DATE                       null,
    loyalty_points INT UNSIGNED default 0 null,
    constraint profile_pk
        primary key (id),
    constraint profile_users_id_fk
        foreign key (id) references users (id)
);
