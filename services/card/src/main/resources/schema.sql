CREATE TABLE IF NOT EXISTS demo_cards (
    card_id varchar(36) primary key,
    application_id varchar(36) unique not null,
    card_number varchar(40) unique not null,
    card_type varchar(12) not null,
    limit_usd integer not null,
    document_number varchar(40) not null,
    pin_verifier varchar(160) not null,
    pin_set boolean default false not null,
    failures integer default 0 not null
);
CREATE TABLE IF NOT EXISTS pin_audits (
    audit_id varchar(36) primary key,
    card_id varchar(36) references demo_cards(card_id) not null,
    action_name varchar(24) not null,
    recorded_at timestamp default current_timestamp not null
);
