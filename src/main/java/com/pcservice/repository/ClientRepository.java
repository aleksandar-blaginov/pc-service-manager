package com.pcservice.repository;

import com.pcservice.db.DatabaseConnection;
import com.pcservice.model.Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientRepository {

    public List<Client> findAll() {
        String sql = "SELECT id, full_name, phone, email FROM clients ORDER BY id DESC";
        List<Client> clients = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clients.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при зареждане на клиенти: " + e.getMessage(), e);
        }
        return clients;
    }

    public List<Client> search(String keyword) {
        String sql = """
                SELECT id, full_name, phone, email
                FROM clients
                WHERE full_name LIKE ? OR phone LIKE ? OR email LIKE ?
                ORDER BY id DESC
                """;
        List<Client> clients = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clients.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при търсене на клиенти: " + e.getMessage(), e);
        }
        return clients;
    }

    public void insert(Client client) {
        String sql = "INSERT INTO clients (full_name, phone, email) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, client.getFullName());
            ps.setString(2, client.getPhone());
            ps.setString(3, client.getEmail());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при добавяне на клиент: " + e.getMessage(), e);
        }
    }

    public void update(Client client) {
        String sql = "UPDATE clients SET full_name = ?, phone = ?, email = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, client.getFullName());
            ps.setString(2, client.getPhone());
            ps.setString(3, client.getEmail());
            ps.setInt(4, client.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при редакция на клиент: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM clients WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при изтриване на клиент: " + e.getMessage(), e);
        }
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        return new Client(
                rs.getInt("id"),
                rs.getString("full_name"),
                rs.getString("phone"),
                rs.getString("email")
        );
    }
}
