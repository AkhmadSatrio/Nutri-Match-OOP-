package com.nutrimatch.ui.view;

import com.nutrimatch.model.KriteriaSAW;
import com.nutrimatch.model.MenuMakanan;
import com.nutrimatch.model.ProfilPengguna;
import com.nutrimatch.ui.AppTheme;
import com.nutrimatch.ui.ImageLoaderUtil;
import com.nutrimatch.ui.SceneManager;
import com.nutrimatch.ui.modal.ModalGiziMenuDialog;
import com.nutrimatch.ui.modal.ModalResepScalerDialog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * Step 3 View: Rekomendasi Masakan Sehat & Smart Kitchen Simulator (Progressive Disclosure Phase 3).
 * Refined with true centering (StackPane wrapper, content max-width 980), adaptive FlowPane (pref/max-width 295),
 * non-technical priority chips, anti-overflow labels, and sticky bottom navigation bar.
 */
public class OutputMenuView {

    private final SceneManager sceneManager;
    private final BorderPane root;

    public OutputMenuView(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        this.root = new BorderPane();
        buildUI();
    }

    public Parent getRoot() {
        return root;
    }

    private void buildUI() {
        root.setStyle("-fx-background-color: " + AppTheme.COLOR_BG_APP + ";");

        ProfilPengguna user = sceneManager.getProfilPengguna();
        List<MenuMakanan> menuList = sceneManager.getDaftarMenuRekomendasi();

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

        Label lblSub = new Label("Rekomendasi Menu Masakan Sehat Berdasarkan Kesesuaian Bahan & Profil Medis");
        lblSub.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        lblSub.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
        lblSub.setWrapText(true);
        titleBox.getChildren().addAll(lblApp, lblSub);

        topBar.setLeft(titleBox);
        root.setTop(topBar);

        // ==========================================
        // 2. CENTER SCROLLABLE CONTENT (True Centering & Anti-Overflow)
        // ==========================================
        VBox contentBox = new VBox(22);
        contentBox.setMaxWidth(980);
        contentBox.setFillWidth(true);
        contentBox.setAlignment(Pos.TOP_CENTER);

        // --- SECTION A: DYNAMIC ROC ACTIVE WEIGHT TRANSPARENCY BANNER ---
        VBox rocBanner = buildRocTransparencyBanner(user);
        contentBox.getChildren().add(rocBanner);

        // --- SECTION B: MENU RECOMMENDATIONS GRID HEADER ---
        VBox secHeader = new VBox(4);
        secHeader.setMaxWidth(Double.MAX_VALUE);
        secHeader.setFillWidth(true);

        Label lblSecTitle = new Label("Daftar Perangkingan Masakan Sehat");
        lblSecTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        lblSecTitle.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

        int totalMenu = (menuList != null) ? menuList.size() : 0;
        int selectedCount = (sceneManager.getSelectedBahanIds() != null) ? sceneManager.getSelectedBahanIds().size() : 0;
        Label lblSecDesc = new Label(String.format("Ditemukan %d menu masakan bebas pantangan medis yang dicocokkan dengan %d bahan pangan pilihan Anda:",
                totalMenu, selectedCount));
        lblSecDesc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        lblSecDesc.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
        lblSecDesc.setWrapText(true);

        secHeader.getChildren().addAll(lblSecTitle, lblSecDesc);
        contentBox.getChildren().add(secHeader);

        // --- SECTION C: FLOWPANE RESPONSIVE MENU CARDS (3 cols on desktop, adapts to 2 or 1) ---
        FlowPane gridMenu = new FlowPane();
        gridMenu.setAlignment(Pos.TOP_CENTER);
        gridMenu.setHgap(18);
        gridMenu.setVgap(18);
        gridMenu.setMaxWidth(Double.MAX_VALUE);

        if (menuList != null && !menuList.isEmpty()) {
            for (MenuMakanan menu : menuList) {
                VBox card = createMenuCard(menu);
                gridMenu.getChildren().add(card);
            }
        } else {
            VBox emptyBox = new VBox(15);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(40));
            emptyBox.setStyle(AppTheme.getCardStyle());
            emptyBox.setMaxWidth(Double.MAX_VALUE);

            Label lblEmpty = new Label("Tidak ada menu yang memenuhi kriteria bahan dan pantangan klinis aktif.");
            lblEmpty.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
            lblEmpty.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
            lblEmpty.setWrapText(true);
            emptyBox.getChildren().add(lblEmpty);
            gridMenu.getChildren().add(emptyBox);
        }

        contentBox.getChildren().add(gridMenu);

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

        Button btnBackBahan = new Button("← Kembali ke Seleksi Bahan");
        AppTheme.styleSecondaryButton(btnBackBahan);
        btnBackBahan.setMinWidth(Region.USE_PREF_SIZE);
        btnBackBahan.setOnAction(e -> sceneManager.showOutputBiometrikBahan());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnRestart = new Button("Input Data Diri Baru");
        AppTheme.styleSecondaryButton(btnRestart);
        btnRestart.setMinWidth(Region.USE_PREF_SIZE);
        btnRestart.setOnAction(e -> sceneManager.showInputDataDiri());

