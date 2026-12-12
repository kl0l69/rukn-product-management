package com.pms.util;

import javafx.scene.Parent;

import java.util.prefs.Preferences;

public final class ThemeManager {
    private static final Preferences PREFERENCES = Preferences.userNodeForPackage(ThemeManager.class);
    private static final String DARK_MODE_KEY = "darkMode";

    private ThemeManager() { }

    public static boolean isDarkMode() {
        return PREFERENCES.getBoolean(DARK_MODE_KEY, false);
    }

    public static void setDarkMode(boolean darkMode) {
        PREFERENCES.putBoolean(DARK_MODE_KEY, darkMode);
    }

    public static void apply(Parent root) {
        if (isDarkMode()) {
            if (!root.getStyleClass().contains("dark")) {
                root.getStyleClass().add("dark");
            }
        } else {
            root.getStyleClass().remove("dark");
        }
    }
}
