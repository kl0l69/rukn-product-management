package com.pms.controller;

import com.pms.model.User;
import com.pms.dao.ProductDAO;
import com.pms.model.Product;
import com.pms.util.AlertUtil;
import com.pms.util.ThemeManager;
import com.pms.view.SceneManager;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.geometry.NodeOrientation;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class MainWindowController {
    @FXML private StackPane contentPane;
    @FXML private Label lblCurrentUser;
    @FXML private Label lblCurrentRole;
    @FXML private Button navDashboard;
    @FXML private Button navProducts;
    @FXML private Button navCategories;
    @FXML private Button navSuppliers;
    @FXML private Button navReports;
    @FXML private Button navAbout;
    @FXML private ToggleButton toggleDarkMode;
    private final ProductDAO productDAO = new ProductDAO();
    private User currentUser;

    public void setUser(User user) {
        currentUser = user;
        lblCurrentUser.setText(user.getUsername());
        lblCurrentRole.setText("admin".equalsIgnoreCase(user.getRole()) ? "مدير النظام" : "مستخدم");
        toggleDarkMode.setSelected(ThemeManager.isDarkMode());
        showDashboard();
    }

    @FXML private void showDashboard() { setActive(navDashboard); load("/fxml/dashboard.fxml"); }
    @FXML private void showProducts() { setActive(navProducts); load("/fxml/products.fxml"); }
    @FXML private void showCategories() { setActive(navCategories); load("/fxml/categories.fxml"); }
    @FXML private void showSuppliers() { setActive(navSuppliers); load("/fxml/suppliers.fxml"); }
    @FXML private void showReports() { setActive(navReports); load("/fxml/reports.fxml"); }
    @FXML private void showAbout() { setActive(navAbout); load("/fxml/about.fxml"); }

    @FXML
    private void toggleDarkMode() {
        boolean darkMode = toggleDarkMode.isSelected();
        ThemeManager.setDarkMode(darkMode);
        ThemeManager.apply(contentPane.getScene().getRoot());
        toggleDarkMode.setText(darkMode ? "الوضع الفاتح" : "الوضع الداكن");
    }

    public void openQuickSearch() {
        Dialog<SearchEntry> dialog = new Dialog<>();
        dialog.setTitle("بحث سريع");
        dialog.initOwner(contentPane.getScene().getWindow());
        ButtonType closeType = new ButtonType("إغلاق", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeType);
        AlertUtil.styleDialog(dialog.getDialogPane());
        dialog.getDialogPane().setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("ابحث عن منتج أو شاشة...");
        ListView<SearchEntry> results = new ListView<>();
        results.setPrefHeight(300);
        results.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(SearchEntry entry, boolean empty) {
                super.updateItem(entry, empty);
                setText(empty || entry == null ? null : entry.label);
            }
        });
        VBox content = new VBox(10, searchField, results);
        content.getStyleClass().add("quick-search");
        dialog.getDialogPane().setContent(content);

        ChangeListener<String> searchListener = (observable, oldValue, newValue) ->
                updateSearchResults(results, newValue);
        searchField.textProperty().addListener(searchListener);
        updateSearchResults(results, "");
        dialog.setResultConverter(button -> button == closeType ? null : results.getSelectionModel().getSelectedItem());
        results.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && results.getSelectionModel().getSelectedItem() != null) {
                dialog.setResult(results.getSelectionModel().getSelectedItem());
                dialog.close();
            }
        });
        results.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER
                    && results.getSelectionModel().getSelectedItem() != null) {
                dialog.setResult(results.getSelectionModel().getSelectedItem());
                dialog.close();
            }
        });
        dialog.showAndWait().ifPresent(this::openSearchEntry);
    }

    private void updateSearchResults(ListView<SearchEntry> results, String query) {
        String text = query == null ? "" : query.trim().toLowerCase();
        List<SearchEntry> entries = new ArrayList<>();
        addScreen(entries, "لوحة المعلومات", "/fxml/dashboard.fxml", text);
        addScreen(entries, "المنتجات", "/fxml/products.fxml", text);
        addScreen(entries, "التصنيفات", "/fxml/categories.fxml", text);
        addScreen(entries, "الموردون", "/fxml/suppliers.fxml", text);
        addScreen(entries, "التقارير", "/fxml/reports.fxml", text);
        addScreen(entries, "عن المشروع", "/fxml/about.fxml", text);
        try {
            if (!text.isEmpty()) {
                for (Product product : productDAO.findAll(query, null, "الاسم")) {
                    if (entries.size() >= 20) {
                        break;
                    }
                    entries.add(new SearchEntry(product.getName() + " · " + product.getSku(),
                            null, product.getId()));
                }
            }
        } catch (Exception ex) {
            AlertUtil.error("تعذر البحث عن المنتجات.", ex);
        }
        results.setItems(FXCollections.observableArrayList(entries));
    }

    private void addScreen(List<SearchEntry> entries, String name, String path, String query) {
        if (query.isEmpty() || name.toLowerCase().contains(query)) {
            entries.add(new SearchEntry("شاشة: " + name, path, 0));
        }
    }

    private void openSearchEntry(SearchEntry entry) {
        if (entry.productId > 0) {
            setActive(navProducts);
            loadProducts(entry.productId);
        } else if (entry.path != null) {
            navigateTo(entry.path);
        }
    }

    private void navigateTo(String path) {
        if (path.endsWith("dashboard.fxml")) showDashboard();
        else if (path.endsWith("products.fxml")) showProducts();
        else if (path.endsWith("categories.fxml")) showCategories();
        else if (path.endsWith("suppliers.fxml")) showSuppliers();
        else if (path.endsWith("reports.fxml")) showReports();
        else showAbout();
    }

    private void setActive(Button activeButton) {
        Button[] buttons = {navDashboard, navProducts, navCategories, navSuppliers, navReports, navAbout};
        for (Button button : buttons) {
            button.getStyleClass().remove("sidebar-btn-active");
        }
        if (activeButton != null && !activeButton.getStyleClass().contains("sidebar-btn-active")) {
            activeButton.getStyleClass().add("sidebar-btn-active");
        }
    }

    private void load(String path) {
        load(path, 0);
    }

    private void loadProducts(int productId) {
        load("/fxml/products.fxml", productId);
    }

    private void load(String path, int selectedProductId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent page = loader.load();
            Object controller = loader.getController();
            if (controller instanceof DashboardController dashboard) {
                if (currentUser != null) dashboard.setUser(currentUser);
                dashboard.refresh();
            }
            if (controller instanceof ProductController products && selectedProductId > 0) {
                products.selectProduct(selectedProductId);
            }
            if (controller instanceof ProductController products && currentUser != null) {
                products.setUser(currentUser);
            }
            if (controller instanceof CategoryController categories && currentUser != null) {
                categories.setUser(currentUser);
            }
            if (controller instanceof SupplierController suppliers && currentUser != null) {
                suppliers.setUser(currentUser);
            }
            contentPane.getChildren().setAll(page);
        } catch (Exception ex) {
            AlertUtil.error("تعذر فتح الصفحة. حاول مرة أخرى.", ex);
        }
    }

    private static class SearchEntry {
        private final String label;
        private final String path;
        private final int productId;

        private SearchEntry(String label, String path, int productId) {
            this.label = label;
            this.path = path;
            this.productId = productId;
        }
    }

    @FXML
    private void logout() {
        try {
            Stage stage = (Stage) contentPane.getScene().getWindow();
            SceneManager.show(stage, "/fxml/login.fxml", "تسجيل الدخول", 1000, 680);
        } catch (Exception ex) {
            AlertUtil.error("تعذر تسجيل الخروج. حاول مرة أخرى.", ex);
        }
    }
}
