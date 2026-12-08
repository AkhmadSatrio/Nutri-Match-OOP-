package com.nutrimatch.ui.view;

import com.nutrimatch.dao.BahanDAO;
import com.nutrimatch.exception.DatabaseConnectionException;
import com.nutrimatch.exception.InvalidBiometricException;
import com.nutrimatch.model.BahanMakanan;
import com.nutrimatch.model.HasilBiometrik;
import com.nutrimatch.model.KriteriaSAW;
import com.nutrimatch.model.ProfilPengguna;
import com.nutrimatch.service.BiometrikService;
import com.nutrimatch.service.SawEngine;
import com.nutrimatch.strategy.klinis.ProfilKlinis;
import com.nutrimatch.strategy.klinis.ProfilKlinisFactory;
import com.nutrimatch.ui.AppTheme;
import com.nutrimatch.ui.SceneManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * Step 1 View: Clinical Biometric Input Form (Progressive Disclosure Phase 1).
 * Features true centering inside ScrollPane with StackPane wrapper (anti-overflow, max-width 720),
 * percentage-based clinical condition grid, sample data preset loader, and input validation.
 */
public class InputDataDiriView {

    private final SceneManager sceneManager;
    private final BorderPane root;

    private TextField tfUsia;
    private ComboBox<String> cbGender;
    private TextField tfBerat;
    private TextField tfTinggi;
    private ToggleGroup tgKondisi;

    public InputDataDiriView(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        this.root = new BorderPane();
        buildUI();
    }

    public Parent getRoot() {
        return root;
    }

