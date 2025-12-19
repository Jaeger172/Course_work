package org.example.web;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.dao.UserDAO;
import org.example.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

public class AuthServlet extends HttpServlet {
    private final Gson gson = new Gson();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = response.getWriter();
        
        String path = request.getPathInfo();
        if (path == null) {
            path = "";
        }

        try {
            if (path.equals("/check")) {
                handleCheckAuth(request, response, out);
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
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
        PrintWriter out = response.getWriter();
        
        String path = request.getPathInfo();
        if (path == null) {
            path = "";
        }

        try {
            if (path.equals("/login")) {
                handleLogin(request, response, out);
            } else if (path.equals("/logout")) {
                handleLogout(request, response, out);
            } else if (path.equals("/check")) {
                handleCheckAuth(request, response, out);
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

    private void handleLogin(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws IOException, SQLException {
        System.out.println("=== Начало обработки логина ===");
        StringBuilder json = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
        }

        System.out.println("Получен JSON: " + json.toString());
        LoginRequest loginRequest = gson.fromJson(json.toString(), LoginRequest.class);
        System.out.println("Распарсен запрос: username=" + loginRequest.username);
        
        if (loginRequest.username == null || loginRequest.password == null) {
            System.out.println("Логин или пароль пустые");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(new ErrorResponse("Логин и пароль обязательны")));
            return;
        }

        try {
            System.out.println("Проверка аутентификации для: " + loginRequest.username);
            boolean authenticated = userDAO.authenticate(loginRequest.username, loginRequest.password);
            System.out.println("Результат аутентификации: " + authenticated);
            
            if (authenticated) {
                User user = userDAO.getByUsername(loginRequest.username);
                if (user == null) {
                    System.out.println("Пользователь не найден после успешной аутентификации!");
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    out.print(gson.toJson(new ErrorResponse("Ошибка получения данных пользователя")));
                    return;
                }
                
                System.out.println("Создание сессии для пользователя: " + user.getUsername() + ", роль: " + user.getRole());
                HttpSession session = request.getSession(true);
                session.setAttribute("userId", user.getId());
                session.setAttribute("username", user.getUsername());
                session.setAttribute("role", user.getRole());
                System.out.println("Сессия создана, ID: " + session.getId());
                
                UserResponse userResponse = new UserResponse();
                userResponse.id = user.getId();
                userResponse.username = user.getUsername();
                userResponse.role = user.getRole();
                userResponse.fullName = user.getFullName();
                userResponse.email = user.getEmail();
                
                String responseJson = gson.toJson(userResponse);
                System.out.println("Отправка ответа: " + responseJson);
                out.print(responseJson);
                out.flush();
                System.out.println("=== Успешный вход ===");
            } else {
                System.out.println("Аутентификация не прошла");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                out.print(gson.toJson(new ErrorResponse("Неверный логин или пароль")));
            }
        } catch (Exception e) {
            System.err.println("Ошибка аутентификации: " + e.getMessage());
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(new ErrorResponse("Ошибка сервера при аутентификации: " + e.getMessage())));
        }
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        out.print(gson.toJson(new SuccessResponse("Вы успешно вышли из системы")));
    }

    private void handleCheckAuth(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        System.out.println("=== Проверка авторизации ===");
        HttpSession session = request.getSession(false);
        System.out.println("Сессия: " + (session != null ? "существует, ID: " + session.getId() : "не существует"));
        
        if (session != null) {
            String username = (String) session.getAttribute("username");
            System.out.println("Username в сессии: " + username);
            if (username != null) {
                UserResponse userResponse = new UserResponse();
                userResponse.id = (Long) session.getAttribute("userId");
                userResponse.username = username;
                userResponse.role = (String) session.getAttribute("role");
                System.out.println("Пользователь авторизован: " + userResponse.username);
                out.print(gson.toJson(userResponse));
                return;
            }
        }
        
        System.out.println("Пользователь не авторизован");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        out.print(gson.toJson(new ErrorResponse("Не авторизован")));
    }

    public static boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("username") != null;
    }

    public static boolean isSuperAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String role = (String) session.getAttribute("role");
        String username = (String) session.getAttribute("username");
        return "SUPERADMIN".equals(role) || "superadmin".equals(username);
    }

    public static boolean isManager(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String role = (String) session.getAttribute("role");
        return "MANAGER".equals(role);
    }

    public static boolean isWarehouseKeeper(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String role = (String) session.getAttribute("role");
        return "WAREHOUSE_KEEPER".equals(role);
    }

    public static boolean canManageUsers(HttpServletRequest request) {
        return isSuperAdmin(request);
    }

    public static boolean canManageProducts(HttpServletRequest request) {
        return isSuperAdmin(request) || isWarehouseKeeper(request);
    }

    public static boolean canManageSuppliers(HttpServletRequest request) {
        return isSuperAdmin(request) || isManager(request);
    }

    public static boolean canManageClients(HttpServletRequest request) {
        return isSuperAdmin(request) || isManager(request);
    }

    public static boolean canCreateOperations(HttpServletRequest request) {
        return isSuperAdmin(request) || isWarehouseKeeper(request);
    }

    public static boolean canEditOperations(HttpServletRequest request) {
        return isSuperAdmin(request) || isWarehouseKeeper(request);
    }

    public static boolean canDeleteOperations(HttpServletRequest request) {
        return isSuperAdmin(request) || isWarehouseKeeper(request);
    }

    public static String getCurrentUsername(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (String) session.getAttribute("username");
    }

    public static String getCurrentRole(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (String) session.getAttribute("role");
    }

    private static class LoginRequest {
        String username;
        String password;
    }

    public static class UserResponse {
        Long id;
        String username;
        String role;
        String fullName;
        String email;
    }

    private record SuccessResponse(String message) {}
    private record ErrorResponse(String error) {}
}

