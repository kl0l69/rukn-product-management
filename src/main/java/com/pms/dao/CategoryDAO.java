package com.pms.dao;

import com.pms.model.Category;
import com.pms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    public List<Category> findAll() throws Exception {
        List<Category> list = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, name, description FROM categories ORDER BY name");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(rs.getInt("id"), rs.getString("name"), rs.getString("description")));
            }
        }
        return list;
    }

    public void create(Category category) throws Exception {
        save(category, false);
    }

    public void update(Category category) throws Exception {
        save(category, true);
    }

    private void save(Category category, boolean update) throws Exception {
        String sql = update
                ? "UPDATE categories SET name = ?, description = ? WHERE id = ?"
                : "INSERT INTO categories(name, description) VALUES(?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category.getName().trim());
            statement.setString(2, category.getDescription());
            if (update) {
                statement.setInt(3, category.getId());
            }
            statement.executeUpdate();
        }
    }

    public void delete(int id) throws Exception {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM categories WHERE id = ?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }
}
