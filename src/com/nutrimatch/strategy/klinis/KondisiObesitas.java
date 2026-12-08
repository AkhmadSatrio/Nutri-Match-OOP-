package com.nutrimatch.strategy.klinis;

import com.nutrimatch.model.KriteriaSAW;

import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Clinical Strategy for Obesity & Hypercholesterolemia (ID = 4).
 * Implements safe 20% caloric deficit, strictly penalizes cholesterol, fat, oil, and calories.
 */
public class KondisiObesitas extends ProfilKlinis {

    public KondisiObesitas() {
        super(4, "Obesitas & Kolesterol", "Indeks massa tubuh tinggi dan/atau hiperkolesterolemia. Defisit kalori terukur (-20%) serta restriksi lemak jenuh.");
    }

    @Override
    public double sesuaikanKalori(double tdee, double bmi, String jenisKelamin) {
        return tdee * 0.80; // 20% caloric deficit for safe sustained fat loss
    }

    @Override
    public List<KriteriaSAW> getUrutanKriteriaBahan() {
        List<KriteriaSAW> list = new ArrayList<>();
        list.add(new KriteriaSAW("C1", "Serat", true, hitungBobotRoc(1, 5), 1));
        list.add(new KriteriaSAW("C2", "Protein", true, hitungBobotRoc(2, 5), 2));
        list.add(new KriteriaSAW("C3", "Kolesterol", false, hitungBobotRoc(3, 5), 3));
        list.add(new KriteriaSAW("C4", "Lemak", false, hitungBobotRoc(4, 5), 4));
        list.add(new KriteriaSAW("C5", "Kalori", false, hitungBobotRoc(5, 5), 5));
        return list;
    }

    @Override
    public List<KriteriaSAW> getUrutanKriteriaMenu() {
        // Blueprint Page 7: P1 Kolesterol (C), P2 Lemak (C), P3 Serapan Minyak (C), P4 Kalori (C), P5 Jaccard (B)
        List<KriteriaSAW> list = new ArrayList<>();
        list.add(new KriteriaSAW("C1", "Kolesterol", false, hitungBobotRoc(1, 5), 1));
        list.add(new KriteriaSAW("C2", "Lemak", false, hitungBobotRoc(2, 5), 2));
        list.add(new KriteriaSAW("C3", "Serapan Minyak", false, hitungBobotRoc(3, 5), 3));
        list.add(new KriteriaSAW("C4", "Kalori", false, hitungBobotRoc(4, 5), 4));
        list.add(new KriteriaSAW("C5", "Jaccard", true, hitungBobotRoc(5, 5), 5));
        return list;
    }

    @Override
    public double getPersentaseKarbohidrat() {
        return 0.40; // 40% Low refined carbs
    }

    @Override
    public double getPersentaseProtein() {
        return 0.35; // 35% High lean protein to preserve lean muscle mass
    }

    @Override
    public double getPersentaseLemak() {
        return 0.25; // 25% Healthy unsaturated fats
    }

    @Override
    public double getBatasNatriumMg() {
        return 1500.0;
    }

    @Override
    public double getBatasKolesterolMg() {
        return 180.0; // Strictly restricted cholesterol: < 180 mg
    }
}
