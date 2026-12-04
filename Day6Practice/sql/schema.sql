CREATE DATABASE IF NOT EXISTS day6_practice;
USE day6_practice;

CREATE TABLE IF NOT EXISTS students (
 id INT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(100) NOT NULL,
 email VARCHAR(100) UNIQUE, age INT, course VARCHAR(50), marks DOUBLE
);
CREATE TABLE IF NOT EXISTS products (
 id INT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(100) NOT NULL,
 price DECIMAL(12,2), created_date DATE
);
CREATE TABLE IF NOT EXISTS demo_accounts (
 id INT PRIMARY KEY AUTO_INCREMENT, holder VARCHAR(100) NOT NULL,
 balance DECIMAL(12,2) NOT NULL DEFAULT 0.00
);
INSERT INTO demo_accounts(holder,balance)
SELECT 'Demo Sender',10000.00 WHERE NOT EXISTS
(SELECT 1 FROM demo_accounts WHERE holder='Demo Sender');
INSERT INTO demo_accounts(holder,balance)
SELECT 'Demo Receiver',1000.00 WHERE NOT EXISTS
(SELECT 1 FROM demo_accounts WHERE holder='Demo Receiver');
