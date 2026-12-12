package com.pms.dao;

import com.pms.model.Supplier;
import com.pms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class SupplierDAO {
    public List<Supplier> findAll(String query) throws Exception {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM suppliers WHERE ? = '' OR lower(name) LIKE lower(?) "
                + "OR lower(COALESCE(phone, '')) LIKE lower(?) ORDER BY name";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String pattern = "%" + (query == null ? "" : query.trim()) + "%";
            statement.setString(1, query == null ? "" : query.trim());
            statement.setString(2, pattern);
            statement.setString(3, pattern);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    suppliers.add(new Supplier(rs.getInt("id"), rs.getString("name"),
                            rs.getString("contact_name"), rs.getString("phone"), rs.getString("email"),
                            rs.getString("address"), rs.getString("notes")));
                }
            }
        }
        return suppliers;
    }

    public void save(Supplier supplier) throws Exception {
        boolean update = supplier.getId() > 0;
        String sql = update
                ? "UPDATE suppliers SET name=?, contact_name=?, phone=?, email=?, address=?, notes=? WHERE id=?"
                : "INSERT INTO suppliers(name, contact_name, phone, email, address, notes) VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, supplier.getName().trim());
            statement.setString(2, supplier.getContactName());
            statement.setString(3, supplier.getPhone());
            statement.setString(4, supplier.getEmail());
            statement.setString(5, supplier.getAddress());
            statement.setString(6, supplier.getNotes());
            if (update) statement.setInt(7, supplier.getId());
            statement.executeUpdate();
        }
    }

    public void delete(int id) throws Exception {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM suppliers WHERE id=?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }
}
