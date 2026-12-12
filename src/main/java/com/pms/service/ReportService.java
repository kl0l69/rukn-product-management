package com.pms.service;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.pms.dao.ProductDAO;
import com.pms.model.Product;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ReportService {
    private final ProductDAO productDAO = new ProductDAO();

    public void exportCsv(File file) throws Exception {
        List<Product> products = productDAO.findAll("", null, "الاسم");
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write('\ufeff');
            writer.write("ID,Name,SKU,Category,Price,Quantity,Description,Added Date");
            writer.newLine();
            for (Product p : products) {
                writer.write(csv(p.getId()) + "," + csv(p.getName()) + "," + csv(p.getSku()) + ","
                        + csv(p.getCategoryName()) + "," + csv(p.getPrice()) + "," + csv(p.getQuantity())
                        + "," + csv(p.getDescription()) + "," + csv(p.getAddedDate()));
                writer.newLine();
            }
        }
    }

    public void exportPdf(File file) throws Exception {
        List<Product> products = productDAO.findAll("", null, "الاسم");
        Document document = new Document(PageSize.A4.rotate());
        try {
            PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();
            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font textFont = createFont(9);
            Paragraph title = new Paragraph("Product Management System - Products Report", titleFont);
            title.setSpacingAfter(16);
            document.add(title);
            PdfPTable table = new PdfPTable(new float[]{1, 3, 2, 2, 1, 1, 2});
            table.setWidthPercentage(100);
            String[] headers = {"ID", "Name", "SKU", "Category", "Price", "Qty", "Added"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, textFont));
                cell.setPadding(5);
                table.addCell(cell);
            }
            for (Product p : products) {
                table.addCell(new Phrase(String.valueOf(p.getId()), textFont));
                table.addCell(new Phrase(safe(p.getName()), textFont));
                table.addCell(new Phrase(safe(p.getSku()), textFont));
                table.addCell(new Phrase(safe(p.getCategoryName()), textFont));
                table.addCell(new Phrase(String.format("%.2f", p.getPrice()), textFont));
                table.addCell(new Phrase(String.valueOf(p.getQuantity()), textFont));
                table.addCell(new Phrase(String.valueOf(p.getAddedDate()), textFont));
            }
            document.add(table);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
    }

    private Font createFont(float size) throws Exception {
        String windows = System.getenv("WINDIR");
        File arial = windows == null ? null : new File(windows, "Fonts\\arial.ttf");
        if (arial != null && arial.exists()) {
            BaseFont base = BaseFont.createFont(arial.getAbsolutePath(), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            return new Font(base, size);
        }
        return new Font(Font.HELVETICA, size);
    }

    private String safe(String value) { return value == null ? "" : value; }
    private String csv(Object value) {
        String text = value == null ? "" : String.valueOf(value);
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
