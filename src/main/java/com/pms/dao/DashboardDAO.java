package com.pms.dao;

import com.pms.model.Product;
import com.pms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DashboardDAO {
    public List<SalesDay> lastSevenDays() throws Exception {
        List<SalesDay> days = new ArrayList<>();
        String sql = "SELECT date(created_at) day, SUM(total) total FROM invoices "
                + "WHERE date(created_at) >= date('now', '-6 days') GROUP BY date(created_at) ORDER BY day";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) days.add(new SalesDay(rs.getString("day"), rs.getDouble("total")));
        }
        return days;
    }

    public List<String> topProducts() throws Exception {
        List<String> products = new ArrayList<>();
        String sql = "SELECT product_name, SUM(quantity) sold FROM invoice_items "
                + "GROUP BY product_id, product_name ORDER BY sold DESC LIMIT 5";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) products.add(rs.getString("product_name") + " · " + rs.getInt("sold"));
        }
        return products;
    }

    public List<Product> lowStock(int threshold) throws Exception {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.id, p.name, p.sku, p.category_id, c.name category_name, p.price, p.quantity, "
                + "p.description, p.added_date FROM products p LEFT JOIN categories c ON c.id=p.category_id "
                + "WHERE p.quantity <= ? ORDER BY p.quantity, p.name LIMIT 10";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, threshold);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    products.add(new Product(rs.getInt("id"), rs.getString("name"), rs.getString("sku"),
                            rs.getInt("category_id"), rs.getString("category_name"), rs.getDouble("price"),
                            rs.getInt("quantity"), rs.getString("description"),
                            java.time.LocalDate.parse(rs.getString("added_date"))));
                }
            }
        }
        return products;
    }

    public static class SalesDay {
        private final String date;
        private final double total;
        public SalesDay(String date, double total) { this.date = date; this.total = total; }
        public String getDate() { return date; }
        public double getTotal() { return total; }
    }
}
