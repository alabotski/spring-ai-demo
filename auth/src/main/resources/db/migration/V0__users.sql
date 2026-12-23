create table if not exists users
(
    username text    not null primary key,
    password text    not null,
    enabled  boolean not null
);

create table if not exists authorities
(
    username  text not null references users (username),
    authority text not null
);

create unique index if not exists index_auth_username ON authorities USING btree (username, authority);

insert into users (username, password, enabled)
values ('admin', '{bcrypt}$2y$10$5BusjajIK4si31pOuZBCm.ZzPLWLR/JTOhxEA7MeWF0yPXpMpqFpO', true);
insert into users (username, password, enabled)
values ('user', '{bcrypt}$2y$10$5BusjajIK4si31pOuZBCm.ZzPLWLR/JTOhxEA7MeWF0yPXpMpqFpO', true);

insert into authorities (username, authority)
values ('admin', 'ROLE_USER');
insert into authorities (username, authority)
values ('user', 'ROLE_USER');
