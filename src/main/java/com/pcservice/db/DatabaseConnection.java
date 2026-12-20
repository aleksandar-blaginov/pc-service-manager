package com.pcservice.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseConnection {

    private static final String DB_URL = "jdbc:sqlite:service.db";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initializeDatabase() {
        String createClientsTable = """
                CREATE TABLE IF NOT EXISTS clients (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    full_name TEXT NOT NULL,
                    phone TEXT NOT NULL,
                    email TEXT
                );
                """;

        String createOrdersTable = """
                CREATE TABLE IF NOT EXISTS repair_orders (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    client_id INTEGER NOT NULL,
                    device_type TEXT NOT NULL,
                    device_model TEXT NOT NULL,
                    problem_description TEXT NOT NULL,
                    status TEXT NOT NULL,
                    price REAL NOT NULL DEFAULT 0.0,
                    created_date TEXT NOT NULL,
                    FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE
                );
                """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createClientsTable);
            stmt.execute(createOrdersTable);

            if (isClientsTableEmpty(conn)) {
                seedSampleData(conn);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Грешка при инициализация на базата данни: " + e.getMessage(), e);
        }
    }

    private static boolean isClientsTableEmpty(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM clients"); ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private static void seedSampleData(Connection conn) throws SQLException {
        String insertClientSql = "INSERT INTO clients (full_name, phone, email) VALUES (?, ?, ?)";
        String[][] sampleClients = {
            {"Иван Петров", "0888123456", "ivan.petrov@abv.bg"},
            {"Мария Георгиева", "0899234567", "m.georgieva@gmail.com"},
            {"Николай Димитров", "0877345678", "niki.d@mail.bg"},
            {"Елена Стоянова", "0885456789", "elena.st@gmail.com"},
            {"Георги Тодоров", "0896567890", "g.todorov@abv.bg"},
            {"Десислава Колева", "0878678901", "desi.koleva@gmail.com"}
        };

        List<Integer> clientIds = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(insertClientSql, Statement.RETURN_GENERATED_KEYS)) {
            for (String[] client : sampleClients) {
                ps.setString(1, client[0]);
                ps.setString(2, client[1]);
                ps.setString(3, client[2]);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        clientIds.add(keys.getInt(1));
                    }
                }
            }
        }

        String insertOrderSql = """
                INSERT INTO repair_orders
                (client_id, device_type, device_model, problem_description, status, price, created_date)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        Object[][] sampleOrders = {
            {clientIds.get(0), "Лаптоп", "Lenovo ThinkPad T14", "Прегряване и шум от вентилатора - профилактика и термопаста", "Готова", 65.00, "2026-12-02"},
            {clientIds.get(1), "Настолен ПК", "Custom Gaming PC (RTX 3060)", "Не дава картина при стартиране - диагностика на захранване", "В процес", 120.00, "2026-12-05"},
            {clientIds.get(2), "Лаптоп", "ASUS ROG Strix G15", "Счупена панта и подмяна на клавиатура", "Приета", 185.50, "2026-12-07"},
            {clientIds.get(3), "Монитор", "Dell UltraSharp U2722D", "Премигване на подсветката след 10 мин работа", "В процес", 95.00, "2026-12-08"},
            {clientIds.get(4), "Компонент", "Samsung 980 Pro 1TB NVMe", "Възстановяване на изтрити файлове и клониране", "Предадена", 110.00, "2026-12-09"},
            {clientIds.get(0), "Лаптоп", "HP ProBook 450 G8", "Подмяна на батерия и преинсталация на Windows 11", "Предадена", 145.00, "2026-12-10"},
            {clientIds.get(5), "Лаптоп", "Apple MacBook Air M1", "Подмяна на повреден USB-C порт за зареждане", "Готова", 160.00, "2026-12-12"},
            {clientIds.get(2), "Настолен ПК", "Офис конфигурация Intel i5", "Добавяне на 16GB RAM и монтаж на SSD", "Готова", 85.00, "2026-12-14"},
            {clientIds.get(3), "Лаптоп", "Acer Nitro 5", "Смяна на счупен 144Hz дисплей", "Приета", 260.00, "2026-12-16"},
            {clientIds.get(4), "Компонент", "NVIDIA RTX 3070", "Подмяна на термопадове и почистване на охладителя", "Приета", 75.00, "2026-12-17"}
        };

        try (PreparedStatement ps = conn.prepareStatement(insertOrderSql)) {
            for (Object[] order : sampleOrders) {
                ps.setInt(1, (Integer) order[0]);
                ps.setString(2, (String) order[1]);
                ps.setString(3, (String) order[2]);
                ps.setString(4, (String) order[3]);
                ps.setString(5, (String) order[4]);
                ps.setDouble(6, (Double) order[5]);
                ps.setString(7, (String) order[6]);
                ps.executeUpdate();
            }
        }
    }
}