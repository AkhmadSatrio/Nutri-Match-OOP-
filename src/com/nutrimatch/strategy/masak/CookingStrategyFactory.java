package com.nutrimatch.strategy.masak;

import java.util.Arrays;
import java.util.List;

/**
 * Factory Pattern implementation for ICookingStrategy instances.
 * Centralizes instantiation of cooking strategies based on method name,
 * decoupling UI components (e.g. ComboBox selection) from concrete strategy subclasses.
 */
public class CookingStrategyFactory {

    /**
     * Creates an ICookingStrategy corresponding to the selected cooking method name.
     *
     * @param metodeMasak Name of method (e.g. "Rebus/Kukus", "Goreng", "Tumis", "Panggang", "Mentah/Segar")
     * @return Concrete ICookingStrategy implementation
     */
    public static ICookingStrategy createStrategy(String metodeMasak) {
        if (metodeMasak == null) {
            return new RebusKukusStrategy();
        }
        String clean = metodeMasak.trim().toLowerCase();
        if (clean.contains("goreng")) {
            return new GorengStrategy();
        } else if (clean.contains("tumis") || clean.contains("cah")) {
            return new TumisStrategy();
        } else if (clean.contains("panggang") || clean.contains("bakar") || clean.contains("grill")) {
            return new PanggangStrategy();
        } else if (clean.contains("mentah") || clean.contains("segar") || clean.contains("fresh")) {
            return new MentahSegarStrategy();
        } else {
            // Default to Rebus/Kukus (boil/steam)
            return new RebusKukusStrategy();
        }
    }

    /**
     * Returns an immutable list of standard cooking method display names for UI ComboBoxes.
     *
     * @return List of cooking method names
     */
    public static List<String> getAvailableMethods() {
        return Arrays.asList("Rebus/Kukus", "Tumis", "Panggang", "Goreng", "Mentah/Segar");
    }
}
