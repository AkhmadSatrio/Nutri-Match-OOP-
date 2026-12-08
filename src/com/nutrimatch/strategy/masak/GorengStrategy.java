package com.nutrimatch.strategy.masak;

/**
 * Concrete Cooking Strategy for deep and shallow frying ("Goreng").
 * High thermal immersion causes heavy oil uptake (factor 2.40) and degrades vitamins (45% retention).
 * Emits critical clinical warning for cardiovascular, diabetic, and obese patients.
 */
public class GorengStrategy implements ICookingStrategy {

    public static final String PERINGATAN_GORENG =
            "PERINGATAN: Metode Goreng meningkatkan serapan lemak jenuh & kalori secara drastis! " +
            "Sangat tidak dianjurkan untuk penderita Diabetes Melitus, Hipertensi, serta Obesitas & Kolesterol.";

    @Override
    public String getNamaMetode() {
        return "Goreng";
    }

    @Override
    public double getFaktorSerapanMinyak() {
        return 2.40; // Heavy oil absorption from frying medium
    }

    @Override
    public double getFaktorRetensiVitaminC() {
        return 0.45; // High thermal degradation: only 45% retained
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
        return PERINGATAN_GORENG;
    }
}
