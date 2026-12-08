package com.nutrimatch.strategy.klinis;

import com.nutrimatch.model.KriteriaSAW;

import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Clinical Strategy for Healthy / Normal profile (ID = 1).
 * Focuses on balanced macronutrient distribution and prioritizing user ingredient preference.
 */
public class KondisiNormal extends ProfilKlinis {

    public KondisiNormal() {
        super(1, "Normal", "Kondisi tubuh sehat tanpa kontraindikasi klinis khusus. Rekomendasi berfokus pada gizi seimbang.");
    }

    @Override
    public double sesuaikanKalori(double tdee, double bmi, String jenisKelamin) {
        if (bmi < 18.5) {
            return tdee * 1.10; // Underweight: +10% surplus for healthy weight gain
        } else if (bmi >= 25.0) {
            return tdee * 0.90; // Overweight: -10% gentle deficit
        }
        return tdee; // Normal: maintenance calories
    }

    @Override
    public List<KriteriaSAW> getUrutanKriteriaBahan() {
        List<KriteriaSAW> list = new ArrayList<>();
        list.add(new KriteriaSAW("C1", "Protein", true, hitungBobotRoc(1, 5), 1));
        list.add(new KriteriaSAW("C2", "Serat", true, hitungBobotRoc(2, 5), 2));
        list.add(new KriteriaSAW("C3", "Kalori", true, hitungBobotRoc(3, 5), 3));
        list.add(new KriteriaSAW("C4", "Lemak", false, hitungBobotRoc(4, 5), 4));
        list.add(new KriteriaSAW("C5", "Natrium", false, hitungBobotRoc(5, 5), 5));
        return list;
    }

    @Override
    public List<KriteriaSAW> getUrutanKriteriaMenu() {
        // Blueprint Page 7: P1 Jaccard (B), P2 Protein (B), P3 Retensi Vit (B), P4 Lemak (C), P5 Serapan Minyak (C)
        List<KriteriaSAW> list = new ArrayList<>();
        list.add(new KriteriaSAW("C1", "Jaccard", true, hitungBobotRoc(1, 5), 1));
        list.add(new KriteriaSAW("C2", "Protein", true, hitungBobotRoc(2, 5), 2));
        list.add(new KriteriaSAW("C3", "Retensi Vit", true, hitungBobotRoc(3, 5), 3));
        list.add(new KriteriaSAW("C4", "Lemak", false, hitungBobotRoc(4, 5), 4));
        list.add(new KriteriaSAW("C5", "Serapan Minyak", false, hitungBobotRoc(5, 5), 5));
        return list;
    }

    @Override
    public double getPersentaseKarbohidrat() {
        return 0.55; // 55% Carbohydrates
    }

    @Override
    public double getPersentaseProtein() {
        return 0.20; // 20% Protein
    }

    @Override
    public double getPersentaseLemak() {
        return 0.25; // 25% Healthy Fats
    }

    @Override
    public double getBatasNatriumMg() {
        return 2000.0; // Standard daily limit: 2000 mg
    }

    @Override
    public double getBatasKolesterolMg() {
        return 300.0; // Standard daily limit: 300 mg
    }
}
