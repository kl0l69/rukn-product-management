package com.pms.service;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.pms.util.DBConnection;

import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class InvoiceService {
    public int createInvoice(List<InvoiceLine> lines, Integer userId, String username) throws Exception {
        if (lines == null || lines.isEmpty()) throw new IllegalArgumentException("أضف منتجًا واحدًا على الأقل.");
        double total = 0;
        for (InvoiceLine line : lines) {
            if (line.quantity <= 0 || line.unitPrice <= 0) {
                throw new IllegalArgumentException("تحقق من الكمية والسعر.");
            }
            total += line.quantity * line.unitPrice;
        }
        String invoiceNumber = "INV-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
                + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO invoices(invoice_number, total, user_id) VALUES(?, ?, ?)")) {
                    insert.setString(1, invoiceNumber);
                    insert.setDouble(2, total);
                    if (userId == null || userId <= 0) insert.setNull(3, Types.INTEGER);
                    else insert.setInt(3, userId);
                    insert.executeUpdate();
                }
                int invoiceId;
                try (PreparedStatement query = connection.prepareStatement("SELECT last_insert_rowid()");
                     ResultSet rs = query.executeQuery()) {
                    rs.next();
                    invoiceId = rs.getInt(1);
                }
                for (InvoiceLine line : lines) {
                    try (PreparedStatement update = connection.prepareStatement(
                            "UPDATE products SET quantity=quantity-? WHERE id=? AND quantity>=?")) {
                        update.setInt(1, line.quantity);
                        update.setInt(2, line.productId);
                        update.setInt(3, line.quantity);
                        if (update.executeUpdate() != 1) {
                            throw new IllegalArgumentException("المخزون غير كافٍ لأحد المنتجات.");
                        }
                    }
                    try (PreparedStatement item = connection.prepareStatement(
                            "INSERT INTO invoice_items(invoice_id, product_id, product_name, quantity, unit_price) "
                                    + "VALUES(?, ?, ?, ?, ?)")) {
                        item.setInt(1, invoiceId);
                        item.setInt(2, line.productId);
                        item.setString(3, line.productName);
                        item.setInt(4, line.quantity);
                        item.setDouble(5, line.unitPrice);
                        item.executeUpdate();
                    }
                    try (PreparedStatement movement = connection.prepareStatement(
                            "INSERT INTO stock_movements(product_id, type, quantity, note, user_id) "
                                    + "VALUES(?, 'OUT', ?, ?, ?)")) {
                        movement.setInt(1, line.productId);
                        movement.setInt(2, line.quantity);
                        movement.setString(3, "فاتورة " + invoiceNumber);
                        if (userId == null || userId <= 0) movement.setNull(4, Types.INTEGER);
                        else movement.setInt(4, userId);
                        movement.executeUpdate();
                    }
                }
                try (PreparedStatement activity = connection.prepareStatement(
                        "INSERT INTO activity_logs(user_id, username, action, details) VALUES(?, ?, 'إنشاء فاتورة', ?)")) {
                    if (userId == null || userId <= 0) activity.setNull(1, Types.INTEGER);
                    else activity.setInt(1, userId);
                    activity.setString(2, username == null ? "system" : username);
                    activity.setString(3, invoiceNumber + " · " + total);
                    activity.executeUpdate();
                }
                connection.commit();
                return invoiceId;
            } catch (Exception ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    public void exportPdf(int invoiceId, File file) throws Exception {
        Document document = new Document(PageSize.A4);
        try {
            PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();
            Font heading = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font body = new Font(Font.HELVETICA, 11);
            String number;
            double total;
            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement invoice = connection.prepareStatement(
                         "SELECT invoice_number, total, created_at FROM invoices WHERE id=?")) {
                invoice.setInt(1, invoiceId);
                try (ResultSet rs = invoice.executeQuery()) {
                    if (!rs.next()) throw new IllegalArgumentException("الفاتورة غير موجودة.");
                    number = rs.getString("invoice_number");
                    total = rs.getDouble("total");
                    document.add(new Paragraph("Invoice " + number, heading));
                    document.add(new Paragraph("Created: " + rs.getString("created_at"), body));
                }
                PdfPTable table = new PdfPTable(4);
                table.setWidthPercentage(100);
                table.setSpacingBefore(14);
                for (String column : new String[]{"Product", "Quantity", "Unit price", "Total"}) {
                    table.addCell(new Phrase(column, body));
                }
                try (PreparedStatement items = connection.prepareStatement(
                        "SELECT product_name, quantity, unit_price FROM invoice_items WHERE invoice_id=?")) {
                    items.setInt(1, invoiceId);
                    try (ResultSet rs = items.executeQuery()) {
                        while (rs.next()) {
                            int quantity = rs.getInt("quantity");
                            double price = rs.getDouble("unit_price");
                            table.addCell(new Phrase(rs.getString("product_name"), body));
                            table.addCell(new Phrase(String.valueOf(quantity), body));
                            table.addCell(new Phrase(String.format("%.2f", price), body));
                            table.addCell(new Phrase(String.format("%.2f", quantity * price), body));
                        }
                    }
                }
                document.add(table);
                document.add(new Paragraph("Total: " + String.format("%.2f", total), heading));
            }
        } finally {
            if (document.isOpen()) document.close();
        }
    }

    public static class InvoiceLine {
        private final int productId;
        private final String productName;
        private final int quantity;
        private final double unitPrice;
        public InvoiceLine(int productId, String productName, int quantity, double unitPrice) {
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }
    }
}
