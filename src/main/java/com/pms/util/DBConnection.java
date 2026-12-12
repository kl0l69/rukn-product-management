package com.pms.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DBConnection {
    private static final Path DB_FILE = Path.of(System.getProperty("pms.db.path",
            Path.of(System.getProperty("user.home"), ".product-management-system", "products.db").toString()));
    private static final String URL = "jdbc:sqlite:" + DB_FILE;

    private DBConnection() { }

    public static Path getDatabaseFile() {
        return DB_FILE;
    }

    public static Connection getConnection() throws Exception {
        Class.forName("org.sqlite.JDBC");
        Connection connection = DriverManager.getConnection(URL);
        try (PreparedStatement statement = connection.prepareStatement("PRAGMA foreign_keys = ON")) {
            statement.execute();
        }
        return connection;
    }

    public static void initialize() throws Exception {
        Files.createDirectories(DB_FILE.getParent());
        try (Connection connection = getConnection()) {
            runScript(connection, "/database/schema.sql");
            ensureColumn(connection, "products", "barcode", "TEXT");
            ensureColumn(connection, "products", "image_path", "TEXT");
            ensureColumn(connection, "products", "supplier_id", "INTEGER REFERENCES suppliers(id) ON DELETE SET NULL");
            runScript(connection, "/database/sample-data.sql");
        }
        initializeAdminAccount();
    }

    private static void ensureColumn(Connection connection, String table, String column, String type) throws Exception {
        try (PreparedStatement query = connection.prepareStatement("PRAGMA table_info(" + table + ")");
             ResultSet columns = query.executeQuery()) {
            while (columns.next()) {
                if (column.equalsIgnoreCase(columns.getString("name"))) {
                    return;
                }
            }
        }
        try (PreparedStatement alter = connection.prepareStatement(
                "ALTER TABLE " + table + " ADD COLUMN " + column + " " + type)) {
            alter.execute();
        }
    }

    private static void initializeAdminAccount() throws Exception {
        try (Connection connection = getConnection()) {
            if (userExists(connection, "arsinek")) {
                return;
            }

            if (legacyAdminExists(connection)) {
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE users SET username = ?, password_hash = ? "
                                + "WHERE username = ? AND email = ? AND role = 'admin'")) {
                    update.setString(1, "arsinek");
                    update.setString(2, PasswordUtil.hashPassword("arsinek123"));
                    update.setString(3, "admin");
                    update.setString(4, "admin@pms.local");
                    update.executeUpdate();
                }
                return;
            }

            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT INTO users(full_name, username, email, password_hash, role) VALUES(?, ?, ?, ?, 'admin')")) {
                insert.setString(1, "مدير النظام");
                insert.setString(2, "arsinek");
                insert.setString(3, "admin@pms.local");
                insert.setString(4, PasswordUtil.hashPassword("arsinek123"));
                insert.executeUpdate();
            }
        }
    }

    private static boolean userExists(Connection connection, String username) throws Exception {
        try (PreparedStatement check = connection.prepareStatement("SELECT 1 FROM users WHERE username = ?")) {
            check.setString(1, username);
            try (ResultSet rs = check.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static boolean legacyAdminExists(Connection connection) throws Exception {
        try (PreparedStatement check = connection.prepareStatement(
                "SELECT 1 FROM users WHERE username = ? AND email = ? AND role = 'admin'")) {
            check.setString(1, "admin");
            check.setString(2, "admin@pms.local");
            try (ResultSet rs = check.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void runScript(Connection connection, String resource) throws Exception {
        InputStream input = DBConnection.class.getResourceAsStream(resource);
        if (input == null) {
            throw new IllegalStateException("Database resource not found: " + resource);
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            StringBuilder sql = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                    continue;
                }
                sql.append(line).append('\n');
                if (trimmed.endsWith(";")) {
                    try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
                        statement.execute();
                    }
                    sql.setLength(0);
                }
            }
            if (!sql.toString().trim().isEmpty()) {
                try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
                    statement.execute();
                }
            }
        }
    }
}
