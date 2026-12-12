package com.pms.controller;

import com.pms.dao.CategoryDAO;
import com.pms.model.Category;
import com.pms.model.User;
import com.pms.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import org.kordamp.ikonli.javafx.FontIcon;

public class CategoryController {
    @FXML private TableView<Category> tblCategories;
    @FXML private TableColumn<Category, String> colName;
    @FXML private TableColumn<Category, String> colDescription;
    @FXML private TableColumn<Category, Category> colActions;
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private User currentUser;

    public void setUser(User user) {
        currentUser = user;
    }

    @FXML
    public void initialize() {
        tblCategories.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colActions.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyObjectWrapper<>(cell.getValue()));
        colActions.setCellFactory(column -> new TableCell<Category, Category>() {
            private final Button editButton = actionButton("fas-edit", "تعديل", false);
            private final Button deleteButton = actionButton("fas-trash-alt", "حذف", true);
            private final javafx.scene.layout.HBox actions = new javafx.scene.layout.HBox(5, editButton, deleteButton);

            {
                editButton.setOnAction(event -> editCategory(getTableRow().getItem()));
                deleteButton.setOnAction(event -> deleteCategory(getTableRow().getItem()));
            }

            @Override
            protected void updateItem(Category category, boolean empty) {
                super.updateItem(category, empty);
                setGraphic(empty ? null : actions);
            }
        });
        refresh();
    }

    private Button actionButton(String iconName, String tooltip, boolean danger) {
        Button button = new Button();
        FontIcon icon = new FontIcon();
        icon.setIconLiteral(iconName);
        icon.getStyleClass().add("action-icon");
        button.setGraphic(icon);
        button.setTooltip(new Tooltip(tooltip));
        button.getStyleClass().add(danger ? "table-action-danger" : "table-action-button");
        return button;
    }

    @FXML
    private void refresh() {
        try {
            tblCategories.setItems(FXCollections.observableArrayList(categoryDAO.findAll()));
        } catch (Exception ex) {
            AlertUtil.error("تعذر تحميل التصنيفات. حاول تحديث الصفحة.", ex);
        }
    }

    @FXML
    private void addCategory() {
        editCategory(null);
    }

    private void deleteCategory(Category category) {
        if (category != null && AlertUtil.confirm("هل أنت متأكد من حذف هذا العنصر؟")) {
            try {
                categoryDAO.delete(category.getId());
                refresh();
            } catch (Exception ex) {
                AlertUtil.error("تعذر حذف التصنيف. تحقق من المنتجات المرتبطة به.", ex);
            }
        }
    }

    private void editCategory(Category existing) {
        Dialog<Category> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "إضافة تصنيف" : "تعديل تصنيف");
        dialog.initOwner(tblCategories.getScene().getWindow());
        ButtonType saveType = new ButtonType("حفظ", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelType = new ButtonType("إلغاء", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, cancelType);
        AlertUtil.styleDialog(dialog.getDialogPane());
        dialog.getDialogPane().getStyleClass().add("form-dialog");
        dialog.getDialogPane().prefWidthProperty().bind(
                Bindings.max(460, tblCategories.getScene().widthProperty().multiply(0.52)));

        TextField name = new TextField(existing == null ? "" : existing.getName());
        TextArea description = new TextArea(existing == null ? "" : existing.getDescription());
        Label nameError = new Label();
        nameError.getStyleClass().add("form-field-error");
        nameError.setVisible(false);
        nameError.setManaged(false);
        name.getStyleClass().add("dialog-field");
        description.getStyleClass().add("dialog-field");
        description.setPrefRowCount(3);

        GridPane grid = new GridPane();
        grid.getStyleClass().add("form-grid");
        grid.setHgap(12);
        grid.setVgap(9);
        Label nameLabel = new Label("اسم التصنيف");
        nameLabel.getStyleClass().add("field-label");
        Label descriptionLabel = new Label("الوصف");
        descriptionLabel.getStyleClass().add("field-label");
        javafx.scene.layout.VBox nameBox = new javafx.scene.layout.VBox(3, name, nameError);
        grid.add(nameLabel, 0, 0);
        grid.add(nameBox, 1, 0);
        grid.add(descriptionLabel, 0, 1);
        grid.add(description, 1, 1);
        GridPane.setHgrow(nameBox, Priority.ALWAYS);
        GridPane.setHgrow(description, Priority.ALWAYS);
        dialog.getDialogPane().setContent(grid);

        Node saveButton = dialog.getDialogPane().lookupButton(saveType);
        saveButton.getStyleClass().add("primary-button");
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            boolean hasError = name.getText().isBlank();
            nameError.setText(hasError ? "اسم التصنيف مطلوب." : "");
            nameError.setVisible(hasError);
            nameError.setManaged(hasError);
            if (hasError) {
                event.consume();
            }
        });
        dialog.setResultConverter(button -> {
            if (button != saveType) {
                return null;
            }
            return new Category(existing == null ? 0 : existing.getId(),
                    name.getText().trim(), description.getText().trim());
        });

        dialog.showAndWait().ifPresent(category -> {
            try {
                if (existing == null) {
                    categoryDAO.create(category);
                } else {
                    categoryDAO.update(category);
                }
                refresh();
            } catch (Exception ex) {
                AlertUtil.error("تعذر حفظ التصنيف. قد يكون الاسم مستخدمًا.", ex);
            }
        });
    }
}
