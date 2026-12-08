package com.nutrimatch.model;

import com.nutrimatch.service.ISawRankable;

/**
 * Model representing a prepared Indonesian culinary dish (MJ01 - MJ30).
 * Subclass of EntitasPangan and implements ISawRankable for Step 2 SAW ranking.
 */
public class MenuMakanan extends EntitasPangan implements ISawRankable {

    private String deskripsi;
    private double servingWeightGram;
    private Resep resep;
    private double jaccardScore; // Ingredient match percentage (0.0 to 1.0)
    private double sawScore; // Final SAW composite score Vi
    private int ranking; // Ranking position (#1, #2, ...)

    public MenuMakanan() {
        super();
    }

    /**
     * Parameterized constructor for MenuMakanan.
     */
    public MenuMakanan(String idMenu, String namaMenu, String deskripsi,
                       double servingWeightGram, double totalKalori,
                       double totalKarbohidrat, double totalProtein,
                       double totalLemak, double totalKolesterol,
                       double totalNatrium, String fotoUrl) {
        super(idMenu, namaMenu, totalKalori, totalKarbohidrat, totalProtein, totalLemak, totalNatrium, totalKolesterol, fotoUrl);
        this.deskripsi = deskripsi;
        this.servingWeightGram = Math.max(0, servingWeightGram);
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
            case "jaccard":
            case "jaccard fe":
            case "kecocokan":
                return this.jaccardScore;
            case "protein":
                return this.protein;
            case "lemak":
                return this.lemak;
            case "karbohidrat":
                return this.karbohidrat;
            case "kalori":
                return this.kalori;
            case "natrium":
                return this.natrium;
            case "kolesterol":
                return this.kolesterol;
            case "serapan minyak":
            case "minyak":
                return (this.resep != null) ? this.resep.getFaktorSerapanMinyak() : 1.0;
            case "retensi vit":
            case "retensi vit c":
            case "vitamin":
                return (this.resep != null) ? this.resep.getFaktorDegradasiVit() : 0.7;
            case "non-goreng":
            case "nongoreng":
                // If cooking method is Goreng, penalize with high cost value (e.g. 5.0), else 1.0
                if (this.resep != null && "Goreng".equalsIgnoreCase(this.resep.getMetodeMasakDefault())) {
                    return 5.0;
                }
                return 1.0;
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

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public double getServingWeightGram() {
        return servingWeightGram;
    }

    public void setServingWeightGram(double servingWeightGram) {
        this.servingWeightGram = Math.max(0, servingWeightGram);
    }

    public Resep getResep() {
        return resep;
    }

    public void setResep(Resep resep) {
        this.resep = resep;
    }

    public double getJaccardScore() {
        return jaccardScore;
    }

    public void setJaccardScore(double jaccardScore) {
        this.jaccardScore = Math.max(0.0, Math.min(1.0, jaccardScore));
    }

    public int getRanking() {
        return ranking;
    }

    public void setRanking(int ranking) {
        this.ranking = ranking;
    }
}
