package com.pms.controller;

import com.pms.dao.CategoryDAO;
import com.pms.dao.ProductDAO;
import com.pms.dao.StockMovementDAO;
import com.pms.dao.SupplierDAO;
import com.pms.model.Category;
import com.pms.model.Product;
import com.pms.model.Supplier;
import com.pms.model.User;
import com.pms.util.AlertUtil;
import com.pms.util.Validator;
import javafx.collections.FXCollections;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.scene.control.ChoiceDialog;

public class ProductController {
    @FXML private TableView<Product> tblProducts;
    @FXML private TableColumn<Product, String> colImage;
    @FXML private TableColumn<Product, String> colName;
    @FXML private TableColumn<Product, String> colSku;
    @FXML private TableColumn<Product, String> colCategory;
    @FXML private TableColumn<Product, Double> colPrice;
    @FXML private TableColumn<Product, Integer> colQuantity;
    @FXML private TableColumn<Product, LocalDate> colDate;
    @FXML private TableColumn<Product, Product> colActions;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<Category> cmbCategory;
    @FXML private ComboBox<String> cmbSort;
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final StockMovementDAO movementDAO = new StockMovementDAO();
    private User currentUser;

    public void setUser(User user) {
        currentUser = user;
    }

    @FXML
    public void initialize() {
        tblProducts.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colImage.setCellValueFactory(new PropertyValueFactory<>("imagePath"));
        colImage.setCellFactory(column -> new TableCell<Product, String>() {
            private final ImageView imageView = new ImageView();
            {
                imageView.setFitWidth(32);
                imageView.setFitHeight(32);
                imageView.setPreserveRatio(true);
            }
            @Override
            protected void updateItem(String path, boolean empty) {
                super.updateItem(path, empty);
                if (empty || path == null || path.isBlank() || !new File(path).isFile()) {
                    setGraphic(null);
                } else {
                    imageView.setImage(new Image(new File(path).toURI().toString(), 32, 32, true, true));
                    setGraphic(imageView);
                }
            }
        });
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colSku.setCellValueFactory(new PropertyValueFactory<>("sku"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("addedDate"));
        colActions.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyObjectWrapper<>(cell.getValue()));
        colActions.setCellFactory(column -> new TableCell<Product, Product>() {
            private final Button editButton = actionButton("fas-edit", "تعديل", false);
            private final Button deleteButton = actionButton("fas-trash-alt", "حذف", true);
            private final Button historyButton = actionButton("fas-history", "حركات المخزون", false);
            private final Button movementButton = actionButton("fas-exchange-alt", "تسجيل حركة", false);
            private final javafx.scene.layout.HBox actions =
                    new javafx.scene.layout.HBox(3, editButton, movementButton, historyButton, deleteButton);

            {
                editButton.setOnAction(event -> editProduct(getTableView().getItems().get(getIndex())));
                deleteButton.setOnAction(event -> deleteProduct(getTableView().getItems().get(getIndex())));
                historyButton.setOnAction(event -> showMovements(getTableView().getItems().get(getIndex())));
                movementButton.setOnAction(event -> recordMovement(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Product product, boolean empty) {
                super.updateItem(product, empty);
                setGraphic(empty ? null : actions);
            }
        });
        tblProducts.setRowFactory(table -> new TableRow<>() {
            @Override
            protected void updateItem(Product product, boolean empty) {
                super.updateItem(product, empty);
                getStyleClass().remove("low-stock");
                if (!empty && product != null && product.getQuantity() <= 5) {
                    getStyleClass().add("low-stock");
                }
            }
        });
        cmbSort.setItems(FXCollections.observableArrayList("الاسم", "السعر", "الكمية", "التاريخ"));
        cmbSort.setValue("الاسم");
        loadCategories();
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
            Category selected = cmbCategory == null ? null : cmbCategory.getValue();
            Integer categoryId = selected == null || selected.getId() == 0 ? null : selected.getId();
            String sort = cmbSort == null ? "الاسم" : cmbSort.getValue();
            tblProducts.setItems(FXCollections.observableArrayList(
                    productDAO.findAll(txtSearch == null ? "" : txtSearch.getText(), categoryId, sort)));
        } catch (Exception ex) {
            AlertUtil.error("تعذر تحميل المنتجات. حاول تحديث الصفحة.", ex);
        }
    }

    @FXML
    private void addProduct() {
        editProduct(null);
    }

    private void deleteProduct(Product product) {
        if (AlertUtil.confirm("هل أنت متأكد من حذف هذا العنصر؟")) {
            try {
                productDAO.delete(product.getId(), currentUser == null ? null : currentUser.getId(),
                        currentUser == null ? "system" : currentUser.getUsername());
                refresh();
            } catch (Exception ex) {
                AlertUtil.error("تعذر حذف المنتج. حاول مرة أخرى.", ex);
            }
        }
    }

    private void loadCategories() {
        try {
            List<Category> categories = categoryDAO.findAll();
            categories.add(0, new Category(0, "كل التصنيفات", ""));
            cmbCategory.setItems(FXCollections.observableArrayList(categories));
            cmbCategory.setValue(categories.get(0));
        } catch (Exception ex) {
            AlertUtil.error("تعذر تحميل التصنيفات.", ex);
        }
    }

    public void selectProduct(int productId) {
        for (Product product : tblProducts.getItems()) {
            if (product.getId() == productId) {
                tblProducts.getSelectionModel().select(product);
                tblProducts.scrollTo(product);
                break;
            }
        }
    }

    private void showMovements(Product product) {
        try {
            ListView<StockMovementDAO.Movement> history = new ListView<>(
                    FXCollections.observableArrayList(movementDAO.findByProduct(product.getId())));
            history.setPrefHeight(300);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("حركات المخزون · " + product.getName());
            alert.setHeaderText("الرصيد الحالي: " + product.getQuantity());
            alert.getDialogPane().setContent(history);
            AlertUtil.styleDialog(alert.getDialogPane());
            alert.showAndWait();
        } catch (Exception ex) {
            AlertUtil.error("تعذر تحميل سجل حركة المخزون.", ex);
        }
    }

    private void recordMovement(Product product) {
            ChoiceDialog<String> typeDialog = new ChoiceDialog<>("وارد", "وارد", "صادر");
            typeDialog.setTitle("تسجيل حركة مخزون");
            typeDialog.setHeaderText(product.getName() + " · الرصيد الحالي " + product.getQuantity());
            typeDialog.setContentText("نوع الحركة:");
            AlertUtil.styleDialog(typeDialog.getDialogPane());
            typeDialog.showAndWait().ifPresent(selectedType -> {
                TextField quantity = new TextField();
                TextField note = new TextField();
                GridPane grid = new GridPane();
                grid.setHgap(10);
                grid.setVgap(9);
                grid.addRow(0, new Label("الكمية"), quantity);
                grid.addRow(1, new Label("ملاحظة"), note);
                Dialog<ButtonType> dialog = new Dialog<>();
                dialog.setTitle("تفاصيل الحركة");
                ButtonType save = new ButtonType("حفظ", ButtonBar.ButtonData.OK_DONE);
                dialog.getDialogPane().getButtonTypes().addAll(save,
                        new ButtonType("إلغاء", ButtonBar.ButtonData.CANCEL_CLOSE));
                AlertUtil.styleDialog(dialog.getDialogPane());
                dialog.getDialogPane().setContent(grid);
                dialog.showAndWait().ifPresent(result -> {
                    if (result != save) return;
                    try {
                        int amount = Validator.positiveQuantity(quantity.getText());
                        movementDAO.record(product.getId(), "وارد".equals(selectedType) ? "IN" : "OUT",
                                amount, note.getText().trim(), currentUser == null ? null : currentUser.getId());
                        refresh();
                    } catch (Exception ex) {
                        if (ex instanceof IllegalArgumentException) {
                            AlertUtil.error(ex.getMessage());
                        } else {
                            AlertUtil.error("تعذر تسجيل حركة المخزون.", ex);
                        }
                    }
                });
        });
    }

    private void editProduct(Product existing) {
        try {
            List<Category> categories = categoryDAO.findAll();
            if (categories.isEmpty()) {
                AlertUtil.warning("أضف تصنيفًا قبل إضافة المنتجات.");
                return;
            }

            Dialog<Product> dialog = new Dialog<>();
            dialog.setTitle(existing == null ? "إضافة منتج" : "تعديل منتج");
            dialog.initOwner(tblProducts.getScene().getWindow());
            ButtonType saveType = new ButtonType("حفظ", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelType = new ButtonType("إلغاء", ButtonBar.ButtonData.CANCEL_CLOSE);
            dialog.getDialogPane().getButtonTypes().addAll(saveType, cancelType);
            AlertUtil.styleDialog(dialog.getDialogPane());
            dialog.getDialogPane().getStyleClass().add("form-dialog");
            dialog.getDialogPane().prefWidthProperty().bind(
                    Bindings.max(560, tblProducts.getScene().widthProperty().multiply(0.72)));

            TextField name = new TextField(existing == null ? "" : existing.getName());
            TextField sku = new TextField(existing == null ? "" : existing.getSku());
            ComboBox<Category> category = new ComboBox<>(FXCollections.observableArrayList(categories));
            TextField price = new TextField(existing == null ? "" : String.valueOf(existing.getPrice()));
            TextField quantity = new TextField(existing == null ? "" : String.valueOf(existing.getQuantity()));
            TextArea description = new TextArea(existing == null ? "" : existing.getDescription());
            TextField barcode = new TextField(existing == null ? "" : safe(existing.getBarcode()));
            TextField imagePath = new TextField(existing == null ? "" : safe(existing.getImagePath()));
            imagePath.setEditable(false);
            Button chooseImage = new Button("اختيار صورة");
            chooseImage.getStyleClass().add("secondary-button");
            javafx.scene.layout.HBox imageRow = new javafx.scene.layout.HBox(7, imagePath, chooseImage);
            GridPane.setHgrow(imagePath, Priority.ALWAYS);
            chooseImage.setOnAction(event -> chooseImage(imagePath, tblProducts.getScene().getWindow()));
            ComboBox<Supplier> supplier = new ComboBox<>(
                    FXCollections.observableArrayList(supplierDAO.findAll("")));
            supplier.setPromptText("اختياري");
            DatePicker date = new DatePicker(existing == null ? LocalDate.now() : existing.getAddedDate());
            Label nameError = errorLabel();
            Label skuError = errorLabel();
            Label categoryError = errorLabel();
            Label priceError = errorLabel();
            Label quantityError = errorLabel();
            Label dateError = errorLabel();
            styleInput(name);
            styleInput(sku);
            styleInput(category);
            styleInput(price);
            styleInput(quantity);
            styleInput(description);
            styleInput(barcode);
            styleInput(supplier);
            styleInput(date);
            category.setMaxWidth(Double.MAX_VALUE);
            supplier.setMaxWidth(Double.MAX_VALUE);
            description.setPrefRowCount(2);

            GridPane grid = new GridPane();
            grid.getStyleClass().add("form-grid");
            grid.setHgap(12);
            grid.setVgap(8);
            addField(grid, 0, 0, "اسم المنتج", name, nameError);
            addField(grid, 2, 0, "الكود SKU", sku, skuError);
            addField(grid, 0, 1, "التصنيف", category, categoryError);
            addField(grid, 2, 1, "السعر", price, priceError);
            addField(grid, 0, 2, "الكمية", quantity, quantityError);
            addField(grid, 2, 2, "تاريخ الإضافة", date, dateError);
            addField(grid, 0, 3, "الوصف", description, errorLabel());
            GridPane.setColumnSpan(description.getParent(), 3);
            addField(grid, 0, 4, "الباركود", barcode, errorLabel());
            addField(grid, 2, 4, "المورد", supplier, errorLabel());
            addField(grid, 0, 5, "صورة المنتج", imageRow, errorLabel());
            GridPane.setColumnSpan(imageRow.getParent(), 3);
            GridPane.setHgrow(description, Priority.ALWAYS);
            dialog.getDialogPane().setContent(grid);

            if (existing != null) {
                for (Category item : categories) {
                    if (item.getId() == existing.getCategoryId()) {
                        category.setValue(item);
                        break;
                    }
                }
                for (Supplier item : supplier.getItems()) {
                    if (item.getId() == existing.getSupplierId()) {
                        supplier.setValue(item);
                        break;
                    }
                }
            }

            Node saveButton = dialog.getDialogPane().lookupButton(saveType);
            saveButton.getStyleClass().add("primary-button");
            saveButton.addEventFilter(ActionEvent.ACTION, event -> {
                boolean valid = true;
                valid &= showFieldError(nameError, name.getText().isBlank(), "اسم المنتج مطلوب.");
                valid &= showFieldError(skuError, sku.getText().isBlank(), "كود SKU مطلوب.");
                valid &= showFieldError(categoryError, category.getValue() == null, "اختر تصنيفًا.");
                valid &= showFieldError(dateError, date.getValue() == null, "اختر تاريخ الإضافة.");
                valid &= showFieldError(priceError, !isValidPrice(price.getText()), "أدخل سعرًا أكبر من صفر.");
                valid &= showFieldError(quantityError, !isValidQuantity(quantity.getText()), "أدخل كمية صحيحة أكبر من صفر.");
                if (!valid) {
                    event.consume();
                }
            });
            dialog.setResultConverter(button -> {
                if (button != saveType) {
                    return null;
                }
                Product product = existing == null ? new Product() : existing;
                product.setName(name.getText().trim());
                product.setSku(sku.getText().trim());
                product.setCategoryId(category.getValue().getId());
                product.setCategoryName(category.getValue().getName());
                product.setPrice(Validator.positivePrice(price.getText()));
                product.setQuantity(Validator.positiveQuantity(quantity.getText()));
                product.setDescription(description.getText());
                product.setAddedDate(date.getValue());
                product.setBarcode(barcode.getText().trim());
                product.setImagePath(imagePath.getText().isBlank() ? null : imagePath.getText());
                product.setSupplierId(supplier.getValue() == null ? 0 : supplier.getValue().getId());
                product.setSupplierName(supplier.getValue() == null ? null : supplier.getValue().getName());
                return product;
            });

            dialog.showAndWait().ifPresent(product -> {
                try {
                    if (existing == null) {
                        productDAO.create(product, currentUser == null ? null : currentUser.getId(),
                                currentUser == null ? "system" : currentUser.getUsername());
                    } else {
                        productDAO.update(product, currentUser == null ? null : currentUser.getId(),
                                currentUser == null ? "system" : currentUser.getUsername());
                    }
                    refresh();
                } catch (Exception ex) {
                    AlertUtil.error("تعذر حفظ المنتج. تحقق من عدم تكرار SKU.", ex);
                }
            });
        } catch (Exception ex) {
            AlertUtil.error("تعذر فتح نموذج المنتج.", ex);
        }
    }

    private void chooseImage(TextField imagePath, Window window) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("اختيار صورة المنتج");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "صور", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File selected = chooser.showOpenDialog(window);
        if (selected != null) imagePath.setText(selected.getAbsolutePath());
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void addField(GridPane grid, int labelColumn, int row, String title, Node field, Label error) {
        Label label = new Label(title);
        label.getStyleClass().add("field-label");
        javafx.scene.layout.VBox fieldBox = new javafx.scene.layout.VBox(3, field, error);
        grid.add(label, labelColumn, row);
        grid.add(fieldBox, labelColumn + 1, row);
        GridPane.setHgrow(fieldBox, Priority.ALWAYS);
        GridPane.setHgrow(field, Priority.ALWAYS);
    }

    private Label errorLabel() {
        Label label = new Label();
        label.getStyleClass().add("form-field-error");
        label.setVisible(false);
        label.setManaged(false);
        return label;
    }

    private void styleInput(Control input) {
        input.getStyleClass().add("dialog-field");
    }

    private boolean showFieldError(Label label, boolean hasError, String message) {
        label.setText(hasError ? message : "");
        label.setVisible(hasError);
        label.setManaged(hasError);
        return !hasError;
    }

    private boolean isValidPrice(String value) {
        try {
            Validator.positivePrice(value);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private boolean isValidQuantity(String value) {
        try {
            Validator.positiveQuantity(value);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