        bottomActionBar.getChildren().addAll(btnBackBahan, spacer, btnRestart);
        root.setBottom(bottomActionBar);
    }

    private VBox buildRocTransparencyBanner(ProfilPengguna user) {
        VBox banner = new VBox(8);
        banner.setPadding(new Insets(14, 18, 14, 18));
        banner.setStyle(AppTheme.getCardStyle());
        banner.setMaxWidth(Double.MAX_VALUE);

        String kondisiNama = (user != null) ? user.getProfilKlinis().getNamaKondisi() : "Standar";
        Label lblTitle = new Label("Prioritas Kriteria Penilaian Gizi (" + kondisiNama + ")");
        lblTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        lblTitle.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

        FlowPane chipsPane = new FlowPane();
        chipsPane.setHgap(8);
        chipsPane.setVgap(6);
        chipsPane.setMaxWidth(Double.MAX_VALUE);

        if (user != null) {
            List<KriteriaSAW> kriteriaList = user.getProfilKlinis().getUrutanKriteriaMenu();
            for (int i = 0; i < kriteriaList.size(); i++) {
                KriteriaSAW k = kriteriaList.get(i);
                String labelChip = String.format("P%d: %s (%.1f%%)", (i + 1), k.getNama(), k.getBobot() * 100);
                Node chip = AppTheme.createBadge(labelChip, AppTheme.COLOR_PRIMARY, AppTheme.COLOR_PRIMARY_LIGHT);
                chipsPane.getChildren().add(chip);
            }
        }

        Label lblDesc = new Label("Bobot kriteria dihitung otomatis menggunakan Dynamic ROC (Rank Order Centroid) berdasarkan profil klinis aktif.");
        lblDesc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11));
        lblDesc.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
        lblDesc.setWrapText(true);

        banner.getChildren().addAll(lblTitle, chipsPane, lblDesc);
        return banner;
    }

    private VBox createMenuCard(MenuMakanan menu) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(14));
        card.setPrefWidth(295);
        card.setMaxWidth(295);
        card.setStyle(AppTheme.getCardStyle());

        // 1. Menu Image Thumbnail (267 x 160 with 8px rounded corners)
        Node imgNode = ImageLoaderUtil.createRoundedImageView(menu.getFotoUrl(), 267, 160, 8, menu.getId());

        // 2. Header Row: Ranking Badge (#1, #2) + Menu Name
        HBox headerRow = new HBox(8);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Node badgeRank = AppTheme.createRankBadge(menu.getRanking());
        badgeRank.setStyle(badgeRank.getStyle() + "; -fx-min-width: 36px; -fx-alignment: center;");

        Label lblNama = new Label(menu.getNama());
        lblNama.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        lblNama.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_PRIMARY));
        lblNama.setWrapText(true);
        HBox.setHgrow(lblNama, Priority.ALWAYS);

        headerRow.getChildren().addAll(badgeRank, lblNama);

        // 3. Match & Method Badges
        FlowPane badgesRow = new FlowPane();
        badgesRow.setHgap(6);
        badgesRow.setVgap(4);
        badgesRow.setMaxWidth(Double.MAX_VALUE);

        String matchText = String.format("Kesesuaian Bahan: %.0f%%", menu.getJaccardScore() * 100);
        Node badgeMatch = AppTheme.createBadge(matchText, AppTheme.COLOR_PRIMARY, AppTheme.COLOR_PRIMARY_LIGHT);

        String metode = (menu.getResep() != null) ? menu.getResep().getMetodeMasakDefault() : "Rebus/Kukus";
        Node badgeMetode = AppTheme.createBadge(metode, AppTheme.COLOR_TEXT_MUTED, AppTheme.COLOR_BG_APP);

        badgesRow.getChildren().addAll(badgeMatch, badgeMetode);

        // 4. Nutritional Snapshot
        Label lblGizi = new Label(String.format("Porsi: %.0f gram | Kalori: %.0f kkal | Protein: %.1f g",
                menu.getServingWeightGram(), menu.getKalori(), menu.getProtein()));
        lblGizi.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11));
        lblGizi.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
        lblGizi.setWrapText(true);

        Label lblSkor = new Label(String.format("Skor Rekomendasi SAW: %.4f", menu.getSawScore()));
        lblSkor.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        lblSkor.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_PRIMARY));

        // 5. Interactive Action Buttons
        Button btnGizi = new Button("Kandungan Gizi");
        AppTheme.styleSecondaryButton(btnGizi);
        btnGizi.setMaxWidth(Double.MAX_VALUE);
        btnGizi.setOnAction(e -> {
            ModalGiziMenuDialog dialog = new ModalGiziMenuDialog(
                    sceneManager.getPrimaryStage(),
                    menu,
                    sceneManager.getHasilBiometrik()
            );
            dialog.showAndWait();
        });

        Button btnResep = new Button("Smart Kitchen Simulator");
        AppTheme.stylePrimaryButton(btnResep);
        btnResep.setMaxWidth(Double.MAX_VALUE);
        btnResep.setOnAction(e -> {
            ModalResepScalerDialog dialog = new ModalResepScalerDialog(
                    sceneManager.getPrimaryStage(),
                    menu
            );
            dialog.showAndWait();
        });

        VBox btnBox = new VBox(6, btnGizi, btnResep);
        btnBox.setMaxWidth(Double.MAX_VALUE);

        card.getChildren().addAll(imgNode, headerRow, badgesRow, lblGizi, lblSkor, btnBox);
        return card;
    }
}
