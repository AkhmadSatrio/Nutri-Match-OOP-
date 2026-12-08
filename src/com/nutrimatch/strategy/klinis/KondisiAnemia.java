package com.nutrimatch.strategy.klinis;

import com.nutrimatch.model.KriteriaSAW;

import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Clinical Strategy for Anemia / Iron Deficiency (ID = 5).
 * Prioritizes high bioavailable Iron (Fe), synergistic Vitamin C (retention), protein, and slight caloric surplus.
 */
public class KondisiAnemia extends ProfilKlinis {

    public KondisiAnemia() {
        super(5, "Anemia", "Defisiensi zat besi / penurunan hemoglobin. Prioritas pemenuhan zat besi (Fe), vitamin C sebagai booster serapan, dan protein.");
    }

    @Override
    public double sesuaikanKalori(double tdee, double bmi, String jenisKelamin) {
        return tdee * 1.05; // +5% caloric boost for cell regeneration and energy recovery
    }

    @Override
    public List<KriteriaSAW> getUrutanKriteriaBahan() {
        List<KriteriaSAW> list = new ArrayList<>();
        list.add(new KriteriaSAW("C1", "ZatBesi", true, hitungBobotRoc(1, 5), 1));
        list.add(new KriteriaSAW("C2", "VitaminC", true, hitungBobotRoc(2, 5), 2));
        list.add(new KriteriaSAW("C3", "Protein", true, hitungBobotRoc(3, 5), 3));
        list.add(new KriteriaSAW("C4", "Kalori", true, hitungBobotRoc(4, 5), 4));
        list.add(new KriteriaSAW("C5", "Lemak", false, hitungBobotRoc(5, 5), 5));
        return list;
    }

    @Override
    public List<KriteriaSAW> getUrutanKriteriaMenu() {
        // Blueprint Page 7: P1 Jaccard Fe (B), P2 Protein (B), P3 Retensi Vit C (B), P4 Kalori (B), P5 Serapan Minyak (C)
        List<KriteriaSAW> list = new ArrayList<>();
        list.add(new KriteriaSAW("C1", "Jaccard Fe", true, hitungBobotRoc(1, 5), 1));
        list.add(new KriteriaSAW("C2", "Protein", true, hitungBobotRoc(2, 5), 2));
        list.add(new KriteriaSAW("C3", "Retensi Vit C", true, hitungBobotRoc(3, 5), 3));
        list.add(new KriteriaSAW("C4", "Kalori", true, hitungBobotRoc(4, 5), 4));
        list.add(new KriteriaSAW("C5", "Serapan Minyak", false, hitungBobotRoc(5, 5), 5));
        return list;
    }

    @Override
    public double getPersentaseKarbohidrat() {
        return 0.50; // 50%
    }

    @Override
    public double getPersentaseProtein() {
        return 0.30; // 30% High protein for hemoglobin synthesis
    }

    @Override
    public double getPersentaseLemak() {
        return 0.20; // 20%
    }

    @Override
    public double getBatasNatriumMg() {
        return 2000.0;
    }

    @Override
    public double getBatasKolesterolMg() {
        return 300.0;
    }
}
