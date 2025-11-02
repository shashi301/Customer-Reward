-- Inserting customers
INSERT INTO customer (id, name) VALUES (1, 'Shashikant Patil');
INSERT INTO customer (id, name) VALUES (2, 'Ajay Sharma');
INSERT INTO customer (id, name) VALUES (3, 'Abhay Singh');
INSERT INTO customer (id, name) VALUES (4, 'Sunil Pal');

-- Inserting transactions for Shashikant Patil (Customer ID = 1)
INSERT INTO transactions (amount, transaction_date, customer_id) VALUES (120.50, '2023-01-15', 1);  -- 120.50 -> 2 points for 20.50 above $100
INSERT INTO transactions (amount, transaction_date, customer_id) VALUES (65.75, '2023-01-22', 1);   -- 65.75 -> 15 points for 15.75 above $50
INSERT INTO transactions (amount, transaction_date, customer_id) VALUES (50.00, '2023-02-10', 1);   -- 50.00 -> 0 points (no points for exact 50)

-- Inserting transactions for Ajay Sharma (Customer ID = 2)
INSERT INTO transactions (amount, transaction_date, customer_id) VALUES (200.00, '2023-03-01', 2);  -- 200.00 -> 200 points for 100 above $100
INSERT INTO transactions (amount, transaction_date, customer_id) VALUES (55.25, '2023-03-15', 2);  -- 55.25 -> 5 points for 5.25 above $50

-- Inserting transactions for Abhay Singh (Customer ID = 3)
INSERT INTO transactions (amount, transaction_date, customer_id) VALUES (45.00, '2023-04-05', 3);   -- 45.00 -> 0 points (no points for less than $50)
INSERT INTO transactions (amount, transaction_date, customer_id) VALUES (75.00, '2023-04-25', 3);   -- 75.00 -> 25 points for 25 above $50

-- Inserting transactions for Sunil Pal (Customer ID = 4)
INSERT INTO transactions (amount, transaction_date, customer_id) VALUES (110.00, '2023-05-10', 4);  -- 110.00 -> 20 points for 10 above $100
INSERT INTO transactions (amount, transaction_date, customer_id) VALUES (90.00, '2023-06-18', 4);   -- 90.00 -> 40 points for 40 above $50
