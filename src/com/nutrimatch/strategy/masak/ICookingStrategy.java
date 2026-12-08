package com.nutrimatch.strategy.masak;

/**
 * Strategy Pattern interface for cooking methods and preparation techniques.
 * Dynamically recalculates oil absorption factors, vitamin C retention,
 * added fat and calories, and provides clinical alerts without procedural if-else branching.
 */
public interface ICookingStrategy {

    /**
     * Returns the formal culinary name of this cooking technique.
     *
     * @return Name string (e.g. "Rebus/Kukus", "Goreng")
     */
    String getNamaMetode();

    /**
     * Multiplier factor representing oil absorption into the food matrix during cooking.
     *
     * @return Oil absorption multiplier
     */
    double getFaktorSerapanMinyak();

    /**
     * Proportion of heat-sensitive micronutrients (notably Vitamin C) retained after cooking.
     * Value between 0.0 (total loss) and 1.0 (100% preservation).
     *
     * @return Retention fraction (0.0 - 1.0)
     */
    double getFaktorRetensiVitaminC();

    /**
     * Calculates the final dish fat content based on baseline fat, scaling ratio,
     * and oil multiplier ratio between active and default cooking methods.
     * Formula: Lemak_akhir = Lemak_dasar * Rasio * (FaktorMinyak_aktif / FaktorMinyak_default)
     *
     * @param lemakDasar Baseline fat of the recipe (g)
     * @param rasioGramasi Gram scaling ratio (Gram_baru / Gram_standar)
     * @param faktorMinyakDefault Default recipe oil factor
     * @return Final computed fat (g)
     */
    double hitungLemakAkhir(double lemakDasar, double rasioGramasi, double faktorMinyakDefault);

    /**
     * Calculates extra calories introduced by newly absorbed cooking oil.
     * Formula: Kalori_tambahan = max(0, DeltaLemak * 9 kkal)
     *
     * @param deltaLemak Difference between final fat and scaled baseline fat (g)
     * @return Additional calories from oil (kcal)
     */
    double hitungTambahanKaloriMinyak(double deltaLemak);

    /**
     * Returns a medical warning string if the cooking technique is contraindicated,
     * or null / empty string if safe.
     *
     * @return Clinical warning message or null
     */
    String getPeringatanKlinis();
}
