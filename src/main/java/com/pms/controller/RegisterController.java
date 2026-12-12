package com.pms.controller;

import com.pms.service.AuthService;
import com.pms.util.AlertUtil;
import com.pms.view.SceneManager;
import javafx.fxml.FXML;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RegisterController {
    @FXML private TextField txtFullName;
    @FXML private TextField txtUsername;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtConfirm;
    @FXML private Label lblError;
    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        Platform.runLater(txtFullName::requestFocus);
    }

    @FXML
    private void register() {
        try {
            authService.register(txtFullName.getText(), txtUsername.getText(), txtEmail.getText(),
                    txtPassword.getText(), txtConfirm.getText());
            AlertUtil.info("تم إنشاء الحساب بنجاح. يمكنك تسجيل الدخول الآن.");
            backToLogin();
        } catch (Exception ex) {
            if (!(ex instanceof IllegalArgumentException)) {
                AlertUtil.logException(ex);
            }
            String message = ex instanceof IllegalArgumentException
                    ? ex.getMessage() : "تعذر إنشاء الحساب. حاول مرة أخرى.";
            lblError.setText(message);
            lblError.setManaged(true);
            lblError.setVisible(true);
        }
    }

    @FXML
    private void backToLogin() {
        try {
            Stage stage = (Stage) txtUsername.getScene().getWindow();
            SceneManager.show(stage, "/fxml/login.fxml", "تسجيل الدخول", 1000, 680);
        } catch (Exception ex) {
            AlertUtil.error("تعذر الرجوع إلى شاشة تسجيل الدخول.", ex);
        }
    }
}
