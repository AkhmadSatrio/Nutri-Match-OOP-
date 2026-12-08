package com.nutrimatch.strategy.masak;

/**
 * Concrete Cooking Strategy for stir-frying and sautéing ("Tumis").
 * Fast cooking in shallow hot oil (factor 1.40) with brief heat exposure preserving 75% vitamin C.
 */
public class TumisStrategy implements ICookingStrategy {

    @Override
    public String getNamaMetode() {
        return "Tumis";
    }

    @Override
    public double getFaktorSerapanMinyak() {
        return 1.40; // Moderate oil absorption from sauté pan
    }

    @Override
    public double getFaktorRetensiVitaminC() {
        return 0.75; // 75% vitamin retention due to rapid cooking time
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
        return null;
    }
}
