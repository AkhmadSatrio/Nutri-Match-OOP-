package com.nutrimatch.ui.modal;

import com.nutrimatch.model.BahanMakanan;
import com.nutrimatch.service.SynergyAlertService;
import com.nutrimatch.ui.AppTheme;
import com.nutrimatch.ui.ImageLoaderUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Interactive Modal Dialog displaying granular 12-parameter nutritional profile,
 * edible portion (BDD %), effective calories, and clinical Nutrient Synergy Alert.
 */
public class ModalDetailBahanDialog extends Stage {

    public ModalDetailBahanDialog(Stage owner, BahanMakanan bahan) {
        initModality(Modality.APPLICATION_MODAL);
        initOwner(owner);
        setTitle("Detail Nutrisi Bahan Pangan — " + (bahan != null ? bahan.getNama() : ""));
        setResizable(false);

        VBox content = new VBox(20);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: " + AppTheme.COLOR_BG_APP + ";");
        content.setPrefWidth(680);

        if (bahan != null) {
            // 1. Header Row (Thumbnail + Key Metadata)
            HBox topRow = new HBox(20);
            topRow.setAlignment(Pos.CENTER_LEFT);
            topRow.setPadding(new Insets(16));
            topRow.setStyle(AppTheme.getCardStyle());

            Node imgNode = ImageLoaderUtil.createImageView(bahan.getFotoUrl(), 110, 110, bahan.getId());

            VBox metaBox = new VBox(5);
            Label lblNama = new Label(bahan.getNama() + " (" + bahan.getId() + ")");
            lblNama.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
            lblNama.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

            Label lblUrt = new Label("Takaran URT: " + bahan.getTakaranUrt());
            lblUrt.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));

            Label lblBdd = new Label(String.format("BDD (Bagian Dapat Dimakan): %.0f%%", bahan.getBddPersen()));
            lblBdd.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));

            Label lblKaloriEfektif = new Label(String.format("Kalori Efektif: %.2f kkal / 100g bruto", bahan.getKaloriEfektif()));
            lblKaloriEfektif.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            lblKaloriEfektif.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

            Label lblSaw = new Label(String.format("Skor SAW (Tahap 1): %.4f (Peringkat #%d)", bahan.getSawScore(), bahan.getRanking()));
            lblSaw.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));
            lblSaw.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_SECONDARY));

            metaBox.getChildren().addAll(lblNama, lblUrt, lblBdd, lblKaloriEfektif, lblSaw);
            HBox.setHgrow(metaBox, Priority.ALWAYS);

            topRow.getChildren().addAll(imgNode, metaBox);

            // 2. 12 Nutritional Parameters Grid (Format max 2 decimals)
            VBox paramCard = new VBox(10);
            paramCard.setPadding(new Insets(16));
            paramCard.setStyle(AppTheme.getCardStyle());

            Label lblGridTitle = new Label("Kandungan Gizi Lengkap per 100 gram (TKPI Kemenkes RI):");
            lblGridTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            lblGridTitle.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));

            GridPane grid = new GridPane();
            grid.setHgap(15);
            grid.setVgap(8);

            addParamCell(grid, 0, 0, "Kalori Dasar", String.format("%.2f kkal", bahan.getKalori()));
            addParamCell(grid, 1, 0, "Protein", String.format("%.2f g", bahan.getProtein()));
            addParamCell(grid, 2, 0, "Lemak", String.format("%.2f g", bahan.getLemak()));

            addParamCell(grid, 0, 1, "Karbohidrat", String.format("%.2f g", bahan.getKarbohidrat()));
            addParamCell(grid, 1, 1, "Serat Pangan", String.format("%.2f g", bahan.getSerat()));
            addParamCell(grid, 2, 1, "Kadar Air", String.format("%.2f g", bahan.getAir()));

            addParamCell(grid, 0, 2, "Zat Besi (Fe)", String.format("%.2f mg", bahan.getZatBesi()));
            addParamCell(grid, 1, 2, "Kalsium", String.format("%.2f mg", bahan.getKalsium()));
            addParamCell(grid, 2, 2, "Fosfor", String.format("%.2f mg", bahan.getFosfor()));

            addParamCell(grid, 0, 3, "Vitamin A", String.format("%.2f mcg", bahan.getVitaminA()));
            addParamCell(grid, 1, 3, "Vitamin B1", String.format("%.2f mg", bahan.getVitaminB1()));
            addParamCell(grid, 2, 3, "Vitamin C", String.format("%.2f mg", bahan.getVitaminC()));

            paramCard.getChildren().addAll(lblGridTitle, grid);

            // 3. Nutrient Synergy Alert Box
            SynergyAlertService synergyService = new SynergyAlertService();
            String synergySummary = synergyService.getFormattedSynergySummary(bahan);

            VBox synergyBox = new VBox(8);
            synergyBox.setPadding(new Insets(14, 18, 14, 18));
            synergyBox.setStyle("-fx-background-color: " + AppTheme.COLOR_SUCCESS_BG + "; -fx-background-radius: 8px; " +
                                "-fx-border-color: " + AppTheme.COLOR_SUCCESS_BORDER + "; -fx-border-radius: 8px; -fx-border-width: 1px;");

            Label lblSynTitle = new Label("🌿 Nutrient Synergy Alert (Klinis & Absorpsi Gizi):");
            lblSynTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            lblSynTitle.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_SUCCESS_GREEN));

            Label lblSynText = new Label(synergySummary);
            lblSynText.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
            lblSynText.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));
            lblSynText.setWrapText(true);

            synergyBox.getChildren().addAll(lblSynTitle, lblSynText);

            // 4. Close Button
            Button btnClose = new Button("Tutup");
            AppTheme.stylePrimaryButton(btnClose);
            btnClose.setPrefWidth(120);
            btnClose.setOnAction(e -> close());

            HBox btnBox = new HBox(btnClose);
            btnBox.setAlignment(Pos.CENTER_RIGHT);

            content.getChildren().addAll(topRow, paramCard, synergyBox, btnBox);
        }

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: " + AppTheme.COLOR_BG_APP + ";");

        Scene scene = new Scene(scroll, 700, 620);
        setScene(scene);
    }

    private void addParamCell(GridPane grid, int col, int row, String name, String val) {
        VBox cell = new VBox(2);
        cell.setPadding(new Insets(6, 10, 6, 10));
        cell.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 6px; -fx-border-color: #e2e8f0; -fx-border-radius: 6px;");

        Label lblName = new Label(name);
        lblName.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11));
        lblName.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));

        Label lblVal = new Label(val);
        lblVal.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        lblVal.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));

        cell.getChildren().addAll(lblName, lblVal);
        grid.add(cell, col, row);
        GridPane.setHgrow(cell, Priority.ALWAYS);
    }
}
