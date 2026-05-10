-- =============================================================
-- Expense Management System - Database Schema
-- Run this file once to initialize the database
-- =============================================================

CREATE DATABASE IF NOT EXISTS expense_db;
USE expense_db;

-- Categories table (lookup)
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Expenses table
CREATE TABLE IF NOT EXISTS expenses (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    amount      DECIMAL(10, 2) NOT NULL CHECK (amount > 0),
    category_id INT NOT NULL,
    expense_date DATE NOT NULL,
    description TEXT,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
);

-- Seed categories
INSERT IGNORE INTO categories (name) VALUES
    ('Food & Dining'),
    ('Transportation'),
    ('Housing & Utilities'),
    ('Healthcare'),
    ('Entertainment'),
    ('Shopping'),
    ('Education'),
    ('Travel'),
    ('Office Supplies'),
    ('Miscellaneous');

-- Seed sample expenses
INSERT INTO expenses (title, amount, category_id, expense_date, description) VALUES
    ('Team lunch', 1850.00, 1, CURDATE() - INTERVAL 2 DAY, 'Monthly team lunch at Koramangala'),
    ('Ola cab to airport', 650.00, 2, CURDATE() - INTERVAL 3 DAY, 'Airport drop for client visit'),
    ('AWS bill', 4200.00, 3, CURDATE() - INTERVAL 5 DAY, 'Monthly cloud hosting'),
    ('IntelliJ license', 5000.00, 8, CURDATE() - INTERVAL 7 DAY, 'Annual IDE subscription'),
    ('Office stationery', 890.00, 9, CURDATE() - INTERVAL 10 DAY, 'Pens, notebooks, printer paper');
