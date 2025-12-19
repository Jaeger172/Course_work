package org.example.db;

import org.example.util.PasswordUtil;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseInitializer {
    
    public static void initialize() {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        if (connection == null) {
            System.err.println("Не удалось получить подключение к базе данных");
            return;
        }
        
        try {
            createTables(connection);
            System.out.println("База данных успешно инициализирована");
        } catch (SQLException e) {
            System.err.println("Ошибка инициализации базы данных: " + e.getMessage());
            e.printStackTrace();
        }
        
        try {
            System.out.println("Проверка и создание пользователя superadmin...");
            insertAdminUser(connection);
        } catch (SQLException e) {
            System.err.println("Ошибка при создании пользователя superadmin: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void createTables(Connection connection) throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            // Создаем или пересоздаем ENUM тип для ролей пользователей
            try {
                // Проверяем, существует ли таблица users и колонка role
                boolean tableExists = false;
                boolean columnUsesEnum = false;
                try {
                    var checkTable = stmt.executeQuery("""
                        SELECT EXISTS (
                            SELECT 1 FROM information_schema.tables 
                            WHERE table_name = 'users'
                        )
                        """);
                    tableExists = checkTable.next() && checkTable.getBoolean(1);
                    
                    if (tableExists) {
                        var checkColumn = stmt.executeQuery("""
                            SELECT data_type 
                            FROM information_schema.columns 
                            WHERE table_name = 'users' AND column_name = 'role'
                            """);
                        if (checkColumn.next()) {
                            String dataType = checkColumn.getString("data_type");
                            columnUsesEnum = "USER-DEFINED".equals(dataType);
                        }
                    }
                } catch (SQLException e) {
                    // Таблица может не существовать
                }
                
                // Если колонка использует ENUM, сначала меняем её на VARCHAR
                if (tableExists && columnUsesEnum) {
                    System.out.println("Колонка role использует ENUM, временно меняю на VARCHAR...");
                    try {
                        stmt.execute("ALTER TABLE users ALTER COLUMN role TYPE VARCHAR(20) USING role::text");
                    } catch (SQLException e) {
                        System.out.println("Не удалось изменить тип колонки: " + e.getMessage());
                    }
                }
                
                // Удаляем старый ENUM, если существует
                try {
                    stmt.execute("DROP TYPE IF EXISTS user_role CASCADE");
                    System.out.println("Старый ENUM user_role удален");
                } catch (SQLException e) {
                    // Игнорируем ошибки
                }
                
                // Создаем новый ENUM с нужными значениями
                stmt.execute("CREATE TYPE user_role AS ENUM ('SUPERADMIN', 'MANAGER', 'WAREHOUSE_KEEPER')");
                System.out.println("ENUM user_role создан с значениями: SUPERADMIN, MANAGER, WAREHOUSE_KEEPER");
                
            } catch (SQLException e) {
                System.err.println("Ошибка при создании ENUM user_role: " + e.getMessage());
                // Продолжаем работу
            }
            
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS products (
                    id SERIAL PRIMARY KEY,
                    name VARCHAR(255) NOT NULL,
                    description TEXT,
                    price DECIMAL(10, 2) NOT NULL,
                    quantity INTEGER NOT NULL DEFAULT 0,
                    unit VARCHAR(50) NOT NULL DEFAULT 'шт'
                )
                """);
            
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS suppliers (
                    id SERIAL PRIMARY KEY,
                    name VARCHAR(255) NOT NULL,
                    contact_person VARCHAR(255),
                    phone VARCHAR(50),
                    email VARCHAR(255),
                    address TEXT
                )
                """);
            
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS clients (
                    id SERIAL PRIMARY KEY,
                    name VARCHAR(255) NOT NULL,
                    contact_person VARCHAR(255),
                    phone VARCHAR(50),
                    email VARCHAR(255),
                    address TEXT
                )
                """);
            
            stmt.execute("""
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
                )
                """);
            
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id SERIAL PRIMARY KEY,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    password VARCHAR(255) NOT NULL,
                    role user_role NOT NULL DEFAULT 'WAREHOUSE_KEEPER',
                    full_name VARCHAR(255),
                    email VARCHAR(255),
                    phone VARCHAR(50)
                )
                """);
            
            addMissingColumns(connection);
            
            try {
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_products_name ON products(name)");
            } catch (SQLException e) {
            }
            
            try {
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_warehouse_operations_date ON warehouse_operations(operation_date)");
            } catch (SQLException e) {
            }
            
            try {
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_warehouse_operations_product ON warehouse_operations(product_id)");
            } catch (SQLException e) {
            }
            
            insertTestData(connection);
        }
    }
    
    private static void insertAdminUser(Connection connection) throws SQLException {
        System.out.println("=== Начало проверки пользователя superadmin ===");
        
        try {
            try (var checkStmt = connection.prepareStatement("SELECT id, COALESCE(password_hash, password) as password_hash FROM users WHERE username = 'superadmin'")) {
                var rs = checkStmt.executeQuery();
                if (rs.next()) {
                    Long userId = rs.getLong("id");
                    String existingPassword = rs.getString("password_hash");
                    System.out.println("Пользователь superadmin уже существует (ID: " + userId + ")");
                    
                    if (existingPassword == null || existingPassword.isEmpty()) {
                        System.out.println("Пароль пустой, обновляю...");
                        updateAdminPassword(connection, userId);
                    } else if (!existingPassword.startsWith("$2a$") && !existingPassword.startsWith("$2b$")) {
                        System.out.println("Пароль не в формате BCrypt, обновляю...");
                        updateAdminPassword(connection, userId);
                    } else {
                        System.out.println("Пароль в формате BCrypt, проверяю...");
                        boolean matches = PasswordUtil.matches("superadmin", existingPassword);
                        if (!matches) {
                            System.out.println("Пароль не совпадает с 'superadmin', обновляю...");
                            updateAdminPassword(connection, userId);
                        } else {
                            System.out.println("Пароль совпадает, все в порядке");
                        }
                    }
                    System.out.println("=== Конец проверки пользователя superadmin ===");
                    return;
                }
            }
            
            System.out.println("Пользователь superadmin не найден, создаю нового...");
            String hashedPassword = PasswordUtil.hashPassword("superadmin");
            System.out.println("Хеш пароля сгенерирован (первые 30 символов): " + hashedPassword.substring(0, Math.min(30, hashedPassword.length())) + "...");
            
            try (var stmt = connection.prepareStatement(
                    "INSERT INTO users (username, password, password_hash, role, full_name, email) VALUES (?, ?, ?, CAST(? AS user_role), ?, ?)")) {
                stmt.setString(1, "superadmin");
                String plainPassword = "superadmin";
                // Храним открытый пароль в колонке password
                stmt.setString(2, plainPassword);
                // Храним хеш в password_hash для аутентификации
                stmt.setString(3, hashedPassword);
                stmt.setString(4, "SUPERADMIN");
                stmt.setString(5, "Супер Администратор");
                stmt.setString(6, "admin@warehouse.local");
                int rowsAffected = stmt.executeUpdate();
                System.out.println("INSERT выполнен, затронуто строк: " + rowsAffected);
                System.out.println("✓ Пользователь superadmin создан автоматически (логин: superadmin, пароль: superadmin)");
            } catch (SQLException e) {
                System.err.println("✗ Ошибка создания пользователя superadmin: " + e.getMessage());
                System.err.println("SQL State: " + e.getSQLState());
                e.printStackTrace();
                throw e;
            }
        } catch (Exception e) {
            System.err.println("✗ Критическая ошибка при работе с пользователем superadmin: " + e.getMessage());
            e.printStackTrace();
            throw new SQLException("Не удалось создать/обновить пользователя superadmin", e);
        }
        
        System.out.println("=== Конец проверки пользователя superadmin ===");
    }
    
    private static void updateAdminPassword(Connection connection, Long userId) throws SQLException {
        String hashedPassword = PasswordUtil.hashPassword("superadmin");
        System.out.println("Обновляю пароль superadmin...");
        System.out.println("Новый хеш (первые 30 символов): " + hashedPassword.substring(0, Math.min(30, hashedPassword.length())) + "...");
        
        try (var stmt = connection.prepareStatement(
                "UPDATE users SET password = ?, password_hash = ? WHERE id = ?")) {
            stmt.setString(1, hashedPassword);
            stmt.setString(2, hashedPassword);
            stmt.setLong(3, userId);
            int updated = stmt.executeUpdate();
            if (updated > 0) {
                System.out.println("Пароль superadmin обновлен на 'superadmin'");
            } else {
                System.err.println("Не удалось обновить пароль superadmin");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка обновления пароля superadmin: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void addMissingColumns(Connection connection) throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            String checkColumnSql = """
                SELECT COUNT(*) FROM information_schema.columns 
                WHERE table_name = 'users' AND column_name = ?
                """;
            
            addColumnIfNotExists(connection, "password_hash", "VARCHAR(255) NOT NULL DEFAULT ''");
            
            // Проверяем и мигрируем колонку role на ENUM тип
            try {
                var checkColumn = stmt.executeQuery("""
                    SELECT data_type, udt_name
                    FROM information_schema.columns 
                    WHERE table_name = 'users' AND column_name = 'role'
                    """);
                if (checkColumn.next()) {
                    String dataType = checkColumn.getString("data_type");
                    String udtName = checkColumn.getString("udt_name");
                    
                    // Если колонка VARCHAR, меняем на ENUM
                    if ("character varying".equals(dataType) || "varchar".equals(dataType)) {
                        System.out.println("Мигрирую колонку role с VARCHAR на ENUM...");
                        try {
                            // Обновляем старые значения ролей на новые
                            stmt.execute("UPDATE users SET role = 'SUPERADMIN' WHERE role = 'ADMIN'");
                            
                            // Проверяем, что все существующие значения валидны
                            stmt.execute("""
                                DO $$ 
                                BEGIN
                                    IF EXISTS (
                                        SELECT 1 FROM users 
                                        WHERE role NOT IN ('SUPERADMIN', 'MANAGER', 'WAREHOUSE_KEEPER')
                                    ) THEN
                                        RAISE EXCEPTION 'Найдены недопустимые значения ролей: %', (SELECT string_agg(DISTINCT role, ', ') FROM users WHERE role NOT IN ('SUPERADMIN', 'MANAGER', 'WAREHOUSE_KEEPER'));
                                    END IF;
                                END $$;
                                """);
                            
                            // Меняем тип на ENUM
                            stmt.execute("ALTER TABLE users ALTER COLUMN role TYPE user_role USING role::user_role");
                            System.out.println("Колонка role успешно мигрирована на ENUM");
                        } catch (SQLException e) {
                            System.err.println("Ошибка миграции колонки role: " + e.getMessage());
                            // Продолжаем работу, колонка останется VARCHAR
                        }
                    } else if (!"user_role".equals(udtName)) {
                        System.out.println("Колонка role имеет тип: " + dataType + ", пытаюсь изменить на ENUM...");
                        try {
                            stmt.execute("ALTER TABLE users ALTER COLUMN role TYPE user_role USING role::text::user_role");
                        } catch (SQLException e) {
                            System.err.println("Не удалось изменить тип колонки role: " + e.getMessage());
                        }
                    }
                }
            } catch (SQLException e) {
                System.out.println("Ошибка при проверке колонки role: " + e.getMessage());
            }
            
            addColumnIfNotExists(connection, "full_name", "VARCHAR(255)");
            addColumnIfNotExists(connection, "email", "VARCHAR(255)");
            addColumnIfNotExists(connection, "phone", "VARCHAR(50)");
            
            try (var checkStmt = connection.prepareStatement(checkColumnSql)) {
                checkStmt.setString(1, "password_hash");
                var rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    try {
                        stmt.execute("ALTER TABLE users ALTER COLUMN password_hash DROP DEFAULT");
                    } catch (SQLException e) {
                    }
                }
            }
        }
    }
    
    private static void addColumnIfNotExists(Connection connection, String columnName, String columnDefinition) {
        try (Statement stmt = connection.createStatement()) {
            String checkSql = String.format("""
                SELECT COUNT(*) FROM information_schema.columns 
                WHERE table_name = 'users' AND column_name = '%s'
                """, columnName);
            
            var rs = stmt.executeQuery(checkSql);
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute(String.format("ALTER TABLE users ADD COLUMN %s %s", columnName, columnDefinition));
                System.out.println("Добавлена колонка: " + columnName);
            }
        } catch (SQLException e) {
            System.out.println("Ошибка при добавлении колонки " + columnName + ": " + e.getMessage());
        }
    }
    
    private static void insertTestData(Connection connection) throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            var countResult = stmt.executeQuery("SELECT COUNT(*) FROM suppliers");
            countResult.next();
            if (countResult.getInt(1) > 0) {
                return; // Данные уже есть
            }
            
            stmt.execute("""
                INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES
                ('ООО "Поставщик 1"', 'Иванов Иван', '+7 (999) 123-45-67', 'supplier1@example.com', 'г. Москва, ул. Примерная, д. 1'),
                ('ООО "Поставщик 2"', 'Петров Петр', '+7 (999) 234-56-78', 'supplier2@example.com', 'г. Санкт-Петербург, ул. Тестовая, д. 2')
                """);
            
            stmt.execute("""
                INSERT INTO clients (name, contact_person, phone, email, address) VALUES
                ('ООО "Клиент 1"', 'Сидоров Сидор', '+7 (999) 345-67-89', 'client1@example.com', 'г. Москва, ул. Покупательская, д. 10'),
                ('ООО "Клиент 2"', 'Кузнецов Кузьма', '+7 (999) 456-78-90', 'client2@example.com', 'г. Екатеринбург, ул. Закупочная, д. 20')
                """);
            
            stmt.execute("""
                INSERT INTO products (name, description, price, quantity, unit) VALUES
                ('Товар 1', 'Описание товара 1', 1000.00, 50, 'шт'),
                ('Товар 2', 'Описание товара 2', 2500.50, 30, 'шт'),
                ('Товар 3', 'Описание товара 3', 500.00, 100, 'кг'),
                ('Товар 4', 'Описание товара 4', 1500.75, 25, 'м')
                """);
            
            System.out.println("Тестовые данные успешно добавлены");
        } catch (SQLException e) {
            System.out.println("Тестовые данные не добавлены (возможно, уже существуют)");
        }
    }
}


