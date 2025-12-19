package org.example.dao;

import org.example.db.DatabaseConnection;
import org.example.model.WarehouseOperation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WarehouseOperationDAO {
    private final Connection connection;

    public WarehouseOperationDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<WarehouseOperation> getAll() throws SQLException {
        List<WarehouseOperation> operations = new ArrayList<>();
        String sql = """
            SELECT wo.*, p.name as product_name, 
                   s.name as supplier_name, c.name as client_name
            FROM warehouse_operations wo
            LEFT JOIN products p ON wo.product_id = p.id
            LEFT JOIN suppliers s ON wo.supplier_id = s.id
            LEFT JOIN clients c ON wo.client_id = c.id
            ORDER BY wo.id ASC
            """;
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                operations.add(mapResultSetToOperation(rs));
            }
        }
        return operations;
    }

    public WarehouseOperation getById(Long id) throws SQLException {
        String sql = """
            SELECT wo.*, p.name as product_name, 
                   s.name as supplier_name, c.name as client_name
            FROM warehouse_operations wo
            LEFT JOIN products p ON wo.product_id = p.id
            LEFT JOIN suppliers s ON wo.supplier_id = s.id
            LEFT JOIN clients c ON wo.client_id = c.id
            WHERE wo.id = ?
            """;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToOperation(rs);
                }
            }
        }
        return null;
    }

    public void create(WarehouseOperation operation) throws SQLException {
        String sql = "INSERT INTO warehouse_operations (operation_type, product_id, quantity, operation_date, supplier_id, client_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, operation.getOperationType());
            stmt.setLong(2, operation.getProductId());
            stmt.setInt(3, operation.getQuantity());
            stmt.setTimestamp(4, Timestamp.valueOf(operation.getOperationDate()));
            stmt.setObject(5, operation.getSupplierId(), Types.BIGINT);
            stmt.setObject(6, operation.getClientId(), Types.BIGINT);
            stmt.executeUpdate();
            
            // Обновляем количество товара на складе
            updateProductQuantity(operation);
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    operation.setId(generatedKeys.getLong(1));
                }
            }
        }
    }

    private void updateProductQuantity(WarehouseOperation operation) throws SQLException {
        String sql = "UPDATE products SET quantity = quantity + ? WHERE id = ?";
        if ("OUTCOME".equals(operation.getOperationType())) {
            sql = "UPDATE products SET quantity = quantity - ? WHERE id = ?";
        }
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, operation.getQuantity());
            stmt.setLong(2, operation.getProductId());
            stmt.executeUpdate();
        }
    }

    public void update(WarehouseOperation operation) throws SQLException {
        // Получаем старую операцию для отката изменений количества
        WarehouseOperation oldOperation = getById(operation.getId());
        if (oldOperation == null) {
            throw new SQLException("Операция не найдена");
        }
        
        // Откатываем изменения количества товара от старой операции
        String rollbackSql = "UPDATE products SET quantity = quantity - ? WHERE id = ?";
        if ("OUTCOME".equals(oldOperation.getOperationType())) {
            rollbackSql = "UPDATE products SET quantity = quantity + ? WHERE id = ?";
        }
        try (PreparedStatement stmt = connection.prepareStatement(rollbackSql)) {
            stmt.setInt(1, oldOperation.getQuantity());
            stmt.setLong(2, oldOperation.getProductId());
            stmt.executeUpdate();
        }
        
        // Обновляем операцию
        String sql = "UPDATE warehouse_operations SET operation_type = ?, product_id = ?, quantity = ?, operation_date = ?, supplier_id = ?, client_id = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, operation.getOperationType());
            stmt.setLong(2, operation.getProductId());
            stmt.setInt(3, operation.getQuantity());
            stmt.setTimestamp(4, Timestamp.valueOf(operation.getOperationDate()));
            stmt.setObject(5, operation.getSupplierId(), Types.BIGINT);
            stmt.setObject(6, operation.getClientId(), Types.BIGINT);
            stmt.setLong(7, operation.getId());
            stmt.executeUpdate();
        }
        
        // Применяем новые изменения количества товара
        updateProductQuantity(operation);
    }

    public void delete(Long id) throws SQLException {
        // Получаем операцию перед удалением для восстановления количества
        WarehouseOperation operation = getById(id);
        if (operation != null) {
            String sql = "DELETE FROM warehouse_operations WHERE id = ?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setLong(1, id);
                stmt.executeUpdate();
            }
            
            // Восстанавливаем количество товара
            String updateSql = "UPDATE products SET quantity = quantity - ? WHERE id = ?";
            if ("OUTCOME".equals(operation.getOperationType())) {
                updateSql = "UPDATE products SET quantity = quantity + ? WHERE id = ?";
            }
            try (PreparedStatement stmt = connection.prepareStatement(updateSql)) {
                stmt.setInt(1, operation.getQuantity());
                stmt.setLong(2, operation.getProductId());
                stmt.executeUpdate();
            }
            
            // Пересчитываем ID после удаления
            org.example.util.IdReindexer.reindexOperations();
        }
    }

    private WarehouseOperation mapResultSetToOperation(ResultSet rs) throws SQLException {
        WarehouseOperation operation = new WarehouseOperation();
        operation.setId(rs.getLong("id"));
        operation.setOperationType(rs.getString("operation_type"));
        operation.setProductId(rs.getLong("product_id"));
        operation.setProductName(rs.getString("product_name"));
        operation.setQuantity(rs.getInt("quantity"));
        Timestamp timestamp = rs.getTimestamp("operation_date");
        operation.setOperationDate(timestamp != null ? timestamp.toLocalDateTime() : null);
        Long supplierId = rs.getLong("supplier_id");
        operation.setSupplierId(rs.wasNull() ? null : supplierId);
        operation.setSupplierName(rs.getString("supplier_name"));
        Long clientId = rs.getLong("client_id");
        operation.setClientId(rs.wasNull() ? null : clientId);
        operation.setClientName(rs.getString("client_name"));
        return operation;
    }
}

