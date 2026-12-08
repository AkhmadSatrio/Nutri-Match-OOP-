package com.nutrimatch.ui.modal;

import com.nutrimatch.model.HasilSimulasiResep;
import com.nutrimatch.model.KomposisiBahan;
import com.nutrimatch.model.MenuMakanan;
import com.nutrimatch.model.Resep;
import com.nutrimatch.service.RecipeScalerService;
import com.nutrimatch.strategy.masak.CookingStrategyFactory;
import com.nutrimatch.ui.AppTheme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;

/**
 * Smart Kitchen Simulator Modal Dialog.
 * Enables real-time Dynamic Recipe Scaling (modifying primary ingredient grams)
 * and Cooking Multiplier recalculation via ComboBox (Mentah/Segar, Rebus/Kukus, Panggang, Tumis, Goreng).
 * Instantly updates ingredient gram weights, final calories, fat, vitamin C retention,
 * emits clinical warnings on Goreng, and displays full 6-7 step instructions with clean text wrapping.
 */
public class ModalResepScalerDialog extends Stage {

    private final MenuMakanan menu;
    private final RecipeScalerService scalerService;

    // Interactive Controls
    private TextField tfGramUtama;
    private ComboBox<String> cbMetodeMasak;
    private double standardMainGram;

    // Dynamic UI Outputs
    private Label lblRatio;
    private Label lblServingWeight;
    private Label lblKaloriAkhir;
    private Label lblKarboAkhir;
    private Label lblProteinAkhir;
    private Label lblLemakAkhir;
    private Label lblExtraOilKalori;
    private Label lblVitCRetention;
    private VBox bannerPeringatan;
    private Label lblPeringatanText;
    private VBox boxBahanList;

    public ModalResepScalerDialog(Stage owner, MenuMakanan menu) {
        this.menu = menu;
        this.scalerService = new RecipeScalerService();

        initModality(Modality.APPLICATION_MODAL);
        initOwner(owner);
        setTitle("Smart Kitchen Simulator & Resep — " + (menu != null ? menu.getNama() : ""));
        setResizable(true);

        VBox content = new VBox(20);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: " + AppTheme.COLOR_BG_APP + ";");
        content.setPrefWidth(780);

        buildContent(content);

        ScrollPane mainScroll = new ScrollPane(content);
        mainScroll.setFitToWidth(true);
        mainScroll.setStyle("-fx-background-color: transparent; -fx-background: " + AppTheme.COLOR_BG_APP + ";");

        Scene scene = new Scene(mainScroll, 820, 720);
        setScene(scene);

        // Run initial simulation
        triggerSimulation();
    }

