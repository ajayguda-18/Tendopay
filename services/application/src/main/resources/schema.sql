CREATE TABLE IF NOT EXISTS applicants (
    customer_key varchar(80) primary key,
    full_name varchar(90) not null,
    email varchar(140) not null
);
CREATE TABLE IF NOT EXISTS applications (
    application_id varchar(36) primary key,
    owner_key varchar(36) not null,
    customer_key varchar(80) references applicants(customer_key),
    employment_type varchar(20) not null,
    salary_usd decimal(14,2) not null,
    existing_cards integer not null,
    status varchar(32) not null,
    score integer not null,
    reused_score boolean not null,
    card_type varchar(12),
    limit_usd integer,
    card_id varchar(36) unique,
    submitted_at timestamp default current_timestamp
);
