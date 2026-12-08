package com.nutrimatch.strategy.masak;

/**
 * Concrete Cooking Strategy for raw / fresh preparation ("Mentah/Segar").
 * Zero oil absorption (factor 1.0) and 100% vitamin retention (factor 1.0).
 */
public class MentahSegarStrategy implements ICookingStrategy {

    @Override
    public String getNamaMetode() {
        return "Mentah/Segar";
    }

    @Override
    public double getFaktorSerapanMinyak() {
        return 1.0; // Baseline matrix with no oil addition
    }

    @Override
    public double getFaktorRetensiVitaminC() {
        return 1.0; // 100% nutrient and enzyme preservation
    }

    @Override
    public double hitungLemakAkhir(double lemakDasar, double rasioGramasi, double faktorMinyakDefault) {
        double safeDefault = (faktorMinyakDefault > 0) ? faktorMinyakDefault : 1.0;
        return lemakDasar * rasioGramasi * (getFaktorSerapanMinyak() / safeDefault);
    }

    @Override
    public double hitungTambahanKaloriMinyak(double deltaLemak) {
        return Math.max(0.0, deltaLemak * 9.0);
    }

    @Override
    public String getPeringatanKlinis() {
        return null; // Fresh preparation is safe across all clinical conditions
    }
}
