package com.pms.dao;

import com.pms.model.User;
import com.pms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    public User findByUsername(String username) throws Exception {
        String sql = "SELECT id, full_name, username, email, password_hash, role FROM users WHERE username = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("id"), rs.getString("full_name"), rs.getString("username"),
                            rs.getString("email"), rs.getString("password_hash"), rs.getString("role"));
                }
            }
        }
        return null;
    }

    public boolean usernameExists(String username) throws Exception {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM users WHERE lower(username) = lower(?)")) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean emailExists(String email) throws Exception {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM users WHERE lower(email) = lower(?)")) {
            statement.setString(1, email);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void create(User user) throws Exception {
        String sql = "INSERT INTO users(full_name, username, email, password_hash, role) VALUES(?, ?, ?, ?, 'employee')";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getFullName());
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getEmail());
            statement.setString(4, user.getPasswordHash());
            statement.executeUpdate();
        }
    }

    public List<User> findAll() throws Exception {
        List<User> users = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, full_name, username, email, role FROM users ORDER BY full_name");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                users.add(new User(rs.getInt("id"), rs.getString("full_name"),
                        rs.getString("username"), rs.getString("email"), "", rs.getString("role")));
            }
        }
        return users;
    }

    public void updateRole(int userId, String role) throws Exception {
        if (!"admin".equals(role) && !"employee".equals(role)) {
            throw new IllegalArgumentException("الدور المحدد غير صالح.");
        }
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE users SET role=? WHERE id=? AND username <> 'arsinek'")) {
            statement.setString(1, role);
            statement.setInt(2, userId);
            statement.executeUpdate();
        }
    }

    public void delete(int userId) throws Exception {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM users WHERE id=? AND username <> 'arsinek'")) {
            statement.setInt(1, userId);
            statement.executeUpdate();
        }
    }
}
