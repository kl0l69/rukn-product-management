package com.pms.dao;

import com.pms.model.Product;
import com.pms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    private static final String SELECT = "SELECT p.id, p.name, p.sku, p.category_id, c.name AS category_name, "
            + "p.price, p.quantity, p.description, p.added_date, p.barcode, p.image_path, "
            + "p.supplier_id, s.name AS supplier_name FROM products p "
            + "LEFT JOIN categories c ON p.category_id = c.id "
            + "LEFT JOIN suppliers s ON p.supplier_id = s.id ";

    public List<Product> findAll(String search, Integer categoryId, String sort) throws Exception {
        List<Product> list = new ArrayList<>();
        String order = switch (sort == null ? "" : sort) {
            case "السعر" -> "p.price";
            case "الكمية" -> "p.quantity";
            case "التاريخ" -> "p.added_date";
            default -> "p.name";
        };
        String sql = SELECT + "WHERE (? = '' OR lower(p.name) LIKE lower(?) OR lower(p.sku) LIKE lower(?) "
                + "OR lower(COALESCE(p.barcode, '')) LIKE lower(?)) "
                + "AND (? IS NULL OR p.category_id = ?) ORDER BY " + order + " ASC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String pattern = "%" + (search == null ? "" : search.trim()) + "%";
            statement.setString(1, search == null ? "" : search.trim());
            statement.setString(2, pattern);
            statement.setString(3, pattern);
            statement.setString(4, pattern);
            if (categoryId == null) {
                statement.setNull(5, Types.INTEGER);
                statement.setNull(6, Types.INTEGER);
            } else {
                statement.setInt(5, categoryId);
                statement.setInt(6, categoryId);
            }
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    list.add(readProduct(rs));
                }
            }
        }
        return list;
    }

    public void create(Product product) throws Exception {
        save(product, false, null, "system");
    }

    public void create(Product product, Integer userId, String username) throws Exception {
        save(product, false, userId, username);
    }

    public void update(Product product) throws Exception {
        save(product, true, null, "system");
    }

    public void update(Product product, Integer userId, String username) throws Exception {
        save(product, true, userId, username);
    }

    private void save(Product product, boolean update, Integer userId, String username) throws Exception {
        String fields = "name = ?, sku = ?, category_id = ?, price = ?, quantity = ?, description = ?, added_date = ?, "
                + "barcode = ?, image_path = ?, supplier_id = ?";
        String sql = update ? "UPDATE products SET " + fields + " WHERE id = ?"
                : "INSERT INTO products(name, sku, category_id, price, quantity, description, added_date, barcode, "
                + "image_path, supplier_id) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int previousQuantity = 0;
                int productId = product.getId();
                if (update) {
                    try (PreparedStatement query = connection.prepareStatement(
                            "SELECT quantity FROM products WHERE id=?")) {
                        query.setInt(1, productId);
                        try (ResultSet rs = query.executeQuery()) {
                            if (!rs.next()) throw new IllegalArgumentException("المنتج غير موجود.");
                            previousQuantity = rs.getInt(1);
                        }
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, product.getName().trim());
            statement.setString(2, product.getSku().trim());
            if (product.getCategoryId() <= 0) {
                statement.setNull(3, Types.INTEGER);
            } else {
                statement.setInt(3, product.getCategoryId());
            }
            statement.setDouble(4, product.getPrice());
            statement.setInt(5, product.getQuantity());
            statement.setString(6, product.getDescription());
            statement.setString(7, product.getAddedDate().toString());
            statement.setString(8, product.getBarcode());
            statement.setString(9, product.getImagePath());
            if (product.getSupplierId() <= 0) {
                statement.setNull(10, Types.INTEGER);
            } else {
                statement.setInt(10, product.getSupplierId());
            }
            if (update) {
                statement.setInt(11, product.getId());
            }
            statement.executeUpdate();
                }
                if (!update) {
                    try (PreparedStatement query = connection.prepareStatement("SELECT last_insert_rowid()");
                         ResultSet rs = query.executeQuery()) {
                        rs.next();
                        productId = rs.getInt(1);
                        product.setId(productId);
                    }
                }
                int difference = product.getQuantity() - previousQuantity;
                if (difference != 0) {
                    try (PreparedStatement movement = connection.prepareStatement(
                            "INSERT INTO stock_movements(product_id, type, quantity, note, user_id) "
                                    + "VALUES(?, ?, ?, ?, ?)")) {
                        movement.setInt(1, productId);
                        movement.setString(2, difference > 0 ? "IN" : "OUT");
                        movement.setInt(3, Math.abs(difference));
                        movement.setString(4, update ? "تعديل رصيد المنتج" : "رصيد افتتاحي");
                        if (userId == null || userId <= 0) movement.setNull(5, Types.INTEGER);
                        else movement.setInt(5, userId);
                        movement.executeUpdate();
                    }
                }
                try (PreparedStatement log = connection.prepareStatement(
                        "INSERT INTO activity_logs(user_id, username, action, details) VALUES(?, ?, ?, ?)")) {
                    if (userId == null || userId <= 0) log.setNull(1, Types.INTEGER);
                    else log.setInt(1, userId);
                    log.setString(2, username == null || username.isBlank() ? "system" : username);
                    log.setString(3, update ? "تعديل منتج" : "إضافة منتج");
                    log.setString(4, product.getName() + " · " + product.getSku());
                    log.executeUpdate();
                }
                connection.commit();
            } catch (Exception ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    public void delete(int id) throws Exception {
        delete(id, null, "system");
    }

    public void delete(int id, Integer userId, String username) throws Exception {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String productName = "منتج";
                try (PreparedStatement query = connection.prepareStatement("SELECT name FROM products WHERE id=?")) {
                    query.setInt(1, id);
                    try (ResultSet rs = query.executeQuery()) {
                        if (rs.next()) productName = rs.getString(1);
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement("DELETE FROM products WHERE id=?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
                }
                try (PreparedStatement log = connection.prepareStatement(
                        "INSERT INTO activity_logs(user_id, username, action, details) VALUES(?, ?, 'حذف منتج', ?)")) {
                    if (userId == null || userId <= 0) log.setNull(1, Types.INTEGER);
                    else log.setInt(1, userId);
                    log.setString(2, username == null || username.isBlank() ? "system" : username);
                    log.setString(3, productName);
                    log.executeUpdate();
                }
                connection.commit();
            } catch (Exception ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    public int count() throws Exception {
        return scalarInt("SELECT COUNT(*) FROM products");
    }

    public int lowStockCount(int threshold) throws Exception {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM products WHERE quantity <= ?")) {
            statement.setInt(1, threshold);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public double inventoryValue() throws Exception {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COALESCE(SUM(price * quantity), 0) FROM products");
             ResultSet rs = statement.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    public List<CategoryTotal> categoryTotals() throws Exception {
        List<CategoryTotal> totals = new ArrayList<>();
        String sql = "SELECT COALESCE(c.name, 'بدون تصنيف') AS category_name, COUNT(p.id) AS total "
                + "FROM products p LEFT JOIN categories c ON p.category_id = c.id "
                + "GROUP BY c.id, c.name ORDER BY total DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                totals.add(new CategoryTotal(rs.getString("category_name"), rs.getInt("total")));
            }
        }
        return totals;
    }

    private int scalarInt(String sql) throws Exception {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Product readProduct(ResultSet rs) throws Exception {
        String date = rs.getString("added_date");
        Product product = new Product(rs.getInt("id"), rs.getString("name"), rs.getString("sku"),
                rs.getInt("category_id"), rs.getString("category_name"), rs.getDouble("price"),
                rs.getInt("quantity"), rs.getString("description"),
                date == null ? LocalDate.now() : LocalDate.parse(date));
        product.setBarcode(rs.getString("barcode"));
        product.setImagePath(rs.getString("image_path"));
        product.setSupplierId(rs.getInt("supplier_id"));
        product.setSupplierName(rs.getString("supplier_name"));
        return product;
    }

    public static class CategoryTotal {
        private final String name;
        private final int total;
        public CategoryTotal(String name, int total) { this.name = name; this.total = total; }
        public String getName() { return name; }
        public int getTotal() { return total; }
    }
}
