package org.example.model;

import java.time.LocalDateTime;

public class WarehouseOperation {
    private Long id;
    private String operationType; // "INCOME" - приход, "OUTCOME" - расход
    private Long productId;
    private String productName; // для удобства отображения
    private Integer quantity;
    private LocalDateTime operationDate;
    private Long supplierId; // для прихода
    private String supplierName; // для удобства отображения
    private Long clientId; // для расхода
    private String clientName; // для удобства отображения

    public WarehouseOperation() {
    }

    public WarehouseOperation(Long id, String operationType, Long productId, String productName, 
                             Integer quantity, LocalDateTime operationDate, Long supplierId, 
                             String supplierName, Long clientId, String clientName) {
        this.id = id;
        this.operationType = operationType;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.operationDate = operationDate;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.clientId = clientId;
        this.clientName = clientName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getOperationDate() {
        return operationDate;
    }

    public void setOperationDate(LocalDateTime operationDate) {
        this.operationDate = operationDate;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    @Override
    public String toString() {
        return "WarehouseOperation{" +
                "id=" + id +
                ", operationType='" + operationType + '\'' +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", operationDate=" + operationDate +
                ", supplierId=" + supplierId +
                ", supplierName='" + supplierName + '\'' +
                ", clientId=" + clientId +
                ", clientName='" + clientName + '\'' +
                '}';
    }
}


