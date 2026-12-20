package com.pcservice.repository;

import com.pcservice.db.DatabaseConnection;
import com.pcservice.model.OrderStatus;
import com.pcservice.model.RepairOrder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RepairOrderRepository {

    public List<RepairOrder> findAll() {
        String sql = """
                SELECT o.id, o.client_id, c.full_name, o.device_type, o.device_model,
                       o.problem_description, o.status, o.price, o.created_date
                FROM repair_orders o
                JOIN clients c ON o.client_id = c.id
                ORDER BY o.id DESC
                """;
        List<RepairOrder> orders = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orders.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при зареждане на поръчки: " + e.getMessage(), e);
        }
        return orders;
    }

    public List<RepairOrder> search(String keyword, String statusFilter) {
        String sql = """
                SELECT o.id, o.client_id, c.full_name, o.device_type, o.device_model,
                       o.problem_description, o.status, o.price, o.created_date
                FROM repair_orders o
                JOIN clients c ON o.client_id = c.id
                WHERE (c.full_name LIKE ? OR o.device_type LIKE ? OR o.device_model LIKE ? OR o.problem_description LIKE ?)
                  AND (? = 'Всички' OR o.status = ?)
                ORDER BY o.id DESC
                """;
        List<RepairOrder> orders = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String status = (statusFilter == null || statusFilter.isBlank()) ? "Всички" : statusFilter;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, status);
            ps.setString(6, status);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при търсене на поръчки: " + e.getMessage(), e);
        }
        return orders;
    }

    public void insert(RepairOrder order) {
        String sql = """
                INSERT INTO repair_orders
                (client_id, device_type, device_model, problem_description, status, price, created_date)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, order.getClientId());
            ps.setString(2, order.getDeviceType());
            ps.setString(3, order.getDeviceModel());
            ps.setString(4, order.getProblemDescription());
            ps.setString(5, order.getStatus().getLabel());
            ps.setDouble(6, order.getPrice());
            ps.setString(7, order.getCreatedDate().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при добавяне на поръчка: " + e.getMessage(), e);
        }
    }

    public void update(RepairOrder order) {
        String sql = """
                UPDATE repair_orders
                SET client_id = ?, device_type = ?, device_model = ?,
                    problem_description = ?, status = ?, price = ?, created_date = ?
                WHERE id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, order.getClientId());
            ps.setString(2, order.getDeviceType());
            ps.setString(3, order.getDeviceModel());
            ps.setString(4, order.getProblemDescription());
            ps.setString(5, order.getStatus().getLabel());
            ps.setDouble(6, order.getPrice());
            ps.setString(7, order.getCreatedDate().toString());
            ps.setInt(8, order.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при редакция на поръчка: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM repair_orders WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при изтриване на поръчка: " + e.getMessage(), e);
        }
    }

    public int countActiveOrders() {
        String sql = "SELECT COUNT(*) FROM repair_orders WHERE status IN (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, OrderStatus.RECEIVED.getLabel());
            ps.setString(2, OrderStatus.IN_PROGRESS.getLabel());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при броене на активни поръчки: " + e.getMessage(), e);
        }
    }

    private RepairOrder mapRow(ResultSet rs) throws SQLException {
        return new RepairOrder(
                rs.getInt("id"),
                rs.getInt("client_id"),
                rs.getString("full_name"),
                rs.getString("device_type"),
                rs.getString("device_model"),
                rs.getString("problem_description"),
                OrderStatus.fromLabel(rs.getString("status")),
                rs.getDouble("price"),
                LocalDate.parse(rs.getString("created_date"))
        );
    }
}
