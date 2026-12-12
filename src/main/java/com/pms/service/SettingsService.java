package com.pms.service;

import com.pms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SettingsService {
    public String get(String key, String defaultValue) throws Exception {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT setting_value FROM app_settings WHERE setting_key=?")) {
            statement.setString(1, key);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getString(1) : defaultValue;
            }
        }
    }

    public void set(String key, String value) throws Exception {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO app_settings(setting_key, setting_value) VALUES(?, ?) "
                             + "ON CONFLICT(setting_key) DO UPDATE SET setting_value=excluded.setting_value")) {
            statement.setString(1, key);
            statement.setString(2, value);
            statement.executeUpdate();
        }
    }

    public int getLowStockThreshold() throws Exception {
        return Math.max(0, Integer.parseInt(get("low_stock_threshold", "5")));
    }

    public String getCurrency() throws Exception {
        return get("currency", "ج.م");
    }

    public String getLanguage() throws Exception {
        return get("language", "ar");
    }
}
