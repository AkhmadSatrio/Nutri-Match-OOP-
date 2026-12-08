package com.nutrimatch.strategy.klinis;

import com.nutrimatch.model.KriteriaSAW;

import java.util.List;

/**
 * Abstract Superclass representing a Clinical Condition Strategy (Strategy Pattern).
 * Encapsulates dynamic criteria prioritization (Dynamic ROC), polymorphic calorie adjustment,
 * macronutrient distribution, and clinical micronutrient thresholds without if-else branching.
 */
public abstract class ProfilKlinis {

    protected int idKondisi;
    protected String namaKondisi;
    protected String deskripsi;

    public ProfilKlinis() {
    }

    public ProfilKlinis(int idKondisi, String namaKondisi, String deskripsi) {
        this.idKondisi = idKondisi;
        this.namaKondisi = namaKondisi;
        this.deskripsi = deskripsi;
    }

    /**
     * Calculates ROC (Rank Order Centroid) weight for a given rank priority k out of total K criteria.
     * Formula: Wk = (1 / K) * sum_{i=k}^{K} (1 / i)
     *
     * @param k Priority rank index (1-based, 1 is highest priority)
     * @param totalK Total number of criteria (default K = 5)
     * @return Normalized ROC weight Wk
     */
    public static double hitungBobotRoc(int k, int totalK) {
        if (k < 1 || k > totalK || totalK <= 0) {
            return 0.0;
        }
        double sum = 0.0;
        for (int i = k; i <= totalK; i++) {
            sum += 1.0 / i;
        }
        return sum / totalK;
    }

    /**
     * Polymorphically adjusts the patient's daily calorie requirement based on
     * disease pathophysiology and BMI category.
     *
     * @param tdee Total Daily Energy Expenditure (Mifflin-St Jeor * PAL)
     * @param bmi Body Mass Index (IMT)
     * @param jenisKelamin "Laki-laki" or "Perempuan"
     * @return Adjusted daily caloric target (kkal)
     */
    public abstract double sesuaikanKalori(double tdee, double bmi, String jenisKelamin);

    /**
     * Retrieves the prioritized list of 5 criteria and dynamic ROC weights
     * for Step 1 Raw Food Ingredient evaluation (BahanMakanan).
     *
     * @return List of 5 KriteriaSAW for ingredients
     */
    public abstract List<KriteriaSAW> getUrutanKriteriaBahan();

    /**
     * Retrieves the prioritized list of 5 criteria and dynamic ROC weights
     * for Step 2 Prepared Dish evaluation (MenuMakanan) corresponding to
     * Blueprint Matriks Pergeseran Bobot Dynamic ROC.
     *
     * @return List of 5 KriteriaSAW for dishes
     */
    public abstract List<KriteriaSAW> getUrutanKriteriaMenu();

    /**
     * Target carbohydrate proportion in daily calorie distribution (e.g. 0.55 = 55%).
     */
    public abstract double getPersentaseKarbohidrat();

    /**
     * Target protein proportion in daily calorie distribution (e.g. 0.20 = 20%).
     */
    public abstract double getPersentaseProtein();

    /**
     * Target fat proportion in daily calorie distribution (e.g. 0.25 = 25%).
     */
    public abstract double getPersentaseLemak();

    /**
     * Daily upper intake limit for Sodium (Natrium) in milligrams (mg).
     */
    public abstract double getBatasNatriumMg();

    /**
     * Daily upper intake limit for Dietary Cholesterol in milligrams (mg).
     */
    public abstract double getBatasKolesterolMg();

    public int getIdKondisi() {
        return idKondisi;
    }

    public void setIdKondisi(int idKondisi) {
        this.idKondisi = idKondisi;
    }

    public String getNamaKondisi() {
        return namaKondisi;
    }

    public void setNamaKondisi(String namaKondisi) {
        this.namaKondisi = namaKondisi;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    @Override
    public String toString() {
        return namaKondisi;
    }
}
