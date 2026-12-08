package com.nutrimatch.strategy.masak;

/**
 * Concrete Cooking Strategy for boiling and steaming ("Rebus/Kukus").
 * Water-based thermal processing with no added oil (factor 1.0) and 70% vitamin C retention.
 */
public class RebusKukusStrategy implements ICookingStrategy {

    @Override
    public String getNamaMetode() {
        return "Rebus/Kukus";
    }

    @Override
    public double getFaktorSerapanMinyak() {
        return 1.0; // No added cooking oil
    }

    @Override
    public double getFaktorRetensiVitaminC() {
        return 0.70; // 70% vitamin C retained (30% thermal/leaching loss)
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
        return null; // Heart-healthy and diabetic-safe
    }
}
