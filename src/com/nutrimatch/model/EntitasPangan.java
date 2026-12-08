package com.nutrimatch.model;

/**
 * Abstract superclass representing general food and nutritional entities.
 * Encapsulates core macronutrient, micronutrient, and visual attributes shared
 * by raw ingredients (BahanMakanan) and prepared dishes (MenuMakanan).
 */
public abstract class EntitasPangan {

    protected String id;
    protected String nama;
    protected double kalori;
    protected double karbohidrat;
    protected double protein;
    protected double lemak;
    protected double natrium;
    protected double kolesterol;
    protected String fotoUrl;

    /**
     * Default constructor.
     */
    public EntitasPangan() {
    }

    /**
     * Parameterized constructor for shared food entity attributes.
     *
     * @param id          Unique entity ID
     * @param nama        Entity name
     * @param kalori      Calories (kcal)
     * @param karbohidrat Carbohydrates (g)
     * @param protein     Protein (g)
     * @param lemak       Fat (g)
     * @param natrium     Sodium (mg)
     * @param kolesterol  Cholesterol (mg)
     * @param fotoUrl     Relative path to image asset
     */
    public EntitasPangan(String id, String nama, double kalori, double karbohidrat,
                         double protein, double lemak, double natrium,
                         double kolesterol, String fotoUrl) {
        this.id = id;
        this.nama = nama;
        this.kalori = Math.max(0, kalori);
        this.karbohidrat = Math.max(0, karbohidrat);
        this.protein = Math.max(0, protein);
        this.lemak = Math.max(0, lemak);
        this.natrium = Math.max(0, natrium);
        this.kolesterol = Math.max(0, kolesterol);
        this.fotoUrl = fotoUrl;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public double getKalori() {
        return kalori;
    }

    public void setKalori(double kalori) {
        this.kalori = Math.max(0, kalori);
    }

    public double getKarbohidrat() {
        return karbohidrat;
    }

    public void setKarbohidrat(double karbohidrat) {
        this.karbohidrat = Math.max(0, karbohidrat);
    }

    public double getProtein() {
        return protein;
    }

    public void setProtein(double protein) {
        this.protein = Math.max(0, protein);
    }

    public double getLemak() {
        return lemak;
    }

    public void setLemak(double lemak) {
        this.lemak = Math.max(0, lemak);
    }

    public double getNatrium() {
        return natrium;
    }

    public void setNatrium(double natrium) {
        this.natrium = Math.max(0, natrium);
    }

    public double getKolesterol() {
        return kolesterol;
    }

    public void setKolesterol(double kolesterol) {
        this.kolesterol = Math.max(0, kolesterol);
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%.1f kkal, P:%.1fg, K:%.1fg, L:%.1fg)",
                id, nama, kalori, protein, karbohidrat, lemak);
    }
}
