package com.pms.controller;

import com.pms.dao.ProductDAO;
import com.pms.dao.DashboardDAO;
import com.pms.dao.StockMovementDAO;
import com.pms.model.Product;
import com.pms.model.User;
import com.pms.service.SettingsService;
import com.pms.util.AlertUtil;
import com.pms.util.Validator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;

public class DashboardController {
    @FXML private Label lblProductCount;
    @FXML private Label lblInventoryValue;
    @FXML private Label lblLowStock;
    @FXML private PieChart categoryChart;
    @FXML private BarChart<String, Number> salesChart;
    @FXML private ListView<String> topProductsList;
    @FXML private ListView<Product> lowStockList;
    private final ProductDAO productDAO = new ProductDAO();
    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final StockMovementDAO movementDAO = new StockMovementDAO();
    private final SettingsService settings = new SettingsService();
    private User currentUser;

    public void setUser(User user) {
        currentUser = user;
    }

    public void refresh() {
        if (lblProductCount == null) {
            return;
        }
        try {
            lblProductCount.setText(String.valueOf(productDAO.count()));
            String currency = settings.getCurrency();
            int threshold = settings.getLowStockThreshold();
            lblInventoryValue.setText(String.format("%.2f %s", productDAO.inventoryValue(), currency));
            lblLowStock.setText(String.valueOf(productDAO.lowStockCount(threshold)));
            categoryChart.getData().clear();
            for (ProductDAO.CategoryTotal item : productDAO.categoryTotals()) {
                categoryChart.getData().add(new PieChart.Data(item.getName(), item.getTotal()));
            }
            refreshSales();
            topProductsList.setItems(FXCollections.observableArrayList(dashboardDAO.topProducts()));
            lowStockList.setItems(FXCollections.observableArrayList(dashboardDAO.lowStock(threshold)));
        } catch (Exception ex) {
            AlertUtil.error("تعذر تحميل بيانات لوحة المعلومات.", ex);
        }
    }

    private void refreshSales() throws Exception {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("قيمة المبيعات");
        for (DashboardDAO.SalesDay day : dashboardDAO.lastSevenDays()) {
            series.getData().add(new XYChart.Data<>(day.getDate(), day.getTotal()));
        }
        salesChart.getData().setAll(series);
    }

    @FXML
    private void initialize() {
        lowStockList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Product product, boolean empty) {
                super.updateItem(product, empty);
                if (empty || product == null) {
                    setGraphic(null);
                } else {
                    Label name = new Label(product.getName() + " · " + product.getQuantity());
                    Button restock = new Button("تزويد");
                    restock.getStyleClass().add("secondary-button");
                    restock.setOnAction(event -> restock(product));
                    HBox row = new HBox(6, name, restock);
                    row.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
                    setGraphic(row);
                }
            }
        });
        refresh();
    }

    private void restock(Product product) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("إعادة تزويد المخزون");
        dialog.setHeaderText(product.getName());
        dialog.setContentText("الكمية الواردة:");
        AlertUtil.styleDialog(dialog.getDialogPane());
        dialog.showAndWait().ifPresent(value -> {
            try {
                movementDAO.record(product.getId(), "IN", Validator.positiveQuantity(value),
                        "تزويد سريع من لوحة المعلومات",
                        currentUser == null ? null : currentUser.getId());
                refresh();
            } catch (Exception ex) {
                if (ex instanceof IllegalArgumentException) {
                    AlertUtil.error(ex.getMessage());
                } else {
                    AlertUtil.error("تعذر تزويد المخزون.", ex);
                }
            }
        });
    }
}
