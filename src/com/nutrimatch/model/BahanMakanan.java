package com.nutrimatch.model;

import com.nutrimatch.service.ISawRankable;

/**
 * Model representing a raw food ingredient (referencing TKPI Kemenkes RI).
 * Subclass of EntitasPangan and implements ISawRankable for Step 1 SAW ranking.
 */
public class BahanMakanan extends EntitasPangan implements ISawRankable {

    private double bddPersen; // Bagian Dapat Dimakan (%)
    private String takaranUrt; // Ukuran Rumah Tangga, e.g. "1 ptg sdg", "1 gls"
    private double kalsium; // mg
    private double fosfor; // mg
    private double zatBesi; // mg (Fe)
    private double vitaminA; // mcg
    private double vitaminB1; // mg
    private double vitaminC; // mg
    private double serat; // g
    private double air; // g
    private double sawScore; // Computed SAW ranking score
    private int ranking; // Rank index (#1, #2, ...)

    public BahanMakanan() {
        super();
    }

    /**
     * Parameterized constructor for raw food ingredient with 12 nutritional parameters.
     */
    public BahanMakanan(String idBahan, String namaBahan, double bddPersen,
                        double kalori, double protein, double lemak, double karbohidrat,
                        double kalsium, double fosfor, double zatBesi,
                        double vitaminA, double vitaminB1, double vitaminC,
                        double serat, double air, double natrium, double kolesterol,
                        String takaranUrt, String fotoUrl) {
        super(idBahan, namaBahan, kalori, karbohidrat, protein, lemak, natrium, kolesterol, fotoUrl);
        this.bddPersen = Math.max(0, Math.min(100, bddPersen));
        this.kalsium = Math.max(0, kalsium);
        this.fosfor = Math.max(0, fosfor);
        this.zatBesi = Math.max(0, zatBesi);
        this.vitaminA = Math.max(0, vitaminA);
        this.vitaminB1 = Math.max(0, vitaminB1);
        this.vitaminC = Math.max(0, vitaminC);
        this.serat = Math.max(0, serat);
        this.air = Math.max(0, air);
        this.takaranUrt = takaranUrt != null ? takaranUrt : "-";
    }

    /**
     * Calculates the effective calorie density after factoring in the edible portion (BDD %).
     *
     * @return Effective calories (kkal) per 100g gross weight
     */
    public double getKaloriEfektif() {
        return this.kalori * (this.bddPersen / 100.0);
    }

    @Override
    public String getId() {
        return this.id;
    }

    public String getIdentifier() {
        return this.id;
    }

    @Override
    public String getDisplayName() {
        return this.nama;
    }

    @Override
    public double getNilaiKriteria(String kriteria) {
        if (kriteria == null) {
            return 0.0;
        }
        String key = kriteria.trim().toLowerCase();
        switch (key) {
            case "kalori":
            case "kalori_100g":
            case "kaloriefektif":
                return getKaloriEfektif();
            case "protein":
            case "protein_100g":
                return this.protein;
            case "lemak":
            case "lemak_100g":
                return this.lemak;
            case "karbohidrat":
            case "karbo":
            case "karbohidrat_100g":
                return this.karbohidrat;
            case "serat":
            case "serat_100g":
                return this.serat;
            case "zatbesi":
            case "zat_besi":
            case "fe":
                return this.zatBesi;
            case "vitaminc":
            case "vitamin_c":
            case "vit_c":
                return this.vitaminC;
            case "vitamina":
            case "vitamin_a":
            case "vit_a":
                return this.vitaminA;
            case "vitaminb1":
            case "vitamin_b1":
            case "vit_b":
                return this.vitaminB1;
            case "kalsium":
            case "kalsium_mg":
                return this.kalsium;
            case "fosfor":
            case "fosfor_mg":
                return this.fosfor;
            case "natrium":
            case "natrium_mg":
                return this.natrium;
            case "kolesterol":
            case "kolesterol_mg":
                return this.kolesterol;
            case "bdd":
            case "bdd_persen":
                return this.bddPersen;
            default:
                return 0.0;
        }
    }

    @Override
    public void setSawScore(double score) {
        this.sawScore = score;
    }

    @Override
    public double getSawScore() {
        return this.sawScore;
    }

    public double getBddPersen() {
        return bddPersen;
    }

    public void setBddPersen(double bddPersen) {
        this.bddPersen = Math.max(0, Math.min(100, bddPersen));
    }

    public String getTakaranUrt() {
        return takaranUrt;
    }

    public void setTakaranUrt(String takaranUrt) {
        this.takaranUrt = takaranUrt;
    }

    public double getKalsium() {
        return kalsium;
    }

    public void setKalsium(double kalsium) {
        this.kalsium = Math.max(0, kalsium);
    }

    public double getFosfor() {
        return fosfor;
    }

    public void setFosfor(double fosfor) {
        this.fosfor = Math.max(0, fosfor);
    }

    public double getZatBesi() {
        return zatBesi;
    }

    public void setZatBesi(double zatBesi) {
        this.zatBesi = Math.max(0, zatBesi);
    }

    public double getVitaminA() {
        return vitaminA;
    }

    public void setVitaminA(double vitaminA) {
        this.vitaminA = Math.max(0, vitaminA);
    }

    public double getVitaminB1() {
        return vitaminB1;
    }

    public void setVitaminB1(double vitaminB1) {
        this.vitaminB1 = Math.max(0, vitaminB1);
    }

    public double getVitaminC() {
        return vitaminC;
    }

    public void setVitaminC(double vitaminC) {
        this.vitaminC = Math.max(0, vitaminC);
    }

    public double getSerat() {
        return serat;
    }

    public void setSerat(double serat) {
        this.serat = Math.max(0, serat);
    }

    public double getAir() {
        return air;
    }

    public void setAir(double air) {
        this.air = Math.max(0, air);
    }

    public int getRanking() {
        return ranking;
    }

    public void setRanking(int ranking) {
        this.ranking = ranking;
    }
}
