package com.pms.service;

import com.pms.dao.CategoryDAO;
import com.pms.dao.ProductDAO;
import com.pms.dao.StockMovementDAO;
import com.pms.dao.SupplierDAO;
import com.pms.dao.UserDAO;
import com.pms.model.Category;
import com.pms.model.Product;
import com.pms.model.Supplier;
import com.pms.model.User;
import com.pms.util.DBConnection;
import com.pms.util.PasswordUtil;
import com.pms.util.Validator;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ProductManagementSystemTest {
    private static Path testFolder;

    @BeforeAll
    static void initializeDatabase() throws Exception {
        testFolder = Files.createTempDirectory("pms-test-");
        System.setProperty("pms.db.path", testFolder.resolve("test.db").toString());
        DBConnection.initialize();
    }

    @AfterAll
    static void removeTestFiles() throws Exception {
        Files.deleteIfExists(testFolder.resolve("products.csv"));
        Files.deleteIfExists(testFolder.resolve("products.pdf"));
        Files.deleteIfExists(testFolder.resolve("test.db"));
        Files.deleteIfExists(testFolder);
    }

    @Test
    void createsDefaultAdminWithHashedPassword() throws Exception {
        User admin = new UserDAO().findByUsername("arsinek");
        assertNotNull(admin);
        assertEquals("admin", admin.getRole());
        assertNotEquals("arsinek123", admin.getPasswordHash());
        assertTrue(PasswordUtil.verifyPassword("arsinek123", admin.getPasswordHash()));
        assertFalse(PasswordUtil.verifyPassword("wrong", admin.getPasswordHash()));
        assertEquals("arsinek", new AuthService().login("arsinek", "arsinek123").getUsername());
        assertThrows(IllegalArgumentException.class,
                () -> new AuthService().login("arsinek", "wrong"));
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement query = connection.prepareStatement("SELECT COUNT(*) FROM products");
             var results = query.executeQuery()) {
            assertTrue(results.next());
            assertEquals(3, results.getInt(1), "Fresh database should include all sample products");
        }

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement delete = connection.prepareStatement("DELETE FROM users WHERE username = ?")) {
            delete.setString(1, "arsinek");
            delete.executeUpdate();
        }
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement insert = connection.prepareStatement(
                     "INSERT INTO users(full_name, username, email, password_hash, role) VALUES(?, ?, ?, ?, 'admin')")) {
            insert.setString(1, "مدير النظام");
            insert.setString(2, "admin");
            insert.setString(3, "admin@pms.local");
            insert.setString(4, PasswordUtil.hashPassword("admin123"));
            insert.executeUpdate();
        }
        DBConnection.initialize();
        assertNull(new UserDAO().findByUsername("admin"));
        assertTrue(PasswordUtil.verifyPassword(
                "arsinek123", new UserDAO().findByUsername("arsinek").getPasswordHash()));
    }

    @Test
    void registrationRejectsInvalidAndDuplicateValues() throws Exception {
        AuthService auth = new AuthService();
        auth.register("Test User", "test-user", "test-user@example.com", "password8", "password8");
        assertEquals("employee", auth.login("test-user", "password8").getRole());
        assertThrows(IllegalArgumentException.class, () ->
                auth.register("Another User", "test-user", "another@example.com", "password8", "password8"));
        assertThrows(IllegalArgumentException.class, () ->
                auth.register("Another User", "another-user", "another@example.com", "password8", "different8"));
        assertThrows(IllegalArgumentException.class, () ->
                auth.register("", "empty-name", "empty-name@example.com", "password8", "password8"));
        assertThrows(IllegalArgumentException.class, () ->
                auth.register("Another User", "another-user", "bad-email", "password8", "password8"));
        assertThrows(IllegalArgumentException.class, () ->
                auth.register("Another User", "another-user", "another@example.com", "short", "short"));
        assertThrows(IllegalArgumentException.class, () ->
                auth.register("Another User", "another-user", "test-user@example.com", "password8", "password8"));
    }

    @Test
    void numericValidationRejectsInvalidAndNonPositiveValues() {
        assertEquals(2.5, Validator.positivePrice("2.5"));
        assertEquals(4, Validator.positiveQuantity("4"));
        assertThrows(IllegalArgumentException.class, () -> Validator.positivePrice("not-a-price"));
        assertThrows(IllegalArgumentException.class, () -> Validator.positivePrice("0"));
        assertThrows(IllegalArgumentException.class, () -> Validator.positiveQuantity("0"));
        assertThrows(IllegalArgumentException.class, () -> Validator.positiveQuantity("-1"));
    }

    @Test
    void productCrudFilteringAndCategoryDeleteWork() throws Exception {
        CategoryDAO categories = new CategoryDAO();
        ProductDAO products = new ProductDAO();
        Category category = new Category(0, "اختبار تصنيف", "للاختبار");
        categories.create(category);
        List<Category> storedCategories = categories.findAll();
        for (Category item : storedCategories) {
            if (item.getName().equals(category.getName())) {
                category = item;
                break;
            }
        }
        Product product = new Product(0, "منتج اختبار", "TEST-UNIQUE-001", category.getId(),
                category.getName(), 12.5, 3, "وصف", LocalDate.now());
        products.create(product);
        List<Product> matches = products.findAll("TEST-UNIQUE-001", category.getId(), "الكمية");
        assertEquals(1, matches.size());
        assertEquals(3, matches.get(0).getQuantity());
        assertTrue(products.lowStockCount(5) >= 1);
        assertTrue(products.inventoryValue() > 0);

        product.setId(matches.get(0).getId());
        product.setQuantity(9);
        products.update(product);
        assertEquals(9, products.findAll("TEST-UNIQUE-001", null, "الاسم").get(0).getQuantity());
        categories.delete(category.getId());
        assertNull(products.findAll("TEST-UNIQUE-001", null, "الاسم").get(0).getCategoryName());
        products.delete(product.getId());
    }

    @Test
    void supplierCrudAndStockMovementUpdateLinkedProduct() throws Exception {
        String unique = Long.toString(System.nanoTime());
        CategoryDAO categories = new CategoryDAO();
        ProductDAO products = new ProductDAO();
        SupplierDAO suppliers = new SupplierDAO();
        StockMovementDAO movements = new StockMovementDAO();
        Category category = new Category(0, "تصنيف مورد " + unique, "");
        categories.create(category);
        for (Category item : categories.findAll()) {
            if (item.getName().equals(category.getName())) {
                category = item;
                break;
            }
        }

        Supplier supplier = new Supplier(0, "مورد اختبار " + unique, "جهة اتصال",
                "01000000000", "supplier@example.com", "", "");
        suppliers.save(supplier);
        for (Supplier item : suppliers.findAll(supplier.getName())) {
            if (item.getName().equals(supplier.getName())) {
                supplier = item;
                break;
            }
        }
        assertTrue(supplier.getId() > 0);

        String sku = "SUPPLIER-" + unique;
        Product product = new Product(0, "منتج مورد", sku, category.getId(), category.getName(),
                15, 4, "", LocalDate.now());
        product.setSupplierId(supplier.getId());
        product.setSupplierName(supplier.getName());
        products.create(product);
        Product saved = products.findAll(sku, null, "الاسم").get(0);
        assertEquals(supplier.getId(), saved.getSupplierId());

        movements.record(saved.getId(), "OUT", 2, "اختبار حركة", null);
        assertEquals(2, products.findAll(sku, null, "الاسم").get(0).getQuantity());
        assertEquals(2, movements.findByProduct(saved.getId()).size());

        supplier.setContactName("جهة اتصال محدثة");
        suppliers.save(supplier);
        assertEquals("جهة اتصال محدثة", suppliers.findAll(supplier.getName()).get(0).getContactName());
        suppliers.delete(supplier.getId());
        Product withoutSupplier = products.findAll(sku, null, "الاسم").get(0);
        assertEquals(0, withoutSupplier.getSupplierId());
        assertNull(withoutSupplier.getSupplierName());
        products.delete(saved.getId());
        categories.delete(category.getId());
    }

    @Test
    void exportsCsvAndPdfFiles() throws Exception {
        ReportService reports = new ReportService();
        Path csv = testFolder.resolve("products.csv");
        Path pdf = testFolder.resolve("products.pdf");
        reports.exportCsv(csv.toFile());
        reports.exportPdf(pdf.toFile());
        assertTrue(Files.size(csv) > 20);
        assertTrue(Files.size(pdf) > 100);
    }

    @Test
    void allFxmlScreensLoad() throws Exception {
        Platform.startup(() -> { });
        try {
            FutureTask<Void> loadScreens = new FutureTask<>(() -> {
                try (var regularFont = getClass().getResourceAsStream("/fonts/Cairo-Regular.ttf");
                     var boldFont = getClass().getResourceAsStream("/fonts/Cairo-Bold.ttf")) {
                    assertNotNull(regularFont);
                    assertNotNull(boldFont);
                    assertNotNull(Font.loadFont(regularFont, 14));
                    assertNotNull(Font.loadFont(boldFont, 14));
                }
                String[] screens = {"login", "register", "main", "dashboard", "products",
                        "categories", "suppliers", "reports", "about"};
                for (String screen : screens) {
                    Parent root = FXMLLoader.load(getClass().getResource("/fxml/" + screen + ".fxml"));
                    assertNotNull(root, screen + " should load");
                    Scene scene = new Scene(root, 1000, 680);
                    scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
                    root.applyCss();
                    if ("about".equals(screen)) {
                        assertEquals(1, root.lookupAll(".scroll-pane").size(),
                                "About screen should have one ScrollPane");
                    }
                }
                return null;
            });
            Platform.runLater(loadScreens);
            loadScreens.get(20, TimeUnit.SECONDS);
        } finally {
            Platform.exit();
        }
    }
}
