package com.nutrimatch.model;

/**
 * Model representing a Simple Additive Weighting (SAW) decision criterion.
 * Encapsulates the criterion code/name, attribute type (Benefit vs Cost),
 * priority ranking (1 to 5), and dynamic ROC calculated weight (Wj).
 */
public class KriteriaSAW {

    private String kode; // e.g. "C1", "C2"
    private String nama; // e.g. "Jaccard", "Protein", "Natrium"
    private boolean isBenefit; // true = Benefit, false = Cost
    private double bobot; // Dynamic ROC weight (Wj)
    private int prioritas; // Rank priority (1 = highest)

    public KriteriaSAW() {
    }

    /**
     * Parameterized constructor for KriteriaSAW.
     *
     * @param kode      Criterion code
     * @param nama      Criterion name
     * @param isBenefit True if higher value is preferred (Benefit), false if lower (Cost)
     * @param bobot     Dynamic ROC weight Wj
     * @param prioritas Priority ranking (1 to K)
     */
    public KriteriaSAW(String kode, String nama, boolean isBenefit, double bobot, int prioritas) {
        this.kode = kode;
        this.nama = nama;
        this.isBenefit = isBenefit;
        this.bobot = bobot;
        this.prioritas = prioritas;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public boolean isBenefit() {
        return isBenefit;
    }

    public void setBenefit(boolean benefit) {
        isBenefit = benefit;
    }

    public double getBobot() {
        return bobot;
    }

    public void setBobot(double bobot) {
        this.bobot = bobot;
    }

    public int getPrioritas() {
        return prioritas;
    }

    public void setPrioritas(int prioritas) {
        this.prioritas = prioritas;
    }

    @Override
    public String toString() {
        return String.format("P%d: %s (%s, W=%.4f)", prioritas, nama, (isBenefit ? "Benefit" : "Cost"), bobot);
    }
}
