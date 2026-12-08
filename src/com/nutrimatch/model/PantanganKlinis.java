package com.nutrimatch.model;

/**
 * Model representing a clinical food restriction / contraindication (tabel pantangan_klinis).
 * Used by Clinical Hard-Filtering to immediately eliminate forbidden ingredients
 * and provide clinical justification to the patient.
 */
public class PantanganKlinis {

    private int idPantangan;
    private int idKondisi;
    private String idBahan;
    private String namaBahan;
    private String alasanMedis;

    public PantanganKlinis() {
    }

    /**
     * Parameterized constructor for PantanganKlinis.
     */
    public PantanganKlinis(int idPantangan, int idKondisi, String idBahan,
                           String namaBahan, String alasanMedis) {
        this.idPantangan = idPantangan;
        this.idKondisi = idKondisi;
        this.idBahan = idBahan;
        this.namaBahan = namaBahan;
        this.alasanMedis = alasanMedis;
    }

    public int getIdPantangan() {
        return idPantangan;
    }

    public void setIdPantangan(int idPantangan) {
        this.idPantangan = idPantangan;
    }

    public int getIdKondisi() {
        return idKondisi;
    }

    public void setIdKondisi(int idKondisi) {
        this.idKondisi = idKondisi;
    }

    public String getIdBahan() {
        return idBahan;
    }

    public void setIdBahan(String idBahan) {
        this.idBahan = idBahan;
    }

    public String getNamaBahan() {
        return namaBahan;
    }

    public void setNamaBahan(String namaBahan) {
        this.namaBahan = namaBahan;
    }

    public String getAlasanMedis() {
        return alasanMedis;
    }

    public void setAlasanMedis(String alasanMedis) {
        this.alasanMedis = alasanMedis;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: %s", idBahan, namaBahan, alasanMedis);
    }
}