    private void buildUI() {
        root.setStyle("-fx-background-color: " + AppTheme.COLOR_BG_APP + ";");

        // Main Card Container (Responsive width up to 720px)
        VBox card = new VBox(22);
        card.setMaxWidth(720);
        card.setFillWidth(true);
        card.setPadding(new Insets(32, 40, 32, 40));
        card.setStyle(AppTheme.getCardStyle());
        card.setAlignment(Pos.TOP_CENTER);

        // Header Section
        Label lblBrand = new Label("NUTRI-MATCH");
        lblBrand.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        lblBrand.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

        Label lblSub = new Label("Sistem Pendukung Keputusan Rekomendasi Gizi Klinis & Menu Masakan Sehat");
        lblSub.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 13));
        lblSub.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
        lblSub.setWrapText(true);
        lblSub.setAlignment(Pos.CENTER);

        Label lblDivider = new Label();
        lblDivider.setPrefHeight(1);
        lblDivider.setMaxWidth(Double.MAX_VALUE);
        lblDivider.setStyle("-fx-background-color: " + AppTheme.COLOR_BORDER + ";");

        // Form Fields (GridPane with flexible ColumnConstraints)
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(16);
        grid.setMaxWidth(Double.MAX_VALUE);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setMinWidth(140);
        col1.setPrefWidth(160);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        col2.setFillWidth(true);

        grid.getColumnConstraints().addAll(col1, col2);

        // 1. Usia
        Label lblUsia = createFieldLabel("Usia (Tahun):");
        tfUsia = createStyledTextField("Contoh: 25 (Rentang 5 - 110)");
        grid.add(lblUsia, 0, 0);
        grid.add(tfUsia, 1, 0);

        // 2. Jenis Kelamin
        Label lblGender = createFieldLabel("Jenis Kelamin:");
        cbGender = new ComboBox<>();
        cbGender.getItems().addAll("Laki-laki", "Perempuan");
        cbGender.setValue("Laki-laki");
        cbGender.setMaxWidth(Double.MAX_VALUE);
        cbGender.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-background-radius: 6px; -fx-padding: 4px;");
        grid.add(lblGender, 0, 1);
        grid.add(cbGender, 1, 1);

        // 3. Berat Badan
        Label lblBerat = createFieldLabel("Berat Badan (kg):");
        tfBerat = createStyledTextField("Contoh: 65.0 (Rentang 15 - 300)");
        grid.add(lblBerat, 0, 2);
        grid.add(tfBerat, 1, 2);

        // 4. Tinggi Badan
        Label lblTinggi = createFieldLabel("Tinggi Badan (cm):");
        tfTinggi = createStyledTextField("Contoh: 170.0 (Rentang 80 - 250)");
        grid.add(lblTinggi, 0, 3);
        grid.add(tfTinggi, 1, 3);

        // 5. Clinical Condition Selection (6 Options)
        Label lblKondisiTitle = new Label("Riwayat / Profil Kondisi Klinis:");
        lblKondisiTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        lblKondisiTitle.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));

        tgKondisi = new ToggleGroup();
        GridPane gridKondisi = new GridPane();
        gridKondisi.setHgap(15);
        gridKondisi.setVgap(12);
        gridKondisi.setMaxWidth(Double.MAX_VALUE);

        ColumnConstraints kCol1 = new ColumnConstraints();
        kCol1.setPercentWidth(50);
        ColumnConstraints kCol2 = new ColumnConstraints();
        kCol2.setPercentWidth(50);
        gridKondisi.getColumnConstraints().addAll(kCol1, kCol2);

        List<ProfilKlinis> allKondisi = ProfilKlinisFactory.getAllKondisi();
        for (int i = 0; i < allKondisi.size(); i++) {
            ProfilKlinis pk = allKondisi.get(i);
            RadioButton rb = new RadioButton(pk.getNamaKondisi());
            rb.setToggleGroup(tgKondisi);
            rb.setUserData(pk.getIdKondisi());
            rb.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));
            rb.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));
            rb.setStyle("-fx-cursor: hand;");
            rb.setMaxWidth(Double.MAX_VALUE);
            rb.setWrapText(true);

            if (pk.getIdKondisi() == 1) {
                rb.setSelected(true);
            }

            int row = i / 2;
            int col = i % 2;
            gridKondisi.add(rb, col, row);
        }

        // Action Buttons
        Button btnPreset = new Button("Isi Data Sampel Uji");
        AppTheme.styleSecondaryButton(btnPreset);
        btnPreset.setOnAction(e -> loadSampleData());

        Button btnProses = new Button("Proses Rekomendasi Gizi →");
        AppTheme.stylePrimaryButton(btnProses);
        btnProses.setOnAction(e -> processBiometrics());

        HBox buttonBox = new HBox(15, btnPreset, btnProses);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(btnProses, Priority.ALWAYS);

        // Assemble Card
        card.getChildren().addAll(
                lblBrand, lblSub, lblDivider,
                grid,
                lblKondisiTitle, gridKondisi,
                buttonBox
        );

        // True Centering & Anti-Overflow Wrapper inside ScrollPane
        StackPane outerWrapper = new StackPane(card);
        StackPane.setAlignment(card, Pos.TOP_CENTER);
        outerWrapper.setPadding(new Insets(24, 24, 30, 24));
        outerWrapper.setStyle("-fx-background-color: transparent;");

        ScrollPane scroll = new ScrollPane(outerWrapper);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: " + AppTheme.COLOR_BG_APP + "; -fx-border-color: transparent;");

        root.setCenter(scroll);
    }

    private Label createFieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        lbl.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));
        return lbl;
    }

    private TextField createStyledTextField(String placeholder) {
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-background-radius: 6px; " +
                "-fx-border-color: " + AppTheme.COLOR_BORDER + "; -fx-border-radius: 6px; -fx-padding: 8px 12px;");
        tf.setMaxWidth(Double.MAX_VALUE);
        return tf;
    }

    private void loadSampleData() {
        tfUsia.setText("28");
        cbGender.setValue("Laki-laki");
        tfBerat.setText("74.5");
        tfTinggi.setText("172.0");
        if (tgKondisi.getToggles().size() > 1) {
            tgKondisi.getToggles().get(1).setSelected(true);
        }
    }

    private void processBiometrics() {
        try {
            String strUsia = tfUsia.getText() != null ? tfUsia.getText().trim() : "";
            String strGender = cbGender.getValue();
            String strBerat = tfBerat.getText() != null ? tfBerat.getText().trim() : "";
            String strTinggi = tfTinggi.getText() != null ? tfTinggi.getText().trim() : "";

            if (strUsia.isEmpty() || strBerat.isEmpty() || strTinggi.isEmpty()) {
                throw new InvalidBiometricException("Semua formulir data diri (Usia, Berat Badan, Tinggi Badan) wajib diisi!");
            }

            int usia;
            double berat;
            double tinggi;

            try {
                usia = Integer.parseInt(strUsia);
            } catch (NumberFormatException e) {
                throw new InvalidBiometricException("Usia harus berupa bilangan bulat positif (contoh: 25).");
            }

            try {
                berat = Double.parseDouble(strBerat.replace(',', '.'));
            } catch (NumberFormatException e) {
                throw new InvalidBiometricException("Berat badan harus berupa angka valid (contoh: 65.5).");
            }

            try {
                tinggi = Double.parseDouble(strTinggi.replace(',', '.'));
            } catch (NumberFormatException e) {
                throw new InvalidBiometricException("Tinggi badan harus berupa angka valid (contoh: 170.0).");
            }

            // Invariant validation checks
            if (usia < 5 || usia > 110) {
                throw new InvalidBiometricException(String.format("Usia (%d thn) di luar batas medis yang valid (5 - 110 tahun).", usia));
            }
            if (berat < 15.0 || berat > 300.0) {
                throw new InvalidBiometricException(String.format("Berat badan (%.1f kg) di luar rentang validitas medis (15 - 300 kg).", berat));
            }
            if (tinggi < 80.0 || tinggi > 250.0) {
                throw new InvalidBiometricException(String.format("Tinggi badan (%.1f cm) di luar rentang validitas medis (80 - 250 cm).", tinggi));
            }

            // Selected Clinical Condition
            RadioButton selectedRb = (RadioButton) tgKondisi.getSelectedToggle();
            int idKondisi = (selectedRb != null) ? (int) selectedRb.getUserData() : 1;
            ProfilKlinis profilKlinis = ProfilKlinisFactory.createProfilKlinis(idKondisi);

            // Construct ProfilPengguna
            ProfilPengguna user = new ProfilPengguna(usia, strGender, berat, tinggi, profilKlinis);
            sceneManager.setProfilPengguna(user);

            // Calculate Biometrics (Output 1)
            BiometrikService bioService = new BiometrikService();
            HasilBiometrik hasilBio = bioService.hitungBiometrik(user);
            sceneManager.setHasilBiometrik(hasilBio);

            // Fetch safe ingredients & rank with SAW Step 1 (Output 2)
            BahanDAO bahanDAO = new BahanDAO();
            List<BahanMakanan> bahanAman = bahanDAO.findBahanAmanByKondisi(idKondisi);

            SawEngine<BahanMakanan> sawEngine = new SawEngine<>();
            List<KriteriaSAW> kriteriaBahan = profilKlinis.getUrutanKriteriaBahan();
            List<BahanMakanan> rankedBahan = sawEngine.rank(bahanAman, kriteriaBahan);

            sceneManager.setDaftarBahanAman(rankedBahan);
            sceneManager.getSelectedBahanIds().clear();

            // Default: check the top 5 ranked ingredients
            int preselectCount = Math.min(5, rankedBahan.size());
            for (int i = 0; i < preselectCount; i++) {
                sceneManager.getSelectedBahanIds().add(rankedBahan.get(i).getId());
            }

            // Transition to Step 2 View
            sceneManager.showOutputBiometrikBahan();

        } catch (InvalidBiometricException ex) {
            showErrorAlert("Validasi Data Diri Gagal", ex.getMessage());
        } catch (DatabaseConnectionException ex) {
            showErrorAlert("Koneksi Database Gagal",
                    "Tidak dapat terhubung ke database MySQL XAMPP (db_nutrimatch_pbo).\n\n" +
                            "Pastikan modul MySQL pada panel XAMPP sudah AKTIF (berjalan di port 3306).\n\n" +
                            "Detail Error: " + ex.getMessage());
        } catch (Exception ex) {
            showErrorAlert("Terjadi Kesalahan Sistem", "Error tidak terduga: " + ex.getMessage());
        }
    }

    private void showErrorAlert(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("NUTRI-MATCH — Peringatan");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.initOwner(sceneManager.getPrimaryStage());
        alert.showAndWait();
    }
}
