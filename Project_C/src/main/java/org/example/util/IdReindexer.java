package org.example.util;

import org.example.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Утилита для пересчета ID в таблицах после удаления записей
 */
public class IdReindexer {
    
    /**
     * Пересчитывает ID в таблице products и обновляет связанные записи
     */
    public static void reindexProducts() throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        if (connection == null) {
            throw new SQLException("Не удалось получить подключение к базе данных");
        }
        
        try {
            connection.setAutoCommit(false);
            
            // Получаем все продукты с их текущими ID
            List<Map<String, Object>> products = new ArrayList<>();
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, name, description, price, quantity, unit FROM products ORDER BY id")) {
                while (rs.next()) {
                    Map<String, Object> product = new HashMap<>();
                    product.put("oldId", rs.getLong("id"));
                    product.put("name", rs.getString("name"));
                    product.put("description", rs.getString("description"));
                    product.put("price", rs.getBigDecimal("price"));
                    product.put("quantity", rs.getInt("quantity"));
                    product.put("unit", rs.getString("unit"));
                    products.add(product);
                }
            }
            
            System.out.println("Пересчет ID товаров: найдено " + products.size() + " товаров");
            
            if (products.isEmpty()) {
                // Если нет продуктов, просто сбрасываем последовательность
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("TRUNCATE TABLE products RESTART IDENTITY CASCADE");
                }
                connection.commit();
                System.out.println("Таблица товаров пуста, последовательность сброшена");
                return;
            }
            
            // Создаем временную таблицу для маппинга старых ID на новые
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("CREATE TEMP TABLE product_id_mapping (old_id BIGINT, new_id BIGINT)");
            }
            
            // Заполняем маппинг
            int newId = 1;
            for (Map<String, Object> product : products) {
                Long oldId = (Long) product.get("oldId");
                try (PreparedStatement stmt = connection.prepareStatement(
                        "INSERT INTO product_id_mapping (old_id, new_id) VALUES (?, ?)")) {
                    stmt.setLong(1, oldId);
                    stmt.setInt(2, newId);
                    stmt.executeUpdate();
                    product.put("newId", (long) newId);
                    System.out.println("Маппинг ID товара: " + oldId + " -> " + newId);
                    newId++;
                }
            }
            
            // Обновляем внешние ключи в warehouse_operations
            try (Statement stmt = connection.createStatement()) {
                int updated = stmt.executeUpdate("""
                    UPDATE warehouse_operations wo
                    SET product_id = m.new_id
                    FROM product_id_mapping m
                    WHERE wo.product_id = m.old_id
                    """);
                System.out.println("Обновлено ссылок в операциях: " + updated);
            }
            
            // Удаляем все продукты
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("DELETE FROM products");
            }
            
            // Вставляем продукты с новыми ID
            for (Map<String, Object> product : products) {
                try (PreparedStatement stmt = connection.prepareStatement(
                        "INSERT INTO products (id, name, description, price, quantity, unit) VALUES (?, ?, ?, ?, ?, ?)")) {
                    stmt.setLong(1, (Long) product.get("newId"));
                    stmt.setString(2, (String) product.get("name"));
                    stmt.setString(3, (String) product.get("description"));
                    stmt.setObject(4, product.get("price"));
                    stmt.setInt(5, (Integer) product.get("quantity"));
                    stmt.setString(6, (String) product.get("unit"));
                    stmt.executeUpdate();
                }
            }
            
            System.out.println("Товары вставлены с новыми ID");
            
            // Сбрасываем последовательность
            try (Statement stmt = connection.createStatement()) {
                ResultSet rs = stmt.executeQuery("SELECT MAX(id) FROM products");
                if (rs.next() && rs.getObject(1) != null) {
                    long maxId = rs.getLong(1);
                    stmt.execute("SELECT setval('products_id_seq', " + maxId + ", true)");
                    System.out.println("Последовательность установлена на: " + maxId);
                } else {
                    stmt.execute("SELECT setval('products_id_seq', 1, false)");
                    System.out.println("Последовательность сброшена на 1");
                }
            }
            
            connection.commit();
            System.out.println("Пересчет ID товаров завершен успешно");
        } catch (SQLException e) {
            connection.rollback();
            System.err.println("Ошибка при пересчете ID товаров: " + e.getMessage());
            e.printStackTrace();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
    
    /**
     * Пересчитывает ID в таблице suppliers и обновляет связанные записи
     */
    public static void reindexSuppliers() throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        if (connection == null) {
            throw new SQLException("Не удалось получить подключение к базе данных");
        }
        
        try {
            connection.setAutoCommit(false);
            
            // Получаем всех поставщиков
            List<Map<String, Object>> suppliers = new ArrayList<>();
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, name, contact_person, phone, email, address FROM suppliers ORDER BY id")) {
                while (rs.next()) {
                    Map<String, Object> supplier = new HashMap<>();
                    supplier.put("oldId", rs.getLong("id"));
                    supplier.put("name", rs.getString("name"));
                    supplier.put("contactPerson", rs.getString("contact_person"));
                    supplier.put("phone", rs.getString("phone"));
                    supplier.put("email", rs.getString("email"));
                    supplier.put("address", rs.getString("address"));
                    suppliers.add(supplier);
                }
            }
            
            if (suppliers.isEmpty()) {
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("TRUNCATE TABLE suppliers RESTART IDENTITY CASCADE");
                }
                connection.commit();
                return;
            }
            
            // Создаем временную таблицу для маппинга
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("CREATE TEMP TABLE supplier_id_mapping (old_id BIGINT, new_id BIGINT)");
            }
            
            // Заполняем маппинг
            int newId = 1;
            for (Map<String, Object> supplier : suppliers) {
                try (PreparedStatement stmt = connection.prepareStatement(
                        "INSERT INTO supplier_id_mapping (old_id, new_id) VALUES (?, ?)")) {
                    stmt.setLong(1, (Long) supplier.get("oldId"));
                    stmt.setInt(2, newId);
                    stmt.executeUpdate();
                    supplier.put("newId", (long) newId);
                    newId++;
                }
            }
            
            // Обновляем внешние ключи в warehouse_operations
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("""
                    UPDATE warehouse_operations wo
                    SET supplier_id = m.new_id
                    FROM supplier_id_mapping m
                    WHERE wo.supplier_id = m.old_id
                    """);
            }
            
            // Удаляем всех поставщиков
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("DELETE FROM suppliers");
            }
            
            // Вставляем поставщиков с новыми ID
            for (Map<String, Object> supplier : suppliers) {
                try (PreparedStatement stmt = connection.prepareStatement(
                        "INSERT INTO suppliers (id, name, contact_person, phone, email, address) VALUES (?, ?, ?, ?, ?, ?)")) {
                    stmt.setLong(1, (Long) supplier.get("newId"));
                    stmt.setString(2, (String) supplier.get("name"));
                    stmt.setString(3, (String) supplier.get("contactPerson"));
                    stmt.setString(4, (String) supplier.get("phone"));
                    stmt.setString(5, (String) supplier.get("email"));
                    stmt.setString(6, (String) supplier.get("address"));
                    stmt.executeUpdate();
                }
            }
            
            // Сбрасываем последовательность
            try (Statement stmt = connection.createStatement()) {
                ResultSet rs = stmt.executeQuery("SELECT MAX(id) FROM suppliers");
                if (rs.next() && rs.getObject(1) != null) {
                    long maxId = rs.getLong(1);
                    stmt.execute("SELECT setval('suppliers_id_seq', " + maxId + ", true)");
                } else {
                    stmt.execute("SELECT setval('suppliers_id_seq', 1, false)");
                }
            }
            
            // Удаляем временную таблицу
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("DROP TABLE IF EXISTS supplier_id_mapping");
            }
            
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
    
    /**
     * Пересчитывает ID в таблице clients и обновляет связанные записи
     */
    public static void reindexClients() throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        if (connection == null) {
            throw new SQLException("Не удалось получить подключение к базе данных");
        }
        
        try {
            connection.setAutoCommit(false);
            
            // Получаем всех клиентов
            List<Map<String, Object>> clients = new ArrayList<>();
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, name, contact_person, phone, email, address FROM clients ORDER BY id")) {
                while (rs.next()) {
                    Map<String, Object> client = new HashMap<>();
                    client.put("oldId", rs.getLong("id"));
                    client.put("name", rs.getString("name"));
                    client.put("contactPerson", rs.getString("contact_person"));
                    client.put("phone", rs.getString("phone"));
                    client.put("email", rs.getString("email"));
                    client.put("address", rs.getString("address"));
                    clients.add(client);
                }
            }
            
            if (clients.isEmpty()) {
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("TRUNCATE TABLE clients RESTART IDENTITY CASCADE");
                }
                connection.commit();
                return;
            }
            
            // Создаем временную таблицу для маппинга
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("CREATE TEMP TABLE client_id_mapping (old_id BIGINT, new_id BIGINT)");
            }
            
            // Заполняем маппинг
            int newId = 1;
            for (Map<String, Object> client : clients) {
                try (PreparedStatement stmt = connection.prepareStatement(
                        "INSERT INTO client_id_mapping (old_id, new_id) VALUES (?, ?)")) {
                    stmt.setLong(1, (Long) client.get("oldId"));
                    stmt.setInt(2, newId);
                    stmt.executeUpdate();
                    client.put("newId", (long) newId);
                    newId++;
                }
            }
            
            // Обновляем внешние ключи в warehouse_operations
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("""
                    UPDATE warehouse_operations wo
                    SET client_id = m.new_id
                    FROM client_id_mapping m
                    WHERE wo.client_id = m.old_id
                    """);
            }
            
            // Удаляем всех клиентов
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("DELETE FROM clients");
            }
            
            // Вставляем клиентов с новыми ID
            for (Map<String, Object> client : clients) {
                try (PreparedStatement stmt = connection.prepareStatement(
                        "INSERT INTO clients (id, name, contact_person, phone, email, address) VALUES (?, ?, ?, ?, ?, ?)")) {
                    stmt.setLong(1, (Long) client.get("newId"));
                    stmt.setString(2, (String) client.get("name"));
                    stmt.setString(3, (String) client.get("contactPerson"));
                    stmt.setString(4, (String) client.get("phone"));
                    stmt.setString(5, (String) client.get("email"));
                    stmt.setString(6, (String) client.get("address"));
                    stmt.executeUpdate();
                }
            }
            
            // Сбрасываем последовательность
            try (Statement stmt = connection.createStatement()) {
                ResultSet rs = stmt.executeQuery("SELECT MAX(id) FROM clients");
                if (rs.next() && rs.getObject(1) != null) {
                    long maxId = rs.getLong(1);
                    stmt.execute("SELECT setval('clients_id_seq', " + maxId + ", true)");
                } else {
                    stmt.execute("SELECT setval('clients_id_seq', 1, false)");
                }
            }
            
            // Удаляем временную таблицу
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("DROP TABLE IF EXISTS client_id_mapping");
            }
            
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
    
    /**
     * Пересчитывает ID в таблице warehouse_operations
     */
    public static void reindexOperations() throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        if (connection == null) {
            throw new SQLException("Не удалось получить подключение к базе данных");
        }
        
        try {
            connection.setAutoCommit(false);
            
            // Получаем все операции
            List<Map<String, Object>> operations = new ArrayList<>();
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, operation_type, product_id, quantity, operation_date, supplier_id, client_id FROM warehouse_operations ORDER BY id")) {
                while (rs.next()) {
                    Map<String, Object> operation = new HashMap<>();
                    operation.put("oldId", rs.getLong("id"));
                    operation.put("operationType", rs.getString("operation_type"));
                    operation.put("productId", rs.getLong("product_id"));
                    operation.put("quantity", rs.getInt("quantity"));
                    operation.put("operationDate", rs.getTimestamp("operation_date"));
                    Object supplierId = rs.getObject("supplier_id");
                    operation.put("supplierId", supplierId);
                    Object clientId = rs.getObject("client_id");
                    operation.put("clientId", clientId);
                    operations.add(operation);
                }
            }
            
            if (operations.isEmpty()) {
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("TRUNCATE TABLE warehouse_operations RESTART IDENTITY CASCADE");
                }
                connection.commit();
                return;
            }
            
            // Удаляем все операции
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("DELETE FROM warehouse_operations");
            }
            
            // Вставляем операции с новыми ID
            int newId = 1;
            for (Map<String, Object> operation : operations) {
                try (PreparedStatement stmt = connection.prepareStatement(
                        "INSERT INTO warehouse_operations (id, operation_type, product_id, quantity, operation_date, supplier_id, client_id) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                    stmt.setLong(1, newId);
                    stmt.setString(2, (String) operation.get("operationType"));
                    stmt.setLong(3, (Long) operation.get("productId"));
                    stmt.setInt(4, (Integer) operation.get("quantity"));
                    stmt.setTimestamp(5, (java.sql.Timestamp) operation.get("operationDate"));
                    Object supplierId = operation.get("supplierId");
                    if (supplierId != null) {
                        stmt.setLong(6, (Long) supplierId);
                    } else {
                        stmt.setNull(6, java.sql.Types.BIGINT);
                    }
                    Object clientId = operation.get("clientId");
                    if (clientId != null) {
                        stmt.setLong(7, (Long) clientId);
                    } else {
                        stmt.setNull(7, java.sql.Types.BIGINT);
                    }
                    stmt.executeUpdate();
                    newId++;
                }
            }
            
            // Сбрасываем последовательность
            try (Statement stmt = connection.createStatement()) {
                ResultSet rs = stmt.executeQuery("SELECT MAX(id) FROM warehouse_operations");
                if (rs.next() && rs.getObject(1) != null) {
                    long maxId = rs.getLong(1);
                    stmt.execute("SELECT setval('warehouse_operations_id_seq', " + maxId + ", true)");
                } else {
                    stmt.execute("SELECT setval('warehouse_operations_id_seq', 1, false)");
                }
            }
            
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
    
    /**
     * Пересчитывает ID в таблице users
     * Суперадмин всегда получает ID = 1, остальные по порядку
     */
    public static void reindexUsers() throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        if (connection == null) {
            throw new SQLException("Не удалось получить подключение к базе данных");
        }
        
        try {
            connection.setAutoCommit(false);
            
            // Получаем всех пользователей, отдельно суперадмина
            List<Map<String, Object>> users = new ArrayList<>();
            Map<String, Object> superAdmin = null;
            
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, username, password, password_hash, role, full_name, email, phone FROM users ORDER BY id")) {
                while (rs.next()) {
                    Map<String, Object> user = new HashMap<>();
                    user.put("oldId", rs.getLong("id"));
                    user.put("username", rs.getString("username"));
                    user.put("password", rs.getString("password"));
                    user.put("passwordHash", rs.getString("password_hash"));
                    user.put("role", rs.getString("role"));
                    user.put("fullName", rs.getString("full_name"));
                    user.put("email", rs.getString("email"));
                    user.put("phone", rs.getString("phone"));
                    
                    // Отделяем суперадмина
                    if ("superadmin".equals(rs.getString("username")) || "SUPERADMIN".equals(rs.getString("role"))) {
                        superAdmin = user;
                    } else {
                        users.add(user);
                    }
                }
            }
            
            if (superAdmin == null && users.isEmpty()) {
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("TRUNCATE TABLE users RESTART IDENTITY CASCADE");
                }
                connection.commit();
                return;
            }
            
            // Удаляем всех пользователей
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("DELETE FROM users");
            }
            
            // Вставляем суперадмина с ID = 1
            if (superAdmin != null) {
                try (PreparedStatement stmt = connection.prepareStatement(
                        "INSERT INTO users (id, username, password, password_hash, role, full_name, email, phone) VALUES (?, ?, ?, ?, CAST(? AS user_role), ?, ?, ?)")) {
                    stmt.setLong(1, 1);
                    stmt.setString(2, (String) superAdmin.get("username"));
                    stmt.setString(3, (String) superAdmin.get("password"));
                    stmt.setString(4, (String) superAdmin.get("passwordHash"));
                    stmt.setString(5, (String) superAdmin.get("role"));
                    stmt.setString(6, (String) superAdmin.get("fullName"));
                    stmt.setString(7, (String) superAdmin.get("email"));
                    stmt.setString(8, (String) superAdmin.get("phone"));
                    stmt.executeUpdate();
                }
            }
            
            // Вставляем остальных пользователей с ID начиная с 2
            int newId = 2;
            for (Map<String, Object> user : users) {
                try (PreparedStatement stmt = connection.prepareStatement(
                        "INSERT INTO users (id, username, password, password_hash, role, full_name, email, phone) VALUES (?, ?, ?, ?, CAST(? AS user_role), ?, ?, ?)")) {
                    stmt.setLong(1, newId);
                    stmt.setString(2, (String) user.get("username"));
                    stmt.setString(3, (String) user.get("password"));
                    stmt.setString(4, (String) user.get("passwordHash"));
                    stmt.setString(5, (String) user.get("role"));
                    stmt.setString(6, (String) user.get("fullName"));
                    stmt.setString(7, (String) user.get("email"));
                    stmt.setString(8, (String) user.get("phone"));
                    stmt.executeUpdate();
                    newId++;
                }
            }
            
            // Сбрасываем последовательность
            try (Statement stmt = connection.createStatement()) {
                ResultSet rs = stmt.executeQuery("SELECT MAX(id) FROM users");
                if (rs.next() && rs.getObject(1) != null) {
                    long maxId = rs.getLong(1);
                    stmt.execute("SELECT setval('users_id_seq', " + maxId + ", true)");
                } else {
                    stmt.execute("SELECT setval('users_id_seq', 1, false)");
                }
            }
            
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
}

