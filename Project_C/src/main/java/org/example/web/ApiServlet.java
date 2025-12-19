package org.example.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.dao.*;
import org.example.model.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class ApiServlet extends HttpServlet {
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();
    private final ProductDAO productDAO = new ProductDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final WarehouseOperationDAO operationDAO = new WarehouseOperationDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        if (!AuthServlet.isAuthenticated(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().print(gson.toJson(new ErrorResponse("Требуется авторизация")));
            return;
        }
        
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        String path = request.getPathInfo();
        if (path == null) {
            path = "";
        }

        try {
            if (path.startsWith("/products")) {
                handleProductsGet(request, response, out);
            } else if (path.startsWith("/suppliers")) {
                handleSuppliersGet(request, response, out);
            } else if (path.startsWith("/clients")) {
                handleClientsGet(request, response, out);
            } else if (path.startsWith("/operations")) {
                handleOperationsGet(request, response, out);
            } else if (path.startsWith("/users")) {
                handleUsersGet(request, response, out);
            } else if (path.equals("/profile")) {
                handleProfileGet(request, response, out);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(gson.toJson(new ErrorResponse("Endpoint not found")));
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(new ErrorResponse("Error: " + e.getMessage())));
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        if (!AuthServlet.isAuthenticated(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().print(gson.toJson(new ErrorResponse("Требуется авторизация")));
            return;
        }
        
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        String path = request.getPathInfo();
        if (path == null) {
            path = "";
        }

        try {
            if (path.startsWith("/products")) {
                handleProductsPost(request, response, out);
            } else if (path.startsWith("/suppliers")) {
                handleSuppliersPost(request, response, out);
            } else if (path.startsWith("/clients")) {
                handleClientsPost(request, response, out);
            } else if (path.startsWith("/operations")) {
                handleOperationsPost(request, response, out);
            } else if (path.startsWith("/users")) {
                handleUsersPost(request, response, out);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(gson.toJson(new ErrorResponse("Endpoint not found")));
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(new ErrorResponse("Error: " + e.getMessage())));
            e.printStackTrace();
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        if (!AuthServlet.isAuthenticated(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().print(gson.toJson(new ErrorResponse("Требуется авторизация")));
            return;
        }
        
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        String path = request.getPathInfo();
        if (path == null) {
            path = "";
        }

        try {
            if (path.startsWith("/products")) {
                handleProductsPut(request, response, out);
            } else if (path.startsWith("/suppliers")) {
                handleSuppliersPut(request, response, out);
            } else if (path.startsWith("/clients")) {
                handleClientsPut(request, response, out);
            } else if (path.startsWith("/operations")) {
                handleOperationsPut(request, response, out);
            } else if (path.startsWith("/users")) {
                handleUsersPut(request, response, out);
            } else if (path.equals("/profile")) {
                handleProfilePut(request, response, out);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(gson.toJson(new ErrorResponse("Endpoint not found")));
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(new ErrorResponse("Error: " + e.getMessage())));
            e.printStackTrace();
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        if (!AuthServlet.isAuthenticated(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().print(gson.toJson(new ErrorResponse("Требуется авторизация")));
            return;
        }
        
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        String path = request.getPathInfo();
        if (path == null) {
            path = "";
        }

        try {
            if (path.startsWith("/products")) {
                handleProductsDelete(request, response, out);
            } else if (path.startsWith("/suppliers")) {
                handleSuppliersDelete(request, response, out);
            } else if (path.startsWith("/clients")) {
                handleClientsDelete(request, response, out);
            } else if (path.startsWith("/operations")) {
                handleOperationsDelete(request, response, out);
            } else if (path.startsWith("/users")) {
                handleUsersDelete(request, response, out);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(gson.toJson(new ErrorResponse("Endpoint not found")));
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(new ErrorResponse("Error: " + e.getMessage())));
            e.printStackTrace();
        }
    }

    private void handleProductsGet(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        String path = request.getPathInfo();
        if (path.matches("/products/(\\d+)")) {
            Long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
            Product product = productDAO.getById(id);
            if (product != null) {
                out.print(gson.toJson(product));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(gson.toJson(new ErrorResponse("Product not found")));
            }
        } else {
            List<Product> products = productDAO.getAll();
            out.print(gson.toJson(products));
        }
    }

    private void handleProductsPost(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canManageProducts(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора или кладовщика")));
            return;
        }
        Product product = gson.fromJson(request.getReader(), Product.class);
        productDAO.create(product);
        response.setStatus(HttpServletResponse.SC_CREATED);
        out.print(gson.toJson(product));
    }

    private void handleProductsPut(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canManageProducts(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора или кладовщика")));
            return;
        }
        Product product = gson.fromJson(request.getReader(), Product.class);
        productDAO.update(product);
        out.print(gson.toJson(product));
    }

    private void handleProductsDelete(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canManageProducts(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора или кладовщика")));
            return;
        }
        String path = request.getPathInfo();
        if (path.matches("/products/(\\d+)")) {
            Long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
            productDAO.delete(id);
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("Invalid product ID")));
        }
    }

    private void handleSuppliersGet(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        String path = request.getPathInfo();
        if (path.matches("/suppliers/(\\d+)")) {
            Long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
            Supplier supplier = supplierDAO.getById(id);
            if (supplier != null) {
                out.print(gson.toJson(supplier));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(gson.toJson(new ErrorResponse("Supplier not found")));
            }
        } else {
            List<Supplier> suppliers = supplierDAO.getAll();
            out.print(gson.toJson(suppliers));
        }
    }

    private void handleSuppliersPost(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canManageSuppliers(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора или менеджера")));
            return;
        }
        Supplier supplier = gson.fromJson(request.getReader(), Supplier.class);
        supplierDAO.create(supplier);
        response.setStatus(HttpServletResponse.SC_CREATED);
        out.print(gson.toJson(supplier));
    }

    private void handleSuppliersPut(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canManageSuppliers(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора или менеджера")));
            return;
        }
        Supplier supplier = gson.fromJson(request.getReader(), Supplier.class);
        supplierDAO.update(supplier);
        out.print(gson.toJson(supplier));
    }

    private void handleSuppliersDelete(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canManageSuppliers(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора или менеджера")));
            return;
        }
        String path = request.getPathInfo();
        if (path.matches("/suppliers/(\\d+)")) {
            Long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
            supplierDAO.delete(id);
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("Invalid supplier ID")));
        }
    }

    private void handleClientsGet(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        String path = request.getPathInfo();
        if (path.matches("/clients/(\\d+)")) {
            Long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
            Client client = clientDAO.getById(id);
            if (client != null) {
                out.print(gson.toJson(client));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(gson.toJson(new ErrorResponse("Client not found")));
            }
        } else {
            List<Client> clients = clientDAO.getAll();
            out.print(gson.toJson(clients));
        }
    }

    private void handleClientsPost(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canManageClients(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора или менеджера")));
            return;
        }
        Client client = gson.fromJson(request.getReader(), Client.class);
        clientDAO.create(client);
        response.setStatus(HttpServletResponse.SC_CREATED);
        out.print(gson.toJson(client));
    }

    private void handleClientsPut(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canManageClients(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора или менеджера")));
            return;
        }
        Client client = gson.fromJson(request.getReader(), Client.class);
        clientDAO.update(client);
        out.print(gson.toJson(client));
    }

    private void handleClientsDelete(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canManageClients(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора или менеджера")));
            return;
        }
        String path = request.getPathInfo();
        if (path.matches("/clients/(\\d+)")) {
            Long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
            clientDAO.delete(id);
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("Invalid client ID")));
        }
    }

    private void handleOperationsGet(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        String path = request.getPathInfo();
        if (path.matches("/operations/(\\d+)")) {
            Long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
            WarehouseOperation operation = operationDAO.getById(id);
            if (operation != null) {
                out.print(gson.toJson(operation));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(gson.toJson(new ErrorResponse("Operation not found")));
            }
        } else {
            List<WarehouseOperation> operations = operationDAO.getAll();
            out.print(gson.toJson(operations));
        }
    }

    private void handleOperationsPost(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canCreateOperations(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора или кладовщика")));
            return;
        }
        try {
            StringBuilder json = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    json.append(line);
                }
            }
            
            WarehouseOperation operation = gson.fromJson(json.toString(), WarehouseOperation.class);
            
            if (operation.getOperationType() == null || operation.getOperationType().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(new ErrorResponse("Тип операции обязателен")));
                return;
            }
            
            // Если указано наименование товара, но нет ID - создаем новый товар
            Long productId = operation.getProductId();
            if (productId == null || productId <= 0) {
                if (operation.getProductName() == null || operation.getProductName().trim().isEmpty()) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(gson.toJson(new ErrorResponse("Необходимо указать товар или наименование нового товара")));
                    return;
                }
                
                // Создаем новый товар
                Product newProduct = new Product();
                newProduct.setName(operation.getProductName().trim());
                newProduct.setDescription("");
                newProduct.setPrice(java.math.BigDecimal.ZERO);
                newProduct.setQuantity(0);
                newProduct.setUnit("шт");
                productDAO.create(newProduct);
                productId = newProduct.getId();
                operation.setProductId(productId);
            }
            
            if (operation.getQuantity() == null || operation.getQuantity() <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(new ErrorResponse("Количество должно быть больше нуля")));
                return;
            }
            
            if ("INCOME".equals(operation.getOperationType()) && operation.getSupplierId() == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(new ErrorResponse("Для прихода необходимо указать поставщика")));
                return;
            }
            
            if ("OUTCOME".equals(operation.getOperationType()) && operation.getClientId() == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(new ErrorResponse("Для расхода необходимо указать клиента")));
                return;
            }
            
            if (operation.getOperationDate() == null) {
                operation.setOperationDate(LocalDateTime.now());
            }
            
            operationDAO.create(operation);
            response.setStatus(HttpServletResponse.SC_CREATED);
            out.print(gson.toJson(operation));
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(new ErrorResponse("Ошибка базы данных: " + e.getMessage())));
            e.printStackTrace();
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(new ErrorResponse("Ошибка: " + e.getMessage())));
            e.printStackTrace();
        }
    }

    private void handleOperationsPut(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canEditOperations(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора или кладовщика")));
            return;
        }
        
        StringBuilder json = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
        }
        
        WarehouseOperation operation = gson.fromJson(json.toString(), WarehouseOperation.class);
        
        if (operation.getId() == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("ID операции обязателен")));
            return;
        }
        
        if (operation.getOperationType() == null || operation.getOperationType().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("Тип операции обязателен")));
            return;
        }
        
        // Если указано наименование товара, но нет ID - создаем новый товар
        Long productId = operation.getProductId();
        if (productId == null || productId <= 0) {
            if (operation.getProductName() == null || operation.getProductName().trim().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(new ErrorResponse("Необходимо указать товар или наименование нового товара")));
                return;
            }
            
            // Создаем новый товар
            Product newProduct = new Product();
            newProduct.setName(operation.getProductName().trim());
            newProduct.setDescription("");
            newProduct.setPrice(java.math.BigDecimal.ZERO);
            newProduct.setQuantity(0);
            newProduct.setUnit("шт");
            productDAO.create(newProduct);
            productId = newProduct.getId();
            operation.setProductId(productId);
        }
        
        if (operation.getQuantity() == null || operation.getQuantity() <= 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("Количество должно быть больше нуля")));
            return;
        }
        
        if ("INCOME".equals(operation.getOperationType()) && operation.getSupplierId() == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("Для прихода необходимо указать поставщика")));
            return;
        }
        
        if ("OUTCOME".equals(operation.getOperationType()) && operation.getClientId() == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("Для расхода необходимо указать клиента")));
            return;
        }
        
        operationDAO.update(operation);
        out.print(gson.toJson(operation));
    }

    private void handleOperationsDelete(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canDeleteOperations(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора или кладовщика")));
            return;
        }
        String path = request.getPathInfo();
        if (path.matches("/operations/(\\d+)")) {
            Long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
            operationDAO.delete(id);
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("Invalid operation ID")));
        }
    }

    private void handleUsersGet(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canManageUsers(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора")));
            return;
        }
        
        String path = request.getPathInfo();
        if (path.matches("/users/(\\d+)")) {
            Long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
            User user = userDAO.getById(id);
            if (user != null) {
                out.print(gson.toJson(user));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(gson.toJson(new ErrorResponse("User not found")));
            }
        } else {
            List<User> users = userDAO.getAll();
            out.print(gson.toJson(users));
        }
    }

    private void handleUsersPost(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canManageUsers(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора")));
            return;
        }
        
        StringBuilder json = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
        }
        
        User user = gson.fromJson(json.toString(), User.class);
        
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("Логин обязателен")));
            return;
        }
        
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("Пароль обязателен")));
            return;
        }
        
        if (!org.example.util.PasswordUtil.validatePassword(user.getPassword())) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("Пароль должен содержать минимум 6 символов, включая буквы и цифры/спецсимволы")));
            return;
        }
        
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("WAREHOUSE_KEEPER");
        }
        
        // Проверка: только superadmin может назначать роль SUPERADMIN
        if ("SUPERADMIN".equals(user.getRole()) && !AuthServlet.isSuperAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Только супер-администратор может создавать пользователей с ролью SUPERADMIN")));
            return;
        }
        
        userDAO.create(user);
        response.setStatus(HttpServletResponse.SC_CREATED);
        out.print(gson.toJson(user));
    }

    private void handleUsersPut(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canManageUsers(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора")));
            return;
        }
        
        StringBuilder json = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
        }
        
        User user = gson.fromJson(json.toString(), User.class);
        
        if (user.getId() == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("ID пользователя обязателен")));
            return;
        }
        
        // Проверка: нельзя изменять пользователя superadmin
        User existingUser = userDAO.getById(user.getId());
        if (existingUser != null && "superadmin".equals(existingUser.getUsername())) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Нельзя изменять пользователя superadmin")));
            return;
        }
        
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            if (!org.example.util.PasswordUtil.validatePassword(user.getPassword())) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(new ErrorResponse("Пароль должен содержать минимум 6 символов, включая буквы и цифры/спецсимволы")));
                return;
            }
        } else {
            if (existingUser != null) {
                user.setPassword(existingUser.getPassword());
            }
        }
        
        // Проверка: только superadmin может назначать роль SUPERADMIN
        if (user.getRole() != null && "SUPERADMIN".equals(user.getRole()) && !AuthServlet.isSuperAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Только супер-администратор может назначать роль SUPERADMIN")));
            return;
        }
        
        userDAO.update(user);
        out.print(gson.toJson(user));
    }

    private void handleUsersDelete(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.canManageUsers(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(gson.toJson(new ErrorResponse("Доступ запрещен. Требуются права супер-администратора")));
            return;
        }
        
        String path = request.getPathInfo();
        if (path.matches("/users/(\\d+)")) {
            Long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
            String currentUsername = AuthServlet.getCurrentUsername(request);
            User userToDelete = userDAO.getById(id);
            
            if (userToDelete == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(gson.toJson(new ErrorResponse("Пользователь не найден")));
                return;
            }
            
            // Нельзя удалить superadmin
            if ("superadmin".equals(userToDelete.getUsername())) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                out.print(gson.toJson(new ErrorResponse("Нельзя удалить пользователя superadmin")));
                return;
            }
            
            if (userToDelete.getUsername().equals(currentUsername)) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(new ErrorResponse("Нельзя удалить самого себя")));
                return;
            }
            
            userDAO.delete(id);
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("Invalid user ID")));
        }
    }

    private void handleProfileGet(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.isAuthenticated(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(gson.toJson(new ErrorResponse("Требуется авторизация")));
            return;
        }
        
        String username = AuthServlet.getCurrentUsername(request);
        if (username == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(gson.toJson(new ErrorResponse("Пользователь не авторизован")));
            return;
        }
        
        User user = userDAO.getByUsername(username);
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print(gson.toJson(new ErrorResponse("Пользователь не найден")));
            return;
        }
        
        out.print(gson.toJson(user));
    }

    private void handleProfilePut(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws Exception {
        if (!AuthServlet.isAuthenticated(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(gson.toJson(new ErrorResponse("Требуется авторизация")));
            return;
        }
        
        String currentUsername = AuthServlet.getCurrentUsername(request);
        if (currentUsername == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(gson.toJson(new ErrorResponse("Пользователь не авторизован")));
            return;
        }
        
        StringBuilder json = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
        }
        
        User userData = gson.fromJson(json.toString(), User.class);
        
        // Получаем текущего пользователя из базы
        User currentUser = userDAO.getByUsername(currentUsername);
        if (currentUser == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print(gson.toJson(new ErrorResponse("Пользователь не найден")));
            return;
        }
        
        // Обновляем только разрешенные поля
        currentUser.setUsername(userData.getUsername());
        currentUser.setFullName(userData.getFullName());
        currentUser.setEmail(userData.getEmail());
        currentUser.setPhone(userData.getPhone());
        
        // Обновляем пароль только если он указан
        if (userData.getPassword() != null && !userData.getPassword().trim().isEmpty()) {
            if (!org.example.util.PasswordUtil.validatePassword(userData.getPassword())) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(new ErrorResponse("Пароль должен содержать минимум 6 символов, включая буквы и цифры/спецсимволы")));
                return;
            }
            currentUser.setPassword(userData.getPassword());
        } else {
            // Если пароль не указан, получаем текущего пользователя из БД и сохраняем его пароль
            User existingUser = userDAO.getById(currentUser.getId());
            if (existingUser != null) {
                // Сохраняем текущий пароль (plain text) и password_hash
                currentUser.setPassword(existingUser.getPassword());
            }
        }
        
        userDAO.update(currentUser);
        
        // Обновляем сессию с новым именем пользователя, если оно изменилось
        if (!currentUsername.equals(currentUser.getUsername())) {
            jakarta.servlet.http.HttpSession session = request.getSession(false);
            if (session != null) {
                session.setAttribute("username", currentUser.getUsername());
            }
        }
        
        out.print(gson.toJson(currentUser));
    }

    private record ErrorResponse(String error) {}
}

