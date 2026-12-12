package com.pms.controller;

import com.pms.service.ReportService;
import com.pms.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;

public class ReportController {
    @FXML private Button btnCsv;
    @FXML private Label lblStatus;
    private final ReportService reportService = new ReportService();

    @FXML private void exportCsv() { export(false); }
    @FXML private void exportPdf() { export(true); }

    private void export(boolean pdf) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(pdf ? "تصدير تقرير PDF" : "تصدير تقرير CSV");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                pdf ? "PDF" : "CSV", pdf ? "*.pdf" : "*.csv"));
        chooser.setInitialFileName(pdf ? "products-report.pdf" : "products-report.csv");
        Window window = btnCsv.getScene().getWindow();
        File file = chooser.showSaveDialog(window);
        if (file == null) return;
        try {
            if (pdf) reportService.exportPdf(file);
            else reportService.exportCsv(file);
            lblStatus.setText("تم حفظ التقرير بنجاح: " + file.getAbsolutePath());
            lblStatus.setManaged(true);
            lblStatus.setVisible(true);
        } catch (Exception ex) {
            AlertUtil.error("تعذر تصدير التقرير. تحقق من صلاحية المسار وحاول مرة أخرى.", ex);
        }
    }
}
