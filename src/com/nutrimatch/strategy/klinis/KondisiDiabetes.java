package com.nutrimatch.strategy.klinis;

import com.nutrimatch.model.KriteriaSAW;

import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Clinical Strategy for Diabetes Mellitus (ID = 2).
 * Strictly penalizes high glycemic carbohydrates and calories, while encouraging high fiber and protein.
 */
public class KondisiDiabetes extends ProfilKlinis {

    public KondisiDiabetes() {
        super(2, "Diabetes Melitus", "Riwayat diabetes tipe 2 / intoleransi glukosa. Pengendalian ketat karbohidrat sederhana dan kalori.");
    }

    @Override
    public double sesuaikanKalori(double tdee, double bmi, String jenisKelamin) {
        if (bmi >= 23.0) {
            return tdee * 0.90; // Overweight diabetic: -10% caloric deficit for glycemic control
        }
        return tdee;
    }

    @Override
    public List<KriteriaSAW> getUrutanKriteriaBahan() {
        List<KriteriaSAW> list = new ArrayList<>();
        list.add(new KriteriaSAW("C1", "Serat", true, hitungBobotRoc(1, 5), 1));
        list.add(new KriteriaSAW("C2", "Protein", true, hitungBobotRoc(2, 5), 2));
        list.add(new KriteriaSAW("C3", "Karbohidrat", false, hitungBobotRoc(3, 5), 3));
        list.add(new KriteriaSAW("C4", "Kalori", false, hitungBobotRoc(4, 5), 4));
        list.add(new KriteriaSAW("C5", "Lemak", false, hitungBobotRoc(5, 5), 5));
        return list;
    }

    @Override
    public List<KriteriaSAW> getUrutanKriteriaMenu() {
        // Blueprint Page 7: P1 Karbohidrat (C), P2 Jaccard (B), P3 Protein (B), P4 Kalori (C), P5 Serapan Minyak (C)
        List<KriteriaSAW> list = new ArrayList<>();
        list.add(new KriteriaSAW("C1", "Karbohidrat", false, hitungBobotRoc(1, 5), 1));
        list.add(new KriteriaSAW("C2", "Jaccard", true, hitungBobotRoc(2, 5), 2));
        list.add(new KriteriaSAW("C3", "Protein", true, hitungBobotRoc(3, 5), 3));
        list.add(new KriteriaSAW("C4", "Kalori", false, hitungBobotRoc(4, 5), 4));
        list.add(new KriteriaSAW("C5", "Serapan Minyak", false, hitungBobotRoc(5, 5), 5));
        return list;
    }

    @Override
    public double getPersentaseKarbohidrat() {
        return 0.45; // 45% Complex Carbohydrates
    }

    @Override
    public double getPersentaseProtein() {
        return 0.25; // 25% Protein
    }

    @Override
    public double getPersentaseLemak() {
        return 0.30; // 30% Healthy Fats
    }

    @Override
    public double getBatasNatriumMg() {
        return 1500.0; // 1500 mg limit to protect renal and cardiovascular systems
    }

    @Override
    public double getBatasKolesterolMg() {
        return 200.0; // 200 mg limit
    }
}
