package com.nutrimatch.ui.modal;

import com.nutrimatch.model.HasilBiometrik;
import com.nutrimatch.model.MenuMakanan;
import com.nutrimatch.ui.AppTheme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Interactive Modal Dialog displaying nutritional content of a dish (MenuMakanan)
 * and comparing it in percentage against the user's daily biometric targets (Output 1).
 */
public class ModalGiziMenuDialog extends Stage {

    public ModalGiziMenuDialog(Stage owner, MenuMakanan menu, HasilBiometrik bio) {
        initModality(Modality.APPLICATION_MODAL);
        initOwner(owner);
        setTitle("Kandungan Gizi Menu — " + (menu != null ? menu.getNama() : ""));
        setResizable(false);

        VBox content = new VBox(20);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: " + AppTheme.COLOR_BG_APP + ";");
        content.setPrefWidth(660);

        if (menu != null) {
            // Header
            VBox header = new VBox(4);
            Label lblNama = new Label(menu.getNama());
            lblNama.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
            lblNama.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

            String metode = (menu.getResep() != null) ? menu.getResep().getMetodeMasakDefault() : "Rebus/Kukus";
            Label lblSub = new Label(String.format("Porsi Standar: %.0f gram | Metode Olah Default: %s | Skor SAW: %.4f",
                    menu.getServingWeightGram(), metode, menu.getSawScore()));
            lblSub.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
            lblSub.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
            header.getChildren().addAll(lblNama, lblSub);

            // Comparison Table Card
            VBox compCard = new VBox(12);
            compCard.setPadding(new Insets(18));
            compCard.setStyle(AppTheme.getCardStyle());

            Label lblTableTitle = new Label("Perbandingan terhadap Kebutuhan Harian Pengguna (Output 1):");
            lblTableTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            lblTableTitle.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));

            GridPane grid = new GridPane();
            grid.setHgap(15);
            grid.setVgap(12);

            // Column Headers
            Label hNutrisi = createHeadLabel("Parameter Nutrisi");
            Label hMenu = createHeadLabel("Per Sajian Menu");
            Label hTarget = createHeadLabel("Target Harian");
            Label hPct = createHeadLabel("% Pemenuhan");

            grid.add(hNutrisi, 0, 0);
            grid.add(hMenu, 1, 0);
            grid.add(hTarget, 2, 0);
            grid.add(hPct, 3, 0);

            // Data Rows
            addComparisonRow(grid, 1, "Energi (Kalori)", menu.getKalori(), "kkal",
                    bio != null ? bio.getTargetKaloriHarian() : 2000.0);

            addComparisonRow(grid, 2, "Karbohidrat", menu.getKarbohidrat(), "g",
                    bio != null ? bio.getTargetKarbohidratGram() : 275.0);

            addComparisonRow(grid, 3, "Protein", menu.getProtein(), "g",
                    bio != null ? bio.getTargetProteinGram() : 100.0);

            addComparisonRow(grid, 4, "Lemak Total", menu.getLemak(), "g",
                    bio != null ? bio.getTargetLemakGram() : 55.0);

            addComparisonRow(grid, 5, "Natrium (Batas)", menu.getNatrium(), "mg",
                    bio != null ? bio.getBatasNatriumMg() : 2000.0);

            addComparisonRow(grid, 6, "Kolesterol (Batas)", menu.getKolesterol(), "mg",
                    bio != null ? bio.getBatasKolesterolMg() : 300.0);

            compCard.getChildren().addAll(lblTableTitle, grid);

            // Recipe Factors Info Box
            VBox factorBox = new VBox(5);
            factorBox.setPadding(new Insets(12, 16, 12, 16));
            factorBox.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 8px; -fx-border-color: #cbd5e1; -fx-border-radius: 8px;");

            double serapan = (menu.getResep() != null) ? menu.getResep().getFaktorSerapanMinyak() : 1.0;
            double retensi = (menu.getResep() != null) ? (menu.getResep().getFaktorDegradasiVit() * 100.0) : 70.0;

            Label lblFactor = new Label(String.format("Faktor Serapan Minyak Default: %.2fx | Estimasi Retensi Vitamin C: %.0f%%",
                    serapan, retensi));
            lblFactor.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));
            lblFactor.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));

            Label lblNote = new Label("Catatan: Anda dapat mengubah gramasi bahan dan teknik memasak secara bebas pada tombol 'Resep & Simulator'.");
            lblNote.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11));
            lblNote.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));

            factorBox.getChildren().addAll(lblFactor, lblNote);

            // Close Button
            Button btnClose = new Button("Tutup");
            AppTheme.stylePrimaryButton(btnClose);
            btnClose.setPrefWidth(120);
            btnClose.setOnAction(e -> close());

            HBox btnBox = new HBox(btnClose);
            btnBox.setAlignment(Pos.CENTER_RIGHT);

            content.getChildren().addAll(header, compCard, factorBox, btnBox);
        }

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: " + AppTheme.COLOR_BG_APP + ";");

        Scene scene = new Scene(scroll, 680, 520);
        setScene(scene);
    }

    private Label createHeadLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        lbl.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
        return lbl;
    }

    private void addComparisonRow(GridPane grid, int row, String label, double menuVal, String unit, double targetVal) {
        Label lblName = new Label(label);
        lblName.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));

        Label lblMenu = new Label(String.format("%.1f %s", menuVal, unit));
        lblMenu.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        lblMenu.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

        Label lblTarget = new Label(String.format("%.1f %s", targetVal, unit));
        lblTarget.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));

        double ratio = (targetVal > 0) ? (menuVal / targetVal) : 0.0;
        double pct = ratio * 100.0;

        ProgressBar pb = new ProgressBar(Math.min(1.0, ratio));
        pb.setPrefWidth(70);

        Label lblPct = new Label(String.format("%.1f%%", pct));
        lblPct.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        if (pct > 50.0) {
            lblPct.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_ALERT_RED));
        } else {
            lblPct.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_SUCCESS_GREEN));
        }

        HBox pctBox = new HBox(6, pb, lblPct);
        pctBox.setAlignment(Pos.CENTER_LEFT);

        grid.add(lblName, 0, row);
        grid.add(lblMenu, 1, row);
        grid.add(lblTarget, 2, row);
        grid.add(pctBox, 3, row);
    }
}
