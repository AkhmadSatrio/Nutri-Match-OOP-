package com.nutrimatch.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Central design system and aesthetic palette for NUTRI-MATCH desktop application.
 * Defines cohesive color constants, typography, and styling helpers for pure JavaFX components.
 * Forest green palette (#1f4e3d) creates a calm, clinical yet organic healthcare atmosphere.
 */
public class AppTheme {

    // Primary Brand Colors
    public static final String COLOR_PRIMARY = "#1f4e3d";       // Deep Forest Green
    public static final String COLOR_PRIMARY_HOVER = "#163a2d"; // Darker Forest Green
    public static final String COLOR_PRIMARY_LIGHT = "#e8f5e9"; // Soft Mint/Green background
    public static final String COLOR_PRIMARY_BORDER = "#81c784";

    // Surface & Background Colors
    public static final String COLOR_BG_APP = "#f8fafc";        // Calm off-white / light slate
    public static final String COLOR_CARD_BG = "#ffffff";       // Clean white card surface
    public static final String COLOR_CARD_HOVER = "#f1f5f9";    // Subtle slate on card hover
    public static final String COLOR_BORDER = "#e2e8f0";        // Crisp border gray
    public static final String COLOR_BORDER_FOCUSED = "#1f4e3d";

    // Text Typography Colors
    public static final String COLOR_TEXT_PRIMARY = "#0f172a";  // Slate dark 900
    public static final String COLOR_TEXT_SECONDARY = "#475569";// Slate medium 600
    public static final String COLOR_TEXT_MUTED = "#64748b";    // Slate light 500
    public static final String COLOR_TEXT_LIGHT = "#ffffff";

    // Semantic Status Colors
    public static final String COLOR_ALERT_RED = "#dc2626";     // Danger red
    public static final String COLOR_ALERT_RED_BG = "#fef2f2";  // Soft red container
    public static final String COLOR_ALERT_RED_BORDER = "#fca5a5";

    public static final String COLOR_SUCCESS_GREEN = "#16a34a"; // Vibrant success green
    public static final String COLOR_SUCCESS_BG = "#f0fdf4";    // Soft success background
    public static final String COLOR_SUCCESS_BORDER = "#86efac";

    public static final String COLOR_ACCENT_BLUE = "#2563eb";   // Accent blue for info badges
    public static final String COLOR_ACCENT_BLUE_BG = "#eff6ff";
    public static final String COLOR_ACCENT_GOLD = "#d97706";   // Warm gold for top ranks
    public static final String COLOR_ACCENT_GOLD_BG = "#fffbeb";

    // JavaFX Paint Objects
    public static final Color PAINT_PRIMARY = Color.web(COLOR_PRIMARY);
    public static final Color PAINT_BG_APP = Color.web(COLOR_BG_APP);
    public static final Color PAINT_CARD_BG = Color.web(COLOR_CARD_BG);
    public static final Color PAINT_BORDER = Color.web(COLOR_BORDER);

    // Font Families
    public static final String FONT_FAMILY = "Segoe UI, -apple-system, Roboto, sans-serif";

    /**
     * Styles an elevated card container with smooth borders and subtle drop shadow.
     */
    public static String getCardStyle() {
        return "-fx-background-color: " + COLOR_CARD_BG + "; " +
               "-fx-background-radius: 12px; " +
               "-fx-border-color: " + COLOR_BORDER + "; " +
               "-fx-border-radius: 12px; " +
               "-fx-border-width: 1px; " +
               "-fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.05), 8, 0, 0, 2);";
    }

    /**
     * Styles a primary action button (Forest Green).
     */
    public static void stylePrimaryButton(Button btn) {
        String base = "-fx-background-color: " + COLOR_PRIMARY + "; " +
                      "-fx-text-fill: #ffffff; " +
                      "-fx-font-family: '" + FONT_FAMILY + "'; " +
                      "-fx-font-weight: bold; " +
                      "-fx-font-size: 13px; " +
                      "-fx-background-radius: 8px; " +
                      "-fx-padding: 10px 20px; " +
                      "-fx-cursor: hand;";
        String hover = "-fx-background-color: " + COLOR_PRIMARY_HOVER + "; " +
                       "-fx-text-fill: #ffffff; " +
                       "-fx-font-family: '" + FONT_FAMILY + "'; " +
                       "-fx-font-weight: bold; " +
                       "-fx-font-size: 13px; " +
                       "-fx-background-radius: 8px; " +
                       "-fx-padding: 10px 20px; " +
                       "-fx-cursor: hand; " +
                       "-fx-effect: dropshadow(gaussian, rgba(31, 78, 61, 0.25), 6, 0, 0, 2);";

        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
    }

    /**
     * Styles a secondary / neutral outline button.
     */
    public static void styleSecondaryButton(Button btn) {
        String base = "-fx-background-color: #ffffff; " +
                      "-fx-text-fill: " + COLOR_TEXT_PRIMARY + "; " +
                      "-fx-border-color: " + COLOR_BORDER + "; " +
                      "-fx-border-width: 1.5px; " +
                      "-fx-font-family: '" + FONT_FAMILY + "'; " +
                      "-fx-font-weight: 600; " +
                      "-fx-font-size: 13px; " +
                      "-fx-background-radius: 8px; " +
                      "-fx-border-radius: 8px; " +
                      "-fx-padding: 9px 18px; " +
                      "-fx-cursor: hand;";
        String hover = "-fx-background-color: " + COLOR_CARD_HOVER + "; " +
                       "-fx-text-fill: " + COLOR_PRIMARY + "; " +
                       "-fx-border-color: " + COLOR_PRIMARY + "; " +
                       "-fx-border-width: 1.5px; " +
                       "-fx-font-family: '" + FONT_FAMILY + "'; " +
                       "-fx-font-weight: 600; " +
                       "-fx-font-size: 13px; " +
                       "-fx-background-radius: 8px; " +
                       "-fx-border-radius: 8px; " +
                       "-fx-padding: 9px 18px; " +
                       "-fx-cursor: hand;";

        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
    }

    /**
     * Styles a ranking badge (e.g. #1 Gold, #2 Silver, #3 Bronze, or Forest Green).
     */
    public static Label createRankBadge(int rank) {
        Label lbl = new Label("#" + rank);
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        lbl.setPadding(new Insets(3, 9, 3, 9));

        if (rank == 1) {
            lbl.setStyle("-fx-background-color: " + COLOR_ACCENT_GOLD + "; " +
                         "-fx-text-fill: #ffffff; " +
                         "-fx-background-radius: 20px; " +
                         "-fx-effect: dropshadow(gaussian, rgba(217, 119, 6, 0.3), 4, 0, 0, 1);");
        } else if (rank == 2) {
            lbl.setStyle("-fx-background-color: #64748b; " +
                         "-fx-text-fill: #ffffff; " +
                         "-fx-background-radius: 20px;");
        } else if (rank == 3) {
            lbl.setStyle("-fx-background-color: #b45309; " +
                         "-fx-text-fill: #ffffff; " +
                         "-fx-background-radius: 20px;");
        } else {
            lbl.setStyle("-fx-background-color: " + COLOR_PRIMARY_LIGHT + "; " +
                         "-fx-text-fill: " + COLOR_PRIMARY + "; " +
                         "-fx-background-radius: 20px; " +
                         "-fx-font-weight: bold;");
        }
        return lbl;
    }

    /**
     * Creates a pill badge with custom text, foreground, and background colors.
     */
    public static Label createBadge(String text, String textColor, String bgColor) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 11));
        lbl.setPadding(new Insets(3, 8, 3, 8));
        lbl.setStyle("-fx-background-color: " + bgColor + "; -fx-text-fill: " + textColor + "; -fx-background-radius: 12px;");
        return lbl;
    }

    /**
     * Card style for green success alert containers.
     */
    public static String getAlertSuccessStyle() {
        return "-fx-background-color: " + COLOR_SUCCESS_BG + "; " +
               "-fx-border-color: " + COLOR_SUCCESS_BORDER + "; " +
               "-fx-border-width: 1px; " +
               "-fx-background-radius: 8px; " +
               "-fx-border-radius: 8px; " +
               "-fx-padding: 12px 16px;";
    }

    /**
     * Card style for red/warning alert containers.
     */
    public static String getAlertWarningStyle() {
        return "-fx-background-color: " + COLOR_ALERT_RED_BG + "; " +
               "-fx-border-color: " + COLOR_ALERT_RED_BORDER + "; " +
               "-fx-border-width: 1px; " +
               "-fx-background-radius: 8px; " +
               "-fx-border-radius: 8px; " +
               "-fx-padding: 12px 16px;";
    }
}
