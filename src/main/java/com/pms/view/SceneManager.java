package com.pms.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.Scene;
import javafx.geometry.NodeOrientation;
import javafx.stage.Stage;
import com.pms.controller.MainWindowController;
import com.pms.util.ThemeManager;

public class SceneManager {
    private SceneManager() { }

    public static FXMLLoader show(Stage stage, String fxmlPath, String title, double width, double height)
            throws Exception {
        FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(fxmlPath));
        Scene scene = new Scene(loader.load(), width, height);
        scene.getStylesheets().add(SceneManager.class.getResource("/css/style.css").toExternalForm());
        scene.getRoot().setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        ThemeManager.apply(scene.getRoot());
        if (loader.getController() instanceof MainWindowController mainController) {
            scene.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.K, KeyCombination.CONTROL_DOWN),
                    mainController::openQuickSearch);
        }
        stage.setTitle(title);
        stage.setScene(scene);
        stage.centerOnScreen();
        return loader;
    }
}
