CREATE TABLE IF NOT EXISTS credit_scores (
    customer_key varchar(80) primary key,
    score integer not null check (score in (50,150,300,500)),
    created_at timestamp default current_timestamp not null
);
INSERT INTO credit_scores (customer_key, score)
SELECT 'PASSPORT:DEMO-ID-06', 300
WHERE NOT EXISTS (SELECT 1 FROM credit_scores WHERE customer_key = 'PASSPORT:DEMO-ID-06');
