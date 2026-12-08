package com.nutrimatch.strategy.klinis;

import com.nutrimatch.model.KriteriaSAW;

import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Clinical Strategy for Autoimmune Disorders (ID = 6).
 * Follows an anti-inflammatory diet: strictly penalizes deep frying (Non-Goreng Cost priority 1),
 * prioritizes vitamin retention, natural antioxidant ingredients, and moderate sodium.
 */
public class KondisiAutoimun extends ProfilKlinis {

    public KondisiAutoimun() {
        super(6, "Autoimun", "Gangguan sistem imun inflamatorik. Menerapkan diet anti-inflamasi, menghindari minyak gorengan oksidatif, serta tinggi antioksidan.");
    }

    @Override
    public double sesuaikanKalori(double tdee, double bmi, String jenisKelamin) {
        return tdee; // Normal maintenance caloric intake
    }

    @Override
    public List<KriteriaSAW> getUrutanKriteriaBahan() {
        List<KriteriaSAW> list = new ArrayList<>();
        list.add(new KriteriaSAW("C1", "VitaminC", true, hitungBobotRoc(1, 5), 1));
        list.add(new KriteriaSAW("C2", "Protein", true, hitungBobotRoc(2, 5), 2));
        list.add(new KriteriaSAW("C3", "Serat", true, hitungBobotRoc(3, 5), 3));
        list.add(new KriteriaSAW("C4", "Natrium", false, hitungBobotRoc(4, 5), 4));
        list.add(new KriteriaSAW("C5", "Lemak", false, hitungBobotRoc(5, 5), 5));
        return list;
    }

    @Override
    public List<KriteriaSAW> getUrutanKriteriaMenu() {
        // Blueprint Page 7: P1 Non-Goreng (C), P2 Retensi Vit (B), P3 Jaccard (B), P4 Protein (B), P5 Natrium (C)
        List<KriteriaSAW> list = new ArrayList<>();
        list.add(new KriteriaSAW("C1", "Non-Goreng", false, hitungBobotRoc(1, 5), 1));
        list.add(new KriteriaSAW("C2", "Retensi Vit", true, hitungBobotRoc(2, 5), 2));
        list.add(new KriteriaSAW("C3", "Jaccard", true, hitungBobotRoc(3, 5), 3));
        list.add(new KriteriaSAW("C4", "Protein", true, hitungBobotRoc(4, 5), 4));
        list.add(new KriteriaSAW("C5", "Natrium", false, hitungBobotRoc(5, 5), 5));
        return list;
    }

    @Override
    public double getPersentaseKarbohidrat() {
        return 0.50; // 50%
    }

    @Override
    public double getPersentaseProtein() {
        return 0.25; // 25%
    }

    @Override
    public double getPersentaseLemak() {
        return 0.25; // 25% Anti-inflammatory Omega-3 & unsaturated fats
    }

    @Override
    public double getBatasNatriumMg() {
        return 1500.0;
    }

    @Override
    public double getBatasKolesterolMg() {
        return 250.0;
    }
}
