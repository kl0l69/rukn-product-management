package com.pms;

import com.pms.util.DBConnection;
import javafx.application.Application;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import com.pms.view.SceneManager;

import java.io.InputStream;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        loadArabicFont();
        DBConnection.initialize();
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        SceneManager.show(stage, "/fxml/login.fxml", "نظام إدارة المنتجات", 1000, 680);
        stage.show();
    }

    private void loadArabicFont() {
        try (InputStream regularFont = Main.class.getResourceAsStream("/fonts/Cairo-Regular.ttf");
             InputStream boldFont = Main.class.getResourceAsStream("/fonts/Cairo-Bold.ttf")) {
            if (regularFont == null || boldFont == null
                    || Font.loadFont(regularFont, 14) == null
                    || Font.loadFont(boldFont, 14) == null) {
                System.err.println("Warning: Cairo fonts could not be loaded. Check resources/fonts.");
            }
        } catch (Exception ex) {
            System.err.println("Warning: Cairo fonts could not be loaded: " + ex.getMessage());
            ex.printStackTrace(System.err);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
