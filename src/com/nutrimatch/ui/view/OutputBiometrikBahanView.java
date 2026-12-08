package com.nutrimatch.ui.view;


import com.nutrimatch.dao.MenuResepDAO;
import com.nutrimatch.dao.PantanganDAO;
import com.nutrimatch.exception.DatabaseConnectionException;
import com.nutrimatch.model.BahanMakanan;
import com.nutrimatch.model.HasilBiometrik;
import com.nutrimatch.model.KriteriaSAW;
import com.nutrimatch.model.MenuMakanan;
import com.nutrimatch.model.PantanganKlinis;
import com.nutrimatch.model.ProfilPengguna;
import com.nutrimatch.service.JaccardEngine;
import com.nutrimatch.service.SawEngine;
import com.nutrimatch.ui.AppTheme;
import com.nutrimatch.ui.ImageLoaderUtil;
import com.nutrimatch.ui.SceneManager;
import com.nutrimatch.ui.modal.ModalDetailBahanDialog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Step 2 View: Biometric & Target Gizi (Output 1) + Seleksi Bahan Pangan Rekomendasi (Output 2).
 * Refined with true centering (StackPane wrapper, content max-width 980), percentage-based GridPane,
 * responsive ingredient cards (infoBox Hgrow ALWAYS, zero rigid width), and sticky bottom navigation bar.
 */
public class OutputBiometrikBahanView {

    private final SceneManager sceneManager;
    private final BorderPane root;
    private Label lblSelectedCount;
    private final List<CheckBox> checkBoxes;

    public OutputBiometrikBahanView(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        this.root = new BorderPane();
        this.checkBoxes = new ArrayList<>();
        buildUI();
    }

    public Parent getRoot() {
        return root;
    }

    private void buildUI() {
        root.setStyle("-fx-background-color: " + AppTheme.COLOR_BG_APP + ";");

        ProfilPengguna user = sceneManager.getProfilPengguna();
        HasilBiometrik bio = sceneManager.getHasilBiometrik();
        List<BahanMakanan> bahanList = sceneManager.getDaftarBahanAman();

        // ==========================================
        // 1. TOP HEADER BAR (BorderPane)
        // ==========================================
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(12, 24, 12, 24));
        topBar.setStyle("-fx-background-color: #ffffff; -fx-border-color: " + AppTheme.COLOR_BORDER + "; -fx-border-width: 0 0 1px 0; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.03), 4, 0, 0, 1);");

        VBox titleBox = new VBox(2);
        Label lblApp = new Label("NUTRI-MATCH");
        lblApp.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        lblApp.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

        String userDesc = (user != null)
                ? String.format("Profil: %s, %d thn | BB: %.1f kg, TB: %.1f cm | Kondisi: %s",
                user.getJenisKelamin(), user.getUsia(), user.getBeratBadan(), user.getTinggiBadan(),
                user.getProfilKlinis().getNamaKondisi())
                : "Profil Pengguna";
        Label lblUser = new Label(userDesc);
        lblUser.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        lblUser.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
        lblUser.setWrapText(true);
        titleBox.getChildren().addAll(lblApp, lblUser);

        topBar.setLeft(titleBox);
        root.setTop(topBar);

        // ==========================================
        // 2. CENTER SCROLLABLE CONTENT (True Centering & Anti-Overflow)
        // ==========================================
        VBox contentBox = new VBox(24);
        contentBox.setMaxWidth(980);
        contentBox.setFillWidth(true);
        contentBox.setAlignment(Pos.TOP_CENTER);

        // --- SECTION A: OUTPUT 1 (Biometrik & Target Harian) ---
        VBox secA = new VBox(12);
        secA.setMaxWidth(Double.MAX_VALUE);
        secA.setFillWidth(true);