    private void buildContent(VBox root) {
        if (menu == null || menu.getResep() == null) {
            root.getChildren().add(new Label("Data resep tidak ditemukan."));
            return;
        }

        Resep resep = menu.getResep();
        KomposisiBahan bahanUtama = resep.getBahanUtama();
        this.standardMainGram = (bahanUtama != null && bahanUtama.getTakaranStandarGram() > 0)
                ? bahanUtama.getTakaranStandarGram()
                : 100.0;

        // 1. Header Section
        VBox header = new VBox(4);
        Label lblTitle = new Label("Smart Kitchen Simulator: " + menu.getNama());
        lblTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        lblTitle.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

        String namaUtama = (bahanUtama != null && bahanUtama.getBahan() != null)
                ? bahanUtama.getBahan().getNama()
                : (bahanUtama != null ? bahanUtama.getIdBahan() : "Bahan Utama");
        Label lblSub = new Label(String.format("Bahan Utama Resep: %s (Standar Resep: %.0f gram). Ubah gramasi untuk menskalakan seluruh bumbu & nutrisi secara otomatis.",
                namaUtama, standardMainGram));
        lblSub.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        lblSub.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
        lblSub.setWrapText(true);
        header.getChildren().addAll(lblTitle, lblSub);

        // 2. Simulator Controls Card
        VBox controlCard = new VBox(12);
        controlCard.setPadding(new Insets(16, 20, 16, 20));
        controlCard.setStyle(AppTheme.getCardStyle());

        Label lblControlTitle = new Label("Kontrol Simulasi Dapur Interaktif:");
        lblControlTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        lblControlTitle.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));

        HBox controlsRow = new HBox(15);
        controlsRow.setAlignment(Pos.CENTER_LEFT);

        // Gram Input
        VBox gramBox = new VBox(4);
        Label lblGram = new Label("Gramasi Bahan Utama (g):");
        lblGram.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));

        tfGramUtama = new TextField(String.format("%.0f", standardMainGram));
        tfGramUtama.setPrefWidth(120);
        tfGramUtama.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-background-radius: 6px; -fx-padding: 7px;");
        tfGramUtama.textProperty().addListener((obs, oldVal, newVal) -> triggerSimulation());
        gramBox.getChildren().addAll(lblGram, tfGramUtama);

        Button btnReset = new Button("Reset Standar");
        AppTheme.styleSecondaryButton(btnReset);
        btnReset.setOnAction(e -> {
            tfGramUtama.setText(String.format("%.0f", standardMainGram));
            cbMetodeMasak.setValue(resep.getMetodeMasakDefault());
        });

        // Cooking Method ComboBox
        VBox methodBox = new VBox(4);
        Label lblMethod = new Label("Metode Memasak:");
        lblMethod.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));

        cbMetodeMasak = new ComboBox<>();
        cbMetodeMasak.getItems().addAll(CookingStrategyFactory.getAvailableMethods());
        cbMetodeMasak.setValue(resep.getMetodeMasakDefault() != null ? resep.getMetodeMasakDefault() : "Rebus/Kukus");
        cbMetodeMasak.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-background-radius: 6px; -fx-padding: 4px;");
        cbMetodeMasak.valueProperty().addListener((obs, oldVal, newVal) -> triggerSimulation());
        methodBox.getChildren().addAll(lblMethod, cbMetodeMasak);

        // Ratio & Serving Weight Display
        VBox ratioBox = new VBox(4);
        Label lblRatioTitle = new Label("Rasio & Berat Saji:");
        lblRatioTitle.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));

        lblRatio = new Label("Rasio Skala: 1.00x");
        lblRatio.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        lblRatio.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

        lblServingWeight = new Label(String.format("Porsi: %.0f g", menu.getServingWeightGram()));
        lblServingWeight.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        ratioBox.getChildren().addAll(lblRatioTitle, lblRatio, lblServingWeight);

        controlsRow.getChildren().addAll(gramBox, btnReset, methodBox, ratioBox);
        controlCard.getChildren().addAll(lblControlTitle, controlsRow);

        // 3. Clinical Warning Banner (Dynamic on Goreng)
        bannerPeringatan = new VBox(5);
        bannerPeringatan.setPadding(new Insets(12, 16, 12, 16));
        bannerPeringatan.setStyle("-fx-background-color: " + AppTheme.COLOR_ALERT_RED_BG + "; " +
                                 "-fx-background-radius: 8px; -fx-border-color: " + AppTheme.COLOR_ALERT_RED_BORDER + "; -fx-border-radius: 8px;");
        lblPeringatanText = new Label();
        lblPeringatanText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        lblPeringatanText.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_ALERT_RED));
        lblPeringatanText.setWrapText(true);
        bannerPeringatan.getChildren().add(lblPeringatanText);
        bannerPeringatan.setVisible(false);
        bannerPeringatan.setManaged(false);

        // 4. Real-time Nutrition Summary Grid
        VBox nutrCard = new VBox(10);
        nutrCard.setPadding(new Insets(16));
        nutrCard.setStyle(AppTheme.getCardStyle());

        Label lblNutrTitle = new Label("Hasil Estimasi Nilai Gizi Akhir (Terskala & Terfaktor Masak):");
        lblNutrTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        lblNutrTitle.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));

        GridPane gridNutr = new GridPane();
        gridNutr.setHgap(15);
        gridNutr.setVgap(10);

        lblKaloriAkhir = createStatLabel("0 kkal");
        lblKarboAkhir = createStatLabel("0 g");
        lblProteinAkhir = createStatLabel("0 g");
        lblLemakAkhir = createStatLabel("0 g");
        lblExtraOilKalori = createStatLabel("+0 kkal");
        lblVitCRetention = createStatLabel("0%");

        addNutrCell(gridNutr, 0, 0, "Total Energi / Kalori", lblKaloriAkhir);
        addNutrCell(gridNutr, 1, 0, "Karbohidrat", lblKarboAkhir);
        addNutrCell(gridNutr, 2, 0, "Protein", lblProteinAkhir);

        addNutrCell(gridNutr, 0, 1, "Lemak Total Akhir", lblLemakAkhir);
        addNutrCell(gridNutr, 1, 1, "Tambahan Minyak Masak", lblExtraOilKalori);
        addNutrCell(gridNutr, 2, 1, "Retensi Vitamin C", lblVitCRetention);

        nutrCard.getChildren().addAll(lblNutrTitle, gridNutr);

        // 5. Scaled Ingredients List
        VBox ingCard = new VBox(10);
        ingCard.setPadding(new Insets(16));
        ingCard.setStyle(AppTheme.getCardStyle());

        Label lblIngTitle = new Label("Komposisi Takaran Bahan Terskala Secara Proporsional:");
        lblIngTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        lblIngTitle.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));

        boxBahanList = new VBox(6);
        ingCard.getChildren().addAll(lblIngTitle, boxBahanList);

        // 6. Step-by-Step Cooking Instructions (Multi-line WrapText inside ScrollPane)
        VBox stepsCard = new VBox(10);
        stepsCard.setPadding(new Insets(16));
        stepsCard.setStyle(AppTheme.getCardStyle());

        Label lblStepsTitle = new Label("Langkah-Langkah Pembuatan Lengkap (Tabel Resep):");
        lblStepsTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        lblStepsTitle.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

        Label lblStepsContent = new Label(resep.getLangkahPembuatan() != null ? resep.getLangkahPembuatan() : "Langkah belum tersedia.");
        lblStepsContent.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 13));
        lblStepsContent.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));
        lblStepsContent.setWrapText(true);
        lblStepsContent.setMaxWidth(720);

        ScrollPane stepsScroll = new ScrollPane(lblStepsContent);
        stepsScroll.setFitToWidth(true);
        stepsScroll.setPrefHeight(180);
        stepsScroll.setStyle("-fx-background-color: transparent; -fx-background: #ffffff; -fx-border-color: " + AppTheme.COLOR_BORDER + "; -fx-border-radius: 6px;");

        stepsCard.getChildren().addAll(lblStepsTitle, stepsScroll);

        // Close Button
        Button btnClose = new Button("Tutup Simulator");
        AppTheme.stylePrimaryButton(btnClose);
        btnClose.setPrefWidth(140);
        btnClose.setOnAction(e -> close());

        HBox btnBox = new HBox(btnClose);
        btnBox.setAlignment(Pos.CENTER_RIGHT);

        root.getChildren().addAll(header, controlCard, bannerPeringatan, nutrCard, ingCard, stepsCard, btnBox);
    }

    private void triggerSimulation() {
        if (menu == null || tfGramUtama == null || cbMetodeMasak == null) {
            return;
        }

        try {
            double gram = Double.parseDouble(tfGramUtama.getText().trim());
            String metode = cbMetodeMasak.getValue();

            HasilSimulasiResep hasil = scalerService.simulasikanResep(menu, gram, metode);

            // Update UI Labels
            lblRatio.setText(String.format("Rasio Skala: %.2fx", hasil.getRasioSkala()));
            lblServingWeight.setText(String.format("Porsi: %.0f g", hasil.getBeratSajiAkhir()));

            lblKaloriAkhir.setText(String.format("%.1f kkal", hasil.getKaloriAkhir()));
            lblKarboAkhir.setText(String.format("%.1f g", hasil.getKarbohidratAkhir()));
            lblProteinAkhir.setText(String.format("%.1f g", hasil.getProteinAkhir()));
            lblLemakAkhir.setText(String.format("%.1f g", hasil.getLemakAkhir()));
            lblExtraOilKalori.setText(String.format("+%.1f kkal", hasil.getTambahanKaloriMinyak()));
            lblVitCRetention.setText(String.format("%.0f%%", hasil.getRetensiVitaminCPersen()));

            // Update Clinical Warning Banner
            if (hasil.getPeringatanKlinis() != null && !hasil.getPeringatanKlinis().isEmpty()) {
                lblPeringatanText.setText(hasil.getPeringatanKlinis());
                bannerPeringatan.setVisible(true);
                bannerPeringatan.setManaged(true);
            } else {
                bannerPeringatan.setVisible(false);
                bannerPeringatan.setManaged(false);
            }

            // Update Scaled Ingredients List
            boxBahanList.getChildren().clear();
            List<KomposisiBahan> skalaList = hasil.getDaftarKomposisiSkala();
            if (skalaList != null) {
                for (KomposisiBahan kb : skalaList) {
                    HBox bRow = new HBox(10);
                    bRow.setAlignment(Pos.CENTER_LEFT);
                    bRow.setPadding(new Insets(4, 8, 4, 8));

                    String namaBahan = (kb.getBahan() != null) ? kb.getBahan().getNama() : kb.getIdBahan();
                    String roleTag = kb.isBahanUtama() ? " [Bahan Utama]" : "";

                    Label lblName = new Label("• " + namaBahan + roleTag + " (" + kb.getKeteranganBumbu() + ")");
                    lblName.setFont(Font.font("Segoe UI", kb.isBahanUtama() ? FontWeight.BOLD : FontWeight.NORMAL, 12));
                    HBox.setHgrow(lblName, Priority.ALWAYS);

                    Label lblGramVal = new Label(String.format("%.1f g", kb.getTakaranSkalaGram()));
                    lblGramVal.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
                    lblGramVal.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

                    bRow.getChildren().addAll(lblName, lblGramVal);
                    boxBahanList.getChildren().add(bRow);
                }
            }

        } catch (NumberFormatException ignored) {
            // Keep previous values until valid number is entered
        }
    }

    private Label createStatLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        lbl.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));
        return lbl;
    }

    private void addNutrCell(GridPane grid, int col, int row, String name, Label valLabel) {
        VBox cell = new VBox(2);
        cell.setPadding(new Insets(6, 12, 6, 12));
        cell.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 6px; -fx-border-color: #e2e8f0; -fx-border-radius: 6px;");

        Label lblName = new Label(name);
        lblName.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11));
        lblName.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));

        cell.getChildren().addAll(lblName, valLabel);
        grid.add(cell, col, row);
        GridPane.setHgrow(cell, Priority.ALWAYS);
    }
}
