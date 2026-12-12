package com.pms.util;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.geometry.NodeOrientation;
import javafx.scene.control.DialogPane;

import java.util.Optional;

public class AlertUtil {
    private AlertUtil() { }
    public static void info(String message) { show(Alert.AlertType.INFORMATION, "معلومة", message); }
    public static void error(String message) { show(Alert.AlertType.ERROR, "خطأ", message); }
    public static void warning(String message) { show(Alert.AlertType.WARNING, "تنبيه", message); }

    public static void error(String message, Throwable cause) {
        logException(cause);
        error(message);
    }

    public static void logException(Throwable cause) {
        if (cause != null) {
            cause.printStackTrace(System.err);
        }
    }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getButtonTypes().setAll(new ButtonType("موافق"));
        styleDialog(alert.getDialogPane());
        alert.showAndWait();
    }

    public static boolean confirm(String message) {
        ButtonType delete = new ButtonType("حذف", ButtonType.OK.getButtonData());
        ButtonType cancel = new ButtonType("إلغاء", ButtonType.CANCEL.getButtonData());
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, delete, cancel);
        alert.setTitle("تأكيد");
        alert.setHeaderText(null);
        styleDialog(alert.getDialogPane());
        Button deleteButton = (Button) alert.getDialogPane().lookupButton(delete);
        Button cancelButton = (Button) alert.getDialogPane().lookupButton(cancel);
        deleteButton.getStyleClass().add("danger-button");
        cancelButton.getStyleClass().add("secondary-button");
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == delete;
    }

    public static void styleDialog(DialogPane dialogPane) {
        dialogPane.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        dialogPane.getStylesheets().add(AlertUtil.class.getResource("/css/style.css").toExternalForm());
        ThemeManager.apply(dialogPane);
    }
}