        Label lblSecA = new Label("1. Hasil Analisis Biometrik & Kebutuhan Nutrisi Harian");
        lblSecA.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        lblSecA.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));
        lblSecA.setWrapText(true);
        secA.getChildren().add(lblSecA);

        if (bio != null && user != null) {
            GridPane gridBio = new GridPane();
            gridBio.setHgap(16);
            gridBio.setVgap(16);
            gridBio.setMaxWidth(Double.MAX_VALUE);

            ColumnConstraints col1 = new ColumnConstraints();
            col1.setPercentWidth(50);
            ColumnConstraints col2 = new ColumnConstraints();
            col2.setPercentWidth(50);
            gridBio.getColumnConstraints().addAll(col1, col2);

            // Card 1: Status Berat Badan & BBI
            VBox card1 = createElevatedCard();
            Label c1Title = createCardHeader("Status Berat Badan & BBI Broca");
            Label c1Bbi = createCardRow("Berat Badan Ideal (BBI):", String.format("%.1f kg", bio.getBbi()));
            Label c1Imt = createCardRow("Indeks Massa Tubuh (IMT):", String.format("%.2f kg/m²", bio.getBmi()));

            HBox c1StatusBox = new HBox(8);
            c1StatusBox.setAlignment(Pos.CENTER_LEFT);
            Label c1StatusLbl = new Label("Kategori Status Gizi:");
            c1StatusLbl.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));
            c1StatusLbl.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));
            Node badgeImt = AppTheme.createBadge(bio.getStatusGizi(), AppTheme.COLOR_PRIMARY, AppTheme.COLOR_PRIMARY_LIGHT);
            c1StatusBox.getChildren().addAll(c1StatusLbl, badgeImt);

            card1.getChildren().addAll(c1Title, c1Bbi, c1Imt, c1StatusBox);
            gridBio.add(card1, 0, 0);

            // Card 2: Target Energi & Cairan Harian
            VBox card2 = createElevatedCard();
            Label c2Title = createCardHeader("Kebutuhan Energi & Cairan Harian");
            Label c2Kalori = createCardRow("Target Energi / Kalori:", String.format("%.0f kkal / hari", bio.getTargetKaloriHarian()));
            Label c2Air = createCardRow("Kebutuhan Cairan Tubuh:", String.format("%.2f Liter (%.0f ml)", bio.getKebutuhanCairanMl() / 1000.0, bio.getKebutuhanCairanMl()));

            Label c2Note = new Label("Dihitung polimorfik berdasarkan Mifflin-St Jeor dengan penyesuaian profil klinis aktif.");
            c2Note.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11));
            c2Note.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
            c2Note.setWrapText(true);

            card2.getChildren().addAll(c2Title, c2Kalori, c2Air, c2Note);
            gridBio.add(card2, 1, 0);

            // Card 3: Target Makronutrien Harian
            VBox card3 = createElevatedCard();
            Label c3Title = createCardHeader("Target Makronutrien & Batas Maksimal");
            Label c3Karbo = createCardRow("Karbohidrat:", String.format("%.1f gram", bio.getTargetKarbohidratGram()));
            Label c3Protein = createCardRow("Protein:", String.format("%.1f gram", bio.getTargetProteinGram()));
            Label c3Lemak = createCardRow("Lemak:", String.format("%.1f gram", bio.getTargetLemakGram()));
            Label c3Natrium = createCardRow("Batas Maksimal Natrium:", String.format("%.0f mg", bio.getBatasNatriumMg()));
            Label c3Kolesterol = createCardRow("Batas Maksimal Kolesterol:", String.format("%.0f mg", bio.getBatasKolesterolMg()));

            card3.getChildren().addAll(c3Title, c3Karbo, c3Protein, c3Lemak, c3Natrium, c3Kolesterol);
            gridBio.add(card3, 0, 1);

            // Card 4: Target 6 Mikronutrien Harian
            VBox card4 = createElevatedCard();
            Label c4Title = createCardHeader("Target 6 Mikronutrien Harian");
            Label c4VitA = createCardRow("Vitamin A:", String.format("%.0f mcg", bio.getTargetVitaminAMcg()));
            Label c4VitB = createCardRow("Vitamin B:", String.format("%.2f mg", bio.getTargetVitaminBMg()));
            Label c4VitC = createCardRow("Vitamin C:", String.format("%.0f mg", bio.getTargetVitaminCMg()));
            Label c4Kalsium = createCardRow("Kalsium:", String.format("%.0f mg", bio.getKalsiumMg()));
            Label c4Fosfor = createCardRow("Fosfor:", String.format("%.0f mg", bio.getFosforMg()));
            Label c4ZatBesi = createCardRow("Zat Besi:", String.format("%.1f mg", bio.getZatBesiMg()));

            card4.getChildren().addAll(c4Title, c4VitA, c4VitB, c4VitC, c4Kalsium, c4Fosfor, c4ZatBesi);
            gridBio.add(card4, 1, 1);

            secA.getChildren().add(gridBio);
        }

        // --- SECTION B: CLINICAL HARD-FILTERING BANNER ---
        VBox bannerHardFilter = buildHardFilteringBanner(user);
        secA.getChildren().add(bannerHardFilter);

        contentBox.getChildren().add(secA);

        // --- SECTION C: OUTPUT 2 (Rekomendasi Bahan Pangan Aman) ---
        VBox secB = new VBox(12);
        secB.setMaxWidth(Double.MAX_VALUE);
        secB.setFillWidth(true);

        BorderPane titleRow = new BorderPane();
        VBox secBHeader = new VBox(2);
        Label lblSecB = new Label("2. Rekomendasi Bahan Pangan Aman");
        lblSecB.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        lblSecB.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));
        lblSecB.setWrapText(true);

        Label lblSecBSub = new Label("Bahan pangan telah diurutkan berdasarkan kesesuaian nilai gizi klinis. Pilih minimal 1 bahan untuk dicocokkan dengan resep:");
        lblSecBSub.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        lblSecBSub.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
        lblSecBSub.setWrapText(true);
        secBHeader.getChildren().addAll(lblSecB, lblSecBSub);

        HBox selectAllBox = new HBox(10);
        selectAllBox.setAlignment(Pos.CENTER_RIGHT);
        selectAllBox.setMinWidth(Region.USE_PREF_SIZE);

        Button btnSelectAll = new Button("Pilih Semua");
        AppTheme.styleSecondaryButton(btnSelectAll);
        btnSelectAll.setOnAction(e -> setAllSelection(true));

        Button btnDeselectAll = new Button("Batalkan Semua");
        AppTheme.styleSecondaryButton(btnDeselectAll);
        btnDeselectAll.setOnAction(e -> setAllSelection(false));

        selectAllBox.getChildren().addAll(btnSelectAll, btnDeselectAll);

        titleRow.setLeft(secBHeader);
        titleRow.setRight(selectAllBox);
        secB.getChildren().add(titleRow);

        // List of Safe Ingredients (Rendered Cards)
        VBox listBahan = new VBox(10);
        listBahan.setMaxWidth(Double.MAX_VALUE);
        listBahan.setFillWidth(true);

        if (bahanList != null) {
            for (BahanMakanan b : bahanList) {
                HBox card = createBahanRowCard(b);
                listBahan.getChildren().add(card);
            }
        }
        secB.getChildren().add(listBahan);
        contentBox.getChildren().add(secB);

        // True Centering StackPane Wrapper inside ScrollPane
        StackPane outerWrapper = new StackPane(contentBox);
        StackPane.setAlignment(contentBox, Pos.TOP_CENTER);
        outerWrapper.setPadding(new Insets(20, 24, 24, 24));
        outerWrapper.setStyle("-fx-background-color: transparent;");

        ScrollPane scrollPane = new ScrollPane(outerWrapper);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: " + AppTheme.COLOR_BG_APP + "; -fx-border-color: transparent;");

        root.setCenter(scrollPane);

        // ==========================================
        // 3. STICKY BOTTOM ACTION BAR (Always Visible)
        // ==========================================
        HBox bottomActionBar = new HBox(16);
        bottomActionBar.setAlignment(Pos.CENTER_LEFT);
        bottomActionBar.setPadding(new Insets(12, 24, 12, 24));
        bottomActionBar.setStyle("-fx-background-color: #ffffff; -fx-border-color: " + AppTheme.COLOR_BORDER + "; -fx-border-width: 1px 0 0 0; " +
                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 6, 0, 0, -2);");

        Button btnBack = new Button("← Kembali ke Data Diri");
        AppTheme.styleSecondaryButton(btnBack);
        btnBack.setMinWidth(Region.USE_PREF_SIZE);
        btnBack.setOnAction(e -> sceneManager.showInputDataDiri());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        int initialCount = sceneManager.getSelectedBahanIds().size();
        lblSelectedCount = new Label(initialCount + " bahan terpilih");
        lblSelectedCount.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        lblSelectedCount.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));
        lblSelectedCount.setMinWidth(Region.USE_PREF_SIZE);

        Button btnNext = new Button("Lanjut ke Pemilihan Menu →");
        AppTheme.stylePrimaryButton(btnNext);
        btnNext.setMinWidth(Region.USE_PREF_SIZE);
        btnNext.setOnAction(e -> proceedToMenuOutput());

        bottomActionBar.getChildren().addAll(btnBack, spacer, lblSelectedCount, btnNext);
        root.setBottom(bottomActionBar);
    }

    private VBox createElevatedCard() {
        VBox card = new VBox(6);
        card.setPadding(new Insets(16, 18, 16, 18));
        card.setStyle(AppTheme.getCardStyle());
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private Label createCardHeader(String title) {
        Label lbl = new Label(title);
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        lbl.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));
        lbl.setPadding(new Insets(0, 0, 6, 0));
        lbl.setWrapText(true);
        return lbl;
    }

    private Label createCardRow(String label, String value) {
        Label lbl = new Label(label + " " + value);
        lbl.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        lbl.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));
        lbl.setWrapText(true);
        return lbl;
    }

    private VBox buildHardFilteringBanner(ProfilPengguna user) {
        VBox banner = new VBox(8);
        banner.setPadding(new Insets(14, 18, 14, 18));
        banner.setMaxWidth(Double.MAX_VALUE);

        if (user == null || user.getProfilKlinis().getIdKondisi() == 1) {
            banner.setStyle(AppTheme.getAlertSuccessStyle());
            Label lblTitle = new Label("Status Penyaringan Medis: Profil Normal (Bebas Pantangan)");
            lblTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            lblTitle.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_SUCCESS_GREEN));

            Label lblDesc = new Label("Seluruh 50 bahan pangan aman untuk dikonsumsi tanpa eliminasi pantangan medis.");
            lblDesc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
            lblDesc.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));
            lblDesc.setWrapText(true);
            banner.getChildren().addAll(lblTitle, lblDesc);
        } else {
            banner.setStyle(AppTheme.getAlertWarningStyle());

            Label lblTitle = new Label("Penyaringan Medis Aktif (" + user.getProfilKlinis().getNamaKondisi() + ")");
            lblTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            lblTitle.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_ALERT_RED));

            try {
                PantanganDAO pantanganDAO = new PantanganDAO();
                List<PantanganKlinis> pantanganList = pantanganDAO.findByKondisi(user.getProfilKlinis().getIdKondisi());

                if (pantanganList.isEmpty()) {
                    Label lblNone = new Label("Tidak ada bahan makanan yang dibatasi untuk kondisi ini.");
                    lblNone.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
                    lblNone.setWrapText(true);
                    banner.getChildren().addAll(lblTitle, lblNone);
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("Bahan makanan berikut otomatis dieliminasi demi keamanan pasien:\n");
                    for (PantanganKlinis p : pantanganList) {
                        String namaBersih = p.getNamaBahan().replaceAll("(?i)\\s*\\([a-z0-9_]+\\)", "").trim();
                        sb.append("• ").append(namaBersih)
                                .append(" — Alasan: ").append(p.getAlasanMedis()).append("\n");
                    }
                    Label lblList = new Label(sb.toString().trim());
                    lblList.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
                    lblList.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));
                    lblList.setWrapText(true);
                    banner.getChildren().addAll(lblTitle, lblList);
                }
            } catch (DatabaseConnectionException e) {
                Label lblErr = new Label("Gagal memuat daftar pantangan klinis: " + e.getMessage());
                lblErr.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_ALERT_RED));
                lblErr.setWrapText(true);
                banner.getChildren().addAll(lblTitle, lblErr);
            }
        }
        return banner;
    }

    private HBox createBahanRowCard(BahanMakanan b) {
        HBox card = new HBox(14);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(12, 16, 12, 16));
        card.setStyle(AppTheme.getCardStyle());
        card.setMaxWidth(Double.MAX_VALUE);

        // 1. CheckBox
        CheckBox cb = new CheckBox();
        cb.setSelected(sceneManager.getSelectedBahanIds().contains(b.getId()));
        cb.setOnAction(e -> {
            if (cb.isSelected()) {
                sceneManager.getSelectedBahanIds().add(b.getId());
            } else {
                sceneManager.getSelectedBahanIds().remove(b.getId());
            }
            updateSelectedCountLabel();
        });
        checkBoxes.add(cb);

        // 2. Ranking Badge
        Node badgeRank = AppTheme.createRankBadge(b.getRanking());
        badgeRank.setStyle(badgeRank.getStyle() + "; -fx-min-width: 38px; -fx-alignment: center;");

        // 3. Thumbnail
        Node thumb = ImageLoaderUtil.createRoundedImageView(b.getFotoUrl(), 58, 58, 8, b.getId());

        // 4. Middle Column: Info Box (Hgrow ALWAYS, min-width 0 for clean shrinking)
        VBox infoBox = new VBox(3);
        HBox.setHgrow(infoBox, Priority.ALWAYS);
        infoBox.setMinWidth(0);

        String namaBersih = b.getNama().replaceAll("(?i)\\s*\\([a-z0-9_]+\\)", "").trim();
        Label lblNama = new Label(namaBersih);
        lblNama.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        lblNama.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));
        lblNama.setWrapText(true);

        String urt = (b.getTakaranUrt() != null && !b.getTakaranUrt().isEmpty()) ? b.getTakaranUrt() : "1 porsi standar";
        Label lblUrt = new Label("Takaran Saji (URT): " + urt + " | Porsi Dapat Dimakan (BDD): " + String.format("%.0f%%", b.getBddPersen()));
        lblUrt.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11));
        lblUrt.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
        lblUrt.setWrapText(true);

        Label lblGizi = new Label(String.format("Kalori: %.0f kkal  |  Karbo: %.1fg  |  Protein: %.1fg  |  Lemak: %.1fg  |  Natrium: %.0fmg",
                b.getKalori(), b.getKarbohidrat(), b.getProtein(), b.getLemak(), b.getNatrium()));
        lblGizi.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 11));
        lblGizi.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));
        lblGizi.setWrapText(true);

        infoBox.getChildren().addAll(lblNama, lblUrt, lblGizi);

        // 5. Right Column: Score & Detail Button (Region.USE_PREF_SIZE to prevent clipping)
        VBox rightBox = new VBox(6);
        rightBox.setAlignment(Pos.CENTER_RIGHT);
        rightBox.setMinWidth(Region.USE_PREF_SIZE);

        Label lblSkor = new Label(String.format("Skor SAW: %.4f", b.getSawScore()));
        lblSkor.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        lblSkor.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

        Button btnDetail = new Button("Detail Nutrisi");
        AppTheme.styleSecondaryButton(btnDetail);
        btnDetail.setOnAction(e -> {
            ModalDetailBahanDialog dialog = new ModalDetailBahanDialog(sceneManager.getPrimaryStage(), b);
            dialog.showAndWait();
        });

        rightBox.getChildren().addAll(lblSkor, btnDetail);

        card.getChildren().addAll(cb, badgeRank, thumb, infoBox, rightBox);
        return card;
    }

    private void setAllSelection(boolean select) {
        for (CheckBox cb : checkBoxes) {
            cb.setSelected(select);
        }
        if (select) {
            for (BahanMakanan b : sceneManager.getDaftarBahanAman()) {
                sceneManager.getSelectedBahanIds().add(b.getId());
            }
        } else {
            sceneManager.getSelectedBahanIds().clear();
        }
        updateSelectedCountLabel();
    }

    private void updateSelectedCountLabel() {
        int count = sceneManager.getSelectedBahanIds().size();
        lblSelectedCount.setText(count + " bahan terpilih");
    }

    private void proceedToMenuOutput() {
        Set<String> selected = sceneManager.getSelectedBahanIds();
        if (selected == null || selected.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("NUTRI-MATCH — Validasi Pilihan");
            alert.setHeaderText("Belum Ada Bahan Makanan Dipilih");
            alert.setContentText("Silakan centang minimal 1 bahan makanan pada daftar Output 2 untuk dicocokkan dengan resep masakan.");
            alert.initOwner(sceneManager.getPrimaryStage());
            alert.showAndWait();
            return;
        }

        try {
            int idKondisi = sceneManager.getProfilPengguna().getProfilKlinis().getIdKondisi();

            // 1. Fetch dishes free of clinical contraindications
            MenuResepDAO menuDAO = new MenuResepDAO();
            List<MenuMakanan> menuList = menuDAO.findMenuBebasPantangan(idKondisi);

            // 2. Calculate Jaccard similarity for each dish
            JaccardEngine jaccardEngine = new JaccardEngine();
            for (MenuMakanan m : menuList) {
                jaccardEngine.hitungJaccardMenu(selected, m);
            }

            // 3. Rank dishes using Generic SawEngine (SAW Step 2)
            SawEngine<MenuMakanan> sawEngine = new SawEngine<>();
            List<KriteriaSAW> kriteriaMenu = sceneManager.getProfilPengguna().getProfilKlinis().getUrutanKriteriaMenu();
            List<MenuMakanan> rankedMenu = sawEngine.rank(menuList, kriteriaMenu);

            sceneManager.setDaftarMenuRekomendasi(rankedMenu);

            // 4. Transition to View 3
            sceneManager.showOutputMenu();

        } catch (DatabaseConnectionException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error Database");
            alert.setHeaderText("Gagal Mengambil Data Menu");
            alert.setContentText(e.getMessage());
            alert.initOwner(sceneManager.getPrimaryStage());
            alert.showAndWait();
        }
    }
}
