package com.pms.controller;

import com.pms.dao.SupplierDAO;
import com.pms.model.Supplier;
import com.pms.model.User;
import com.pms.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import org.kordamp.ikonli.javafx.FontIcon;

public class SupplierController {
    @FXML private TextField txtSearch;
    @FXML private TableView<Supplier> tblSuppliers;
    @FXML private TableColumn<Supplier, String> colName;
    @FXML private TableColumn<Supplier, String> colContact;
    @FXML private TableColumn<Supplier, String> colPhone;
    @FXML private TableColumn<Supplier, String> colEmail;
    @FXML private TableColumn<Supplier, Supplier> colActions;
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private User currentUser;

    public void setUser(User user) {
        currentUser = user;
    }

    @FXML
    private void initialize() {
        tblSuppliers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contactName"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colActions.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyObjectWrapper<>(cell.getValue()));
        colActions.setCellFactory(column -> new TableCell<Supplier, Supplier>() {
            private final Button edit = actionButton("fas-edit", "تعديل", false);
            private final Button delete = actionButton("fas-trash-alt", "حذف", true);
            private final javafx.scene.layout.HBox buttons = new javafx.scene.layout.HBox(6, edit, delete);
            {
                edit.setOnAction(event -> editSupplier(getTableRow().getItem()));
                delete.setOnAction(event -> deleteSupplier(getTableRow().getItem()));
            }
            @Override
            protected void updateItem(Supplier supplier, boolean empty) {
                super.updateItem(supplier, empty);
                setGraphic(empty ? null : buttons);
            }
        });
        refresh();
    }

    private Button actionButton(String iconName, String tooltip, boolean danger) {
        FontIcon icon = new FontIcon(iconName);
        icon.getStyleClass().add("action-icon");
        Button button = new Button("", icon);
        button.getStyleClass().add(danger ? "table-action-danger" : "table-action-button");
        button.setTooltip(new Tooltip(tooltip));
        return button;
    }

    @FXML
    private void refresh() {
        try {
            tblSuppliers.setItems(FXCollections.observableArrayList(
                    supplierDAO.findAll(txtSearch == null ? "" : txtSearch.getText())));
        } catch (Exception ex) {
            AlertUtil.error("تعذر تحميل بيانات الموردين.", ex);
        }
    }

    @FXML private void addSupplier() { editSupplier(null); }

    private void deleteSupplier(Supplier supplier) {
        if (supplier != null && AlertUtil.confirm("هل أنت متأكد من حذف هذا العنصر؟")) {
            try {
                supplierDAO.delete(supplier.getId());
                refresh();
            } catch (Exception ex) {
                AlertUtil.error("تعذر حذف المورد.", ex);
            }
        }
    }

    private void editSupplier(Supplier existing) {
        Dialog<Supplier> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "إضافة مورد" : "تعديل مورد");
        dialog.initOwner(tblSuppliers.getScene().getWindow());
        ButtonType save = new ButtonType("حفظ", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save,
                new ButtonType("إلغاء", ButtonBar.ButtonData.CANCEL_CLOSE));
        AlertUtil.styleDialog(dialog.getDialogPane());
        dialog.getDialogPane().getStyleClass().add("form-dialog");
        TextField name = new TextField(existing == null ? "" : existing.getName());
        TextField contact = new TextField(existing == null ? "" : safe(existing.getContactName()));
        TextField phone = new TextField(existing == null ? "" : safe(existing.getPhone()));
        TextField email = new TextField(existing == null ? "" : safe(existing.getEmail()));
        TextField address = new TextField(existing == null ? "" : safe(existing.getAddress()));
        TextArea notes = new TextArea(existing == null ? "" : safe(existing.getNotes()));
        notes.setPrefRowCount(2);
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        String[] labels = {"اسم المورد", "جهة التواصل", "الهاتف", "البريد", "العنوان", "ملاحظات"};
        javafx.scene.Node[] fields = {name, contact, phone, email, address, notes};
        for (int i = 0; i < fields.length; i++) {
            grid.addRow(i, new Label(labels[i]), fields[i]);
            GridPane.setHgrow(fields[i], Priority.ALWAYS);
        }
        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(button -> {
            if (button != save) return null;
            if (name.getText().isBlank()) {
                AlertUtil.warning("اسم المورد مطلوب.");
                return null;
            }
            return new Supplier(existing == null ? 0 : existing.getId(), name.getText().trim(),
                    contact.getText().trim(), phone.getText().trim(), email.getText().trim(),
                    address.getText().trim(), notes.getText().trim());
        });
        dialog.showAndWait().ifPresent(supplier -> {
            try {
                supplierDAO.save(supplier);
                refresh();
            } catch (Exception ex) {
                AlertUtil.error("تعذر حفظ المورد. تحقق من عدم تكرار الاسم.", ex);
            }
        });
    }

    private String safe(String value) { return value == null ? "" : value; }
}
