-- Создание базы данных (выполнить вручную в PostgreSQL)
-- CREATE DATABASE Java_C;

CREATE TABLE IF NOT EXISTS products (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 0,
    unit VARCHAR(50) NOT NULL DEFAULT 'шт'
);

CREATE TABLE IF NOT EXISTS suppliers (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    contact_person VARCHAR(255),
    phone VARCHAR(50),
    email VARCHAR(255),
    address TEXT
);

CREATE TABLE IF NOT EXISTS clients (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    contact_person VARCHAR(255),
    phone VARCHAR(50),
    email VARCHAR(255),
    address TEXT
);

CREATE TABLE IF NOT EXISTS warehouse_operations (
    id SERIAL PRIMARY KEY,
    operation_type VARCHAR(20) NOT NULL CHECK (operation_type IN ('INCOME', 'OUTCOME')),
    product_id INTEGER NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    quantity INTEGER NOT NULL,
    operation_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    supplier_id INTEGER REFERENCES suppliers(id) ON DELETE SET NULL,
    client_id INTEGER REFERENCES clients(id) ON DELETE SET NULL,
    CONSTRAINT check_operation_partner CHECK (
        (operation_type = 'INCOME' AND supplier_id IS NOT NULL AND client_id IS NULL) OR
        (operation_type = 'OUTCOME' AND client_id IS NOT NULL AND supplier_id IS NULL)
    )
);

CREATE INDEX IF NOT EXISTS idx_products_name ON products(name);
CREATE INDEX IF NOT EXISTS idx_warehouse_operations_date ON warehouse_operations(operation_date);
CREATE INDEX IF NOT EXISTS idx_warehouse_operations_product ON warehouse_operations(product_id);

-- Создание таблицы пользователей
-- Примечание: Пользователь superadmin уже должен существовать в базе данных
CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'MANAGER', 'WAREHOUSE_KEEPER')),
    full_name VARCHAR(255),
    email VARCHAR(255),
    phone VARCHAR(50)
);

INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES
('ООО "Поставщик 1"', 'Иванов Иван', '+7 (999) 123-45-67', 'supplier1@example.com', 'г. Москва, ул. Примерная, д. 1'),
('ООО "Поставщик 2"', 'Петров Петр', '+7 (999) 234-56-78', 'supplier2@example.com', 'г. Санкт-Петербург, ул. Тестовая, д. 2')
ON CONFLICT DO NOTHING;

INSERT INTO clients (name, contact_person, phone, email, address) VALUES
('ООО "Клиент 1"', 'Сидоров Сидор', '+7 (999) 345-67-89', 'client1@example.com', 'г. Москва, ул. Покупательская, д. 10'),
('ООО "Клиент 2"', 'Кузнецов Кузьма', '+7 (999) 456-78-90', 'client2@example.com', 'г. Екатеринбург, ул. Закупочная, д. 20')
ON CONFLICT DO NOTHING;

INSERT INTO products (name, description, price, quantity, unit) VALUES
('Товар 1', 'Описание товара 1', 1000.00, 50, 'шт'),
('Товар 2', 'Описание товара 2', 2500.50, 30, 'шт'),
('Товар 3', 'Описание товара 3', 500.00, 100, 'кг'),
('Товар 4', 'Описание товара 4', 1500.75, 25, 'м')
ON CONFLICT DO NOTHING;

