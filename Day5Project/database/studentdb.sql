-- CampusLedger database setup
CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

CREATE TABLE IF NOT EXISTS students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    age INT,
    course VARCHAR(50),
    marks DOUBLE
);

-- Optional sample records for testing the View / Search features.
INSERT INTO students (name, email, age, course, marks)
VALUES
    ('Aarav Mehta', 'aarav.mehta@example.com', 20, 'Computer Engineering', 87.50),
    ('Mira Shah', 'mira.shah@example.com', 19, 'Information Technology', 92.00),
    ('Kabir Joshi', 'kabir.joshi@example.com', 21, 'Electronics', 78.25)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    age = VALUES(age),
    course = VALUES(course),
    marks = VALUES(marks);
