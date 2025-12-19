package org.example.dao;

import org.example.db.DatabaseConnection;
import org.example.model.User;
import org.example.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private final Connection connection;

    public UserDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<User> getAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, username, password, COALESCE(password_hash, password) as password_hash, role, full_name, email, phone FROM users ORDER BY id";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    public User getById(Long id) throws SQLException {
        String sql = "SELECT id, username, password, COALESCE(password_hash, password) as password_hash, role, full_name, email, phone FROM users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    public User getByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password, COALESCE(password_hash, password) as password_hash, role, full_name, email, phone FROM users WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    public boolean authenticate(String username, String password) throws SQLException {
        // Получаем пользователя с password_hash для проверки
        String sql = "SELECT id, username, password, COALESCE(password_hash, password) as password_hash, role, full_name, email, phone FROM users WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Пользователь не найден: " + username);
                    return false;
                }
                
                String storedPasswordHash = rs.getString("password_hash");
                if (storedPasswordHash == null || storedPasswordHash.isEmpty()) {
                    System.out.println("Пароль пользователя пустой: " + username);
                    return false;
                }
                
                System.out.println("Проверка пароля для пользователя: " + username);
                System.out.println("Хранимый хеш (первые 20 символов): " + (storedPasswordHash.length() > 20 ? storedPasswordHash.substring(0, 20) + "..." : storedPasswordHash));
                System.out.println("Формат хеша: " + (storedPasswordHash.startsWith("$2") ? "BCrypt" : "Другой формат"));
                
                boolean matches = PasswordUtil.matches(password, storedPasswordHash);
                if (!matches) {
                    System.out.println("Пароль не совпадает для пользователя: " + username);
                    System.out.println("Попытка входа с паролем: " + password);
                } else {
                    System.out.println("Пароль совпал для пользователя: " + username);
                }
                return matches;
            }
        }
    }

    public void create(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password, password_hash, role, full_name, email, phone) VALUES (?, ?, ?, CAST(? AS user_role), ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            String plainPassword = user.getPassword();
            // Храним открытый пароль в колонке password для отображения суперадмину
            stmt.setString(2, plainPassword);
            // Храним хеш в password_hash для аутентификации
            String hashedPassword = plainPassword.startsWith("$2a$") || plainPassword.startsWith("$2b$")
                ? plainPassword 
                : PasswordUtil.hashPassword(plainPassword);
            stmt.setString(3, hashedPassword);
            stmt.setString(4, user.getRole());
            stmt.setString(5, user.getFullName());
            stmt.setString(6, user.getEmail());
            stmt.setString(7, user.getPhone());
            stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getLong(1));
                }
            }
        }
    }

    public void update(User user) throws SQLException {
        String sql = "UPDATE users SET username = ?, password = ?, password_hash = ?, role = CAST(? AS user_role), full_name = ?, email = ?, phone = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            String plainPassword = user.getPassword();
            // Храним открытый пароль в колонке password для отображения суперадмину
            stmt.setString(2, plainPassword);
            // Храним хеш в password_hash для аутентификации
            String hashedPassword = plainPassword.startsWith("$2a$") || plainPassword.startsWith("$2b$")
                ? plainPassword 
                : PasswordUtil.hashPassword(plainPassword);
            stmt.setString(3, hashedPassword);
            stmt.setString(4, user.getRole());
            stmt.setString(5, user.getFullName());
            stmt.setString(6, user.getEmail());
            stmt.setString(7, user.getPhone());
            stmt.setLong(8, user.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
        // Пересчитываем ID после удаления
        org.example.util.IdReindexer.reindexUsers();
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        // Возвращаем открытый пароль из колонки password для отображения
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        return user;
    }
}

