package com.pms.dao;

import com.pms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class StockMovementDAO {
    public void record(int productId, String type, int quantity, String note, Integer userId) throws Exception {
        if (!"IN".equals(type) && !"OUT".equals(type)) {
            throw new IllegalArgumentException("نوع حركة المخزون غير صالح.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("يجب أن تكون الكمية أكبر من صفر.");
        }
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int current;
                try (PreparedStatement query = connection.prepareStatement(
                        "SELECT quantity FROM products WHERE id=?")) {
                    query.setInt(1, productId);
                    try (ResultSet rs = query.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("المنتج غير موجود.");
                        current = rs.getInt(1);
                    }
                }
                int updated = "IN".equals(type) ? current + quantity : current - quantity;
                if (updated < 0) throw new IllegalArgumentException("الكمية المتاحة لا تكفي للصرف.");
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE products SET quantity=? WHERE id=?")) {
                    update.setInt(1, updated);
                    update.setInt(2, productId);
                    update.executeUpdate();
                }
                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO stock_movements(product_id, type, quantity, note, user_id) VALUES(?, ?, ?, ?, ?)")) {
                    insert.setInt(1, productId);
                    insert.setString(2, type);
                    insert.setInt(3, quantity);
                    insert.setString(4, note);
                    if (userId == null || userId <= 0) insert.setNull(5, Types.INTEGER);
                    else insert.setInt(5, userId);
                    insert.executeUpdate();
                }
                connection.commit();
            } catch (Exception ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    public List<Movement> findByProduct(int productId) throws Exception {
        List<Movement> movements = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT m.type, m.quantity, m.note, m.created_at, COALESCE(u.username, 'system') username "
                             + "FROM stock_movements m LEFT JOIN users u ON m.user_id=u.id "
                             + "WHERE m.product_id=? ORDER BY m.id DESC")) {
            statement.setInt(1, productId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    movements.add(new Movement(rs.getString("type"), rs.getInt("quantity"),
                            rs.getString("note"), rs.getString("created_at"), rs.getString("username")));
                }
            }
        }
        return movements;
    }

    public static class Movement {
        private final String type;
        private final int quantity;
        private final String note;
        private final String createdAt;
        private final String username;
        public Movement(String type, int quantity, String note, String createdAt, String username) {
            this.type = type;
            this.quantity = quantity;
            this.note = note;
            this.createdAt = createdAt;
            this.username = username;
        }
        public String getType() { return type; }
        public int getQuantity() { return quantity; }
        public String getNote() { return note; }
        public String getCreatedAt() { return createdAt; }
        public String getUsername() { return username; }
        @Override public String toString() {
            return ("IN".equals(type) ? "وارد" : "صادر") + " · " + quantity + " · "
                    + createdAt + " · " + username + (note == null || note.isBlank() ? "" : " · " + note);
        }
    }
}
