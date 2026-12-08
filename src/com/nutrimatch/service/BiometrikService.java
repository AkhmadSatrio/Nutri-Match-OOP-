package com.nutrimatch.service;

import com.nutrimatch.model.HasilBiometrik;
import com.nutrimatch.model.ProfilPengguna;
import com.nutrimatch.strategy.klinis.ProfilKlinis;

/**
 * Service calculating complete clinical anthropometry and daily nutritional targets (Output 1).
 * Computes Broca ideal weight, BMI with Kemenkes classification, Mifflin-St Jeor BMR/TDEE,
 * polymorphic clinical adjustments, daily fluid requirement (30 ml * BB), macronutrients,
 * and 6 essential micronutrient targets.
 */
public class BiometrikService {

    private static final double PAL_DEFAULT = 1.35; // Physical Activity Level for light/moderate lifestyle

    /**
     * Calculates complete biometric and nutritional target output for the given user profile.
     *
     * @param profil User profile containing age, gender, height, weight, and clinical condition
     * @return Fully populated HasilBiometrik instance
     */
    public HasilBiometrik hitungBiometrik(ProfilPengguna profil) {
        if (profil == null) {
            return new HasilBiometrik();
        }

        double bb = profil.getBeratBadan();
        double tb = profil.getTinggiBadan();
        int usia = profil.getUsia();
        String gender = profil.getJenisKelamin();
        boolean isPria = gender != null && gender.equalsIgnoreCase("Laki-laki");
        ProfilKlinis klinis = profil.getProfilKlinis();

        // 1. Ideal Body Weight (Formula Broca standard Indonesia)
        double bbi;
        if (isPria) {
            bbi = (tb < 160.0) ? (tb - 100.0) : ((tb - 100.0) - (0.10 * (tb - 100.0)));
        } else {
            bbi = (tb < 150.0) ? (tb - 100.0) : ((tb - 100.0) - (0.15 * (tb - 100.0)));
        }
        bbi = Math.max(10.0, bbi);

        // 2. Body Mass Index (IMT) = BB / (TB/100)^2
        double tbMeter = tb / 100.0;
        double bmi = (tbMeter > 0) ? (bb / (tbMeter * tbMeter)) : 0.0;

        // Kemenkes / Asia-Pacific BMI category
        String statusGizi;
        if (bmi < 18.5) {
            statusGizi = "Kurus (Kekurangan Berat Badan)";
        } else if (bmi <= 22.9) {
            statusGizi = "Normal (Ideal)";
        } else if (bmi <= 24.9) {
            statusGizi = "Kelebihan Berat Badan (Overweight)";
        } else {
            statusGizi = "Obesitas";
        }

        // 3. Basal Metabolic Rate (Mifflin-St Jeor formula)
        double bmr;
        if (isPria) {
            bmr = (10.0 * bb) + (6.25 * tb) - (5.0 * usia) + 5.0;
        } else {
            bmr = (10.0 * bb) + (6.25 * tb) - (5.0 * usia) - 161.0;
        }
        bmr = Math.max(500.0, bmr);

        // 4. Total Daily Energy Expenditure (TDEE = BMR * PAL)
        double tdee = bmr * PAL_DEFAULT;

        // 5. Polymorphic Clinical Calorie Target Adjustment
        double targetKalori = (klinis != null) ? klinis.sesuaikanKalori(tdee, bmi, gender) : tdee;

        // 6. Daily Fluid Requirement (30 ml * BB)
        double kebutuhanCairan = 30.0 * bb;

        // 7. Macronutrient Distribution based on clinical strategy
        double pctKarbo = (klinis != null) ? klinis.getPersentaseKarbohidrat() : 0.55;
        double pctProtein = (klinis != null) ? klinis.getPersentaseProtein() : 0.20;
        double pctLemak = (klinis != null) ? klinis.getPersentaseLemak() : 0.25;

        // Conversion to grams: Karbo & Protein = 4 kcal/g, Fat = 9 kcal/g
        double targetKarboGram = (pctKarbo * targetKalori) / 4.0;
        double targetProteinGram = (pctProtein * targetKalori) / 4.0;
        double targetLemakGram = (pctLemak * targetKalori) / 9.0;

        // Upper intake limits for Sodium & Cholesterol
        double batasNatrium = (klinis != null) ? klinis.getBatasNatriumMg() : 2000.0;
        double batasKolesterol = (klinis != null) ? klinis.getBatasKolesterolMg() : 300.0;

        // 8. 6 Micronutrient Targets (Indonesian RDA / AKG Kemenkes)
        double targetVitA = isPria ? 650.0 : 600.0; // mcg RE
        double targetVitB = isPria ? 1.2 : 1.1; // mg B1
        double targetVitC = 90.0; // mg standard

        // Clinical adjustments for micronutrients
        if (klinis != null) {
            if ("Anemia".equalsIgnoreCase(klinis.getNamaKondisi())) {
                targetVitC = 120.0; // High Vitamin C booster for iron absorption
            } else if ("Autoimun".equalsIgnoreCase(klinis.getNamaKondisi())) {
                targetVitC = 100.0; // Antioxidant immune support
            }
        }

        double targetKalsium = (usia > 50) ? 1200.0 : 1000.0; // mg
        double targetFosfor = 700.0; // mg
        double targetZatBesi;
        if (klinis != null && "Anemia".equalsIgnoreCase(klinis.getNamaKondisi())) {
            targetZatBesi = 25.0; // Therapeutic iron requirement for anemia
        } else {
            targetZatBesi = isPria ? 9.0 : 18.0; // mg (higher for females)
        }

        return new HasilBiometrik(
                bbi, bmi, statusGizi, bmr, tdee, targetKalori, kebutuhanCairan,
                targetKarboGram, targetProteinGram, targetLemakGram,
                batasNatrium, batasKolesterol,
                targetVitA, targetVitB, targetVitC,
                targetKalsium, targetFosfor, targetZatBesi
        );
    }
}
