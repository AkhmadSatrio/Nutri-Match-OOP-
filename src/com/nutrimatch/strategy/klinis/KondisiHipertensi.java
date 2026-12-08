package com.nutrimatch.strategy.klinis;

import com.nutrimatch.model.KriteriaSAW;

import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Clinical Strategy for Hypertension (ID = 3).
 * Prioritizes DASH diet principles: low sodium (Cost priority 1), reduced oil/fat, and increased potassium/protein.
 */
public class KondisiHipertensi extends ProfilKlinis {

    public KondisiHipertensi() {
        super(3, "Hipertensi", "Tekanan darah tinggi. Pola makan mengadopsi prinsip diet DASH dengan restriksi ketat asupan natrium.");
    }

    @Override
    public double sesuaikanKalori(double tdee, double bmi, String jenisKelamin) {
        return tdee * 0.95; // 5% slight deficit/adjustment for cardiovascular health
    }

    @Override
    public List<KriteriaSAW> getUrutanKriteriaBahan() {
        List<KriteriaSAW> list = new ArrayList<>();
        list.add(new KriteriaSAW("C1", "Natrium", false, hitungBobotRoc(1, 5), 1));
        list.add(new KriteriaSAW("C2", "Serat", true, hitungBobotRoc(2, 5), 2));
        list.add(new KriteriaSAW("C3", "Protein", true, hitungBobotRoc(3, 5), 3));
        list.add(new KriteriaSAW("C4", "Lemak", false, hitungBobotRoc(4, 5), 4));
        list.add(new KriteriaSAW("C5", "Kolesterol", false, hitungBobotRoc(5, 5), 5));
        return list;
    }

    @Override
    public List<KriteriaSAW> getUrutanKriteriaMenu() {
        // Blueprint Page 7: P1 Natrium (C), P2 Jaccard (B), P3 Serapan Minyak (C), P4 Lemak (C), P5 Protein (B)
        List<KriteriaSAW> list = new ArrayList<>();
        list.add(new KriteriaSAW("C1", "Natrium", false, hitungBobotRoc(1, 5), 1));
        list.add(new KriteriaSAW("C2", "Jaccard", true, hitungBobotRoc(2, 5), 2));
        list.add(new KriteriaSAW("C3", "Serapan Minyak", false, hitungBobotRoc(3, 5), 3));
        list.add(new KriteriaSAW("C4", "Lemak", false, hitungBobotRoc(4, 5), 4));
        list.add(new KriteriaSAW("C5", "Protein", true, hitungBobotRoc(5, 5), 5));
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
        return 0.25; // 25%
    }

    @Override
    public double getBatasNatriumMg() {
        return 1200.0; // Strictly restricted sodium: 1200 mg
    }

    @Override
    public double getBatasKolesterolMg() {
        return 250.0;
    }
}
