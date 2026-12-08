package com.nutrimatch.ui;

import com.nutrimatch.model.BahanMakanan;
import com.nutrimatch.model.HasilBiometrik;
import com.nutrimatch.model.MenuMakanan;
import com.nutrimatch.model.ProfilPengguna;
import com.nutrimatch.ui.view.InputDataDiriView;
import com.nutrimatch.ui.view.OutputBiometrikBahanView;
import com.nutrimatch.ui.view.OutputMenuView;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Central State & Scene Navigation Manager for NUTRI-MATCH application.
 * Dynamically sizes window according to user's display work area (Screen.getPrimary().getVisualBounds())
 * and reuses a single Scene instance by switching roots (stage.getScene().setRoot(newRoot)),
 * preventing window jumping or screen clipping across Windows DPI scaling (125%-150%).
 */
public class SceneManager {

    private final Stage primaryStage;

    // Persistent User Session State
    private ProfilPengguna profilPengguna;
    private HasilBiometrik hasilBiometrik;
    private List<BahanMakanan> daftarBahanAman;
    private Set<String> selectedBahanIds;
    private List<MenuMakanan> daftarMenuRekomendasi;

    public SceneManager(Stage primaryStage) {
        this.primaryStage = primaryStage;

        // Dynamic window sizing following primary screen's visual bounds
        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        double initWidth = Math.min(1180, visualBounds.getWidth() * 0.92);
        double initHeight = Math.min(720, visualBounds.getHeight() * 0.88);

        this.primaryStage.setMinWidth(820);
        this.primaryStage.setMinHeight(560);
        this.primaryStage.setWidth(initWidth);
        this.primaryStage.setHeight(initHeight);

        // Pre-initialize single Scene instance to prevent window reallocation
        Scene initialScene = new Scene(new Region(), initWidth, initHeight);
        this.primaryStage.setScene(initialScene);

        this.daftarBahanAman = new ArrayList<>();
        this.selectedBahanIds = new HashSet<>();
        this.daftarMenuRekomendasi = new ArrayList<>();
    }

    /**
     * Smoothly switches view content by setting the root on the existing Scene,
     * maintaining window position, maximized state, and dimension stability.
     */
    private void switchViewRoot(Parent newRoot, String title) {
        primaryStage.setTitle(title);
        if (primaryStage.getScene() == null) {
            Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
            double initWidth = Math.min(1180, visualBounds.getWidth() * 0.92);
            double initHeight = Math.min(720, visualBounds.getHeight() * 0.88);
            primaryStage.setScene(new Scene(newRoot, initWidth, initHeight));
        } else {
            primaryStage.getScene().setRoot(newRoot);
        }

        if (!primaryStage.isShowing()) {
            primaryStage.centerOnScreen();
            primaryStage.show();
        }
    }

    /**
     * Displays View 1: Clinical Biometric Input Form (InputDataDiriView).
     */
    public void showInputDataDiri() {
        InputDataDiriView view = new InputDataDiriView(this);
        switchViewRoot(view.getRoot(), "NUTRI-MATCH — Input Data Diri & Profil Klinis");
    }

    /**
     * Displays View 2: Biometric Output 1 & Ingredient Selection Output 2 (OutputBiometrikBahanView).
     */
    public void showOutputBiometrikBahan() {
        OutputBiometrikBahanView view = new OutputBiometrikBahanView(this);
        switchViewRoot(view.getRoot(), "NUTRI-MATCH — Target Gizi & Rekomendasi Bahan Pangan Aman");
    }

    /**
     * Displays View 3: Menu Recommendations & Smart Kitchen Simulator (OutputMenuView).
     */
    public void showOutputMenu() {
        OutputMenuView view = new OutputMenuView(this);
        switchViewRoot(view.getRoot(), "NUTRI-MATCH — Rekomendasi Menu Masakan Sehat & Simulator Dapur");
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public ProfilPengguna getProfilPengguna() {
        return profilPengguna;
    }

    public void setProfilPengguna(ProfilPengguna profilPengguna) {
        this.profilPengguna = profilPengguna;
    }

    public HasilBiometrik getHasilBiometrik() {
        return hasilBiometrik;
    }

    public void setHasilBiometrik(HasilBiometrik hasilBiometrik) {
        this.hasilBiometrik = hasilBiometrik;
    }

    public List<BahanMakanan> getDaftarBahanAman() {
        return daftarBahanAman;
    }

    public void setDaftarBahanAman(List<BahanMakanan> daftarBahanAman) {
        this.daftarBahanAman = daftarBahanAman;
    }

    public Set<String> getSelectedBahanIds() {
        return selectedBahanIds;
    }

    public void setSelectedBahanIds(Set<String> selectedBahanIds) {
        this.selectedBahanIds = selectedBahanIds != null ? selectedBahanIds : new HashSet<>();
    }

    public List<MenuMakanan> getDaftarMenuRekomendasi() {
        return daftarMenuRekomendasi;
    }

    public void setDaftarMenuRekomendasi(List<MenuMakanan> daftarMenuRekomendasi) {
        this.daftarMenuRekomendasi = daftarMenuRekomendasi;
    }
}
