package com.nutrimatch.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.File;

/**
 * Utility for robust local image loading and fallback placeholder rendering.
 * Demonstrates Method Overloading (loadImage(String) vs loadImage(String, double, double)).
 * Reads local .jpg files directly via new File(path).toURI().toString() without resource path failures.
 * If an image file is missing, provides an elegant clean graphic placeholder so UI never crashes.
 */
public class ImageLoaderUtil {

    private static final double DEFAULT_WIDTH = 120.0;
    private static final double DEFAULT_HEIGHT = 120.0;

    /**
     * Overloaded method 1: Loads an image with default square dimensions (120x120).
     *
     * @param path Local path to image file (e.g. "pangan/bahan/BM1.jpg")
     * @return JavaFX Image instance or null if unavailable
     */
    public static Image loadImage(String path) {
        return loadImage(path, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    /**
     * Overloaded method 2: Loads an image with custom requested width and height.
     * Searches relative path, zero-padded variations, and case variations.
     *
     * @param path   Relative file path from database foto_url
     * @param width  Target bounding width
     * @param height Target bounding height
     * @return JavaFX Image instance or null if file not found
     */
    public static Image loadImage(String path, double width, double height) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }

        File targetFile = resolveExistingFile(path.trim());
        if (targetFile != null && targetFile.exists() && targetFile.isFile()) {
            try {
                String uri = targetFile.toURI().toString();
                return new Image(uri, width, height, false, true, true);
            } catch (Exception ignored) {
                // Return null to trigger placeholder node
            }
        }
        return null;
    }

    /**
     * Creates a visual graphic Node for the given image path.
     * If the image exists, wraps it in an ImageView.
     * If the image does NOT exist, constructs a graceful StackPane placeholder
     * with soft background and identifier text so the layout never breaks or crashes.
     *
     * @param path            Relative image path
     * @param width           Render width
     * @param height          Render height
     * @param placeholderText Label to show on fallback placeholder (e.g. "BM01", "Gado-Gado")
     * @return JavaFX Node (ImageView or StackPane)
     */
    public static Node createImageView(String path, double width, double height, String placeholderText) {
        return createRoundedImageView(path, width, height, 8.0, placeholderText);
    }

    /**
     * Creates a uniformly sized, neatly clipped image with rounded corners.
     * Guarantees identical dimensions across all menu cards.
     *
     * @param path            Relative image path
     * @param width           Render width
     * @param height          Render height
     * @param cornerRadius    Radius for rounded rectangle clip
     * @param placeholderText Fallback text
     * @return JavaFX Node
     */
    public static Node createRoundedImageView(String path, double width, double height, double cornerRadius, String placeholderText) {
        Image img = loadImage(path, width, height);

        if (img != null && !img.isError()) {
            ImageView iv = new ImageView(img);
            iv.setFitWidth(width);
            iv.setFitHeight(height);
            iv.setPreserveRatio(false);
            iv.setSmooth(true);

            Rectangle clip = new Rectangle(width, height);
            clip.setArcWidth(cornerRadius * 2);
            clip.setArcHeight(cornerRadius * 2);
            iv.setClip(clip);

            return iv;
        }

        // Clean Fallback Graphic Placeholder
        StackPane placeholder = new StackPane();
        placeholder.setPrefSize(width, height);
        placeholder.setMinSize(width, height);
        placeholder.setMaxSize(width, height);
        placeholder.setStyle("-fx-background-color: #f1f5f9; " +
                             "-fx-background-radius: " + cornerRadius + "px; " +
                             "-fx-border-color: #cbd5e1; " +
                             "-fx-border-radius: " + cornerRadius + "px; " +
                             "-fx-border-width: 1px; " +
                             "-fx-border-style: dashed;");

        Label lbl = new Label(placeholderText != null ? placeholderText : "Pangan");
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, Math.max(10, width * 0.08)));
        lbl.setTextFill(javafx.scene.paint.Color.web(AppTheme.COLOR_TEXT_MUTED));
        lbl.setWrapText(true);
        lbl.setAlignment(Pos.CENTER);

        placeholder.getChildren().add(lbl);
        return placeholder;
    }

    /**
     * Resolves local file by checking exact path, case insensitivity,
     * and zero-padding variants (e.g. BM1.jpg <-> BM01.jpg).
     */
    private static File resolveExistingFile(String path) {
        // 1. Direct file check
        File direct = new File(path);
        if (direct.exists()) return direct;

        // 2. Check in workspace root (if path was relative)
        File inCwd = new File(".", path);
        if (inCwd.exists()) return inCwd;

        // 3. Try zero-padded conversion (BM1.jpg -> BM01.jpg)
        String altPadded = convertPadding(path);
        if (altPadded != null) {
            File altFile = new File(altPadded);
            if (altFile.exists()) return altFile;

            File altInCwd = new File(".", altPadded);
            if (altInCwd.exists()) return altInCwd;
        }

        // 4. Try unpadded conversion (BM01.jpg -> BM1.jpg)
        String altUnpadded = convertUnpadded(path);
        if (altUnpadded != null) {
            File altFile = new File(altUnpadded);
            if (altFile.exists()) return altFile;

            File altInCwd = new File(".", altUnpadded);
            if (altInCwd.exists()) return altInCwd;
        }

        // 5. Try uppercase/lowercase Pangan folder check
        if (path.toLowerCase().startsWith("pangan/")) {
            String capitalPath = "Pangan/" + path.substring(7);
            File capFile = new File(capitalPath);
            if (capFile.exists()) return capFile;

            if (altPadded != null && altPadded.toLowerCase().startsWith("pangan/")) {
                File altCap = new File("Pangan/" + altPadded.substring(7));
                if (altCap.exists()) return altCap;
            }
        }

        return null;
    }

    private static String convertPadding(String path) {
        // Matches BM1.jpg -> BM01.jpg or MJ1.jpg -> MJ01.jpg
        return path.replaceAll("([B|M|b|m][M|J|m|j])([1-9])\\.jpg", "$10$2.jpg");
    }

    private static String convertUnpadded(String path) {
        // Matches BM01.jpg -> BM1.jpg or MJ01.jpg -> MJ1.jpg
        return path.replaceAll("([B|M|b|m][M|J|m|j])0([1-9])\\.jpg", "$1$2.jpg");
    }
}
