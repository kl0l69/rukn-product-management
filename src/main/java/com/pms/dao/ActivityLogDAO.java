package com.pms.dao;

import com.pms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class ActivityLogDAO {
    public void add(Integer userId, String username, String action, String details) throws Exception {
        String sql = "INSERT INTO activity_logs(user_id, username, action, details) VALUES(?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (userId == null || userId <= 0) statement.setNull(1, java.sql.Types.INTEGER);
            else statement.setInt(1, userId);
            statement.setString(2, username == null || username.isBlank() ? "system" : username);
            statement.setString(3, action);
            statement.setString(4, details);
            statement.executeUpdate();
        }
    }
}
