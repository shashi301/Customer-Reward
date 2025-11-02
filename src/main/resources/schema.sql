CREATE TABLE IF NOT EXISTS customer (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100)
);
CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT PRIMARY KEY,
    amount DECIMAL(10,2),
    transaction_date DATE,
    customer_id BIGINT,
    FOREIGN KEY (customer_id) REFERENCES customer(id)
);

