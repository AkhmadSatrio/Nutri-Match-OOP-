package com.nutrimatch.model;

/**
 * Model representing an ingredient composition within a recipe (resep_bahan_relasi).
 * Links a recipe to a specific ingredient, specifying gram weight, role (main vs spice),
 * and dynamic scaled weight for simulator calculations.
 */
public class KomposisiBahan {

    private int idRelasi;
    private String idResep;
    private String idBahan;
    private double takaranStandarGram;
    private boolean isBahanUtama;
    private String keteranganBumbu;
    private BahanMakanan bahan;
    private double takaranSkalaGram; // Scaled weight in dynamic recipe simulation

    public KomposisiBahan() {
    }

    /**
     * Parameterized constructor for KomposisiBahan.
     */
    public KomposisiBahan(int idRelasi, String idResep, String idBahan,
                          double takaranStandarGram, boolean isBahanUtama,
                          String keteranganBumbu) {
        this.idRelasi = idRelasi;
        this.idResep = idResep;
        this.idBahan = idBahan;
        this.takaranStandarGram = Math.max(0, takaranStandarGram);
        this.takaranSkalaGram = this.takaranStandarGram;
        this.isBahanUtama = isBahanUtama;
        this.keteranganBumbu = keteranganBumbu != null ? keteranganBumbu : "-";
    }

    public int getIdRelasi() {
        return idRelasi;
    }

    public void setIdRelasi(int idRelasi) {
        this.idRelasi = idRelasi;
    }

    public String getIdResep() {
        return idResep;
    }

    public void setIdResep(String idResep) {
        this.idResep = idResep;
    }

    public String getIdBahan() {
        return idBahan;
    }

    public void setIdBahan(String idBahan) {
        this.idBahan = idBahan;
    }

    public double getTakaranStandarGram() {
        return takaranStandarGram;
    }

    public void setTakaranStandarGram(double takaranStandarGram) {
        this.takaranStandarGram = Math.max(0, takaranStandarGram);
    }

    public boolean isBahanUtama() {
        return isBahanUtama;
    }

    public void setBahanUtama(boolean bahanUtama) {
        isBahanUtama = bahanUtama;
    }

    public String getKeteranganBumbu() {
        return keteranganBumbu;
    }

    public void setKeteranganBumbu(String keteranganBumbu) {
        this.keteranganBumbu = keteranganBumbu;
    }

    public BahanMakanan getBahan() {
        return bahan;
    }

    public void setBahan(BahanMakanan bahan) {
        this.bahan = bahan;
    }

    public double getTakaranSkalaGram() {
        return takaranSkalaGram;
    }

    public void setTakaranSkalaGram(double takaranSkalaGram) {
        this.takaranSkalaGram = Math.max(0, takaranSkalaGram);
    }

    @Override
    public String toString() {
        String nama = (bahan != null) ? bahan.getNama() : idBahan;
        return String.format("%s: %.1f g (%s)", nama, takaranSkalaGram, keteranganBumbu);
    }
}
