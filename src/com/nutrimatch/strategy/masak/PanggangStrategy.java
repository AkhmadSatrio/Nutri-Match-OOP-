package com.nutrimatch.strategy.masak;

/**
 * Concrete Cooking Strategy for grilling and roasting ("Panggang").
 * Dry radiant heat with minimal brushing oil (factor 1.10) and 60% vitamin C retention.
 */
public class PanggangStrategy implements ICookingStrategy {

    @Override
    public String getNamaMetode() {
        return "Panggang";
    }

    @Override
    public double getFaktorSerapanMinyak() {
        return 1.10; // Minimal oil coating/brushing
    }

    @Override
    public double getFaktorRetensiVitaminC() {
        return 0.60; // 60% vitamin retention under direct dry heat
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
