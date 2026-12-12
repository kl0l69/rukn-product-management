package com.pms.controller;

import com.pms.model.User;
import com.pms.service.AuthService;
import com.pms.util.AlertUtil;
import com.pms.view.SceneManager;
import javafx.fxml.FXML;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;
    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        Platform.runLater(txtUsername::requestFocus);
    }

    @FXML
    private void login() {
        try {
            User user = authService.login(txtUsername.getText(), txtPassword.getText());
            Stage stage = (Stage) txtUsername.getScene().getWindow();
            javafx.fxml.FXMLLoader loader = SceneManager.show(stage, "/fxml/main.fxml",
                    "نظام إدارة المنتجات", 1200, 760);
            MainWindowController controller = loader.getController();
            controller.setUser(user);
        } catch (Exception ex) {
            if (!(ex instanceof IllegalArgumentException)) {
                AlertUtil.logException(ex);
            }
            String message = ex instanceof IllegalArgumentException
                    ? ex.getMessage() : "تعذر تسجيل الدخول. حاول مرة أخرى.";
            showError(message);
        }
    }

    private void showError(String message) {
        lblError.setText(message);
        lblError.setManaged(true);
        lblError.setVisible(true);
    }

    @FXML
    private void openRegister() {
        try {
            changePage("/fxml/register.fxml", "إنشاء حساب جديد");
        } catch (Exception ex) {
            AlertUtil.error("تعذر فتح شاشة إنشاء الحساب.", ex);
        }
    }

    private void changePage(String path, String title) throws Exception {
        Stage stage = (Stage) txtUsername.getScene().getWindow();
        SceneManager.show(stage, path, title, 1000, 680);
    }
}
