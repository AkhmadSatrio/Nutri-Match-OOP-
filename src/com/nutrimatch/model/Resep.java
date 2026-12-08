package com.nutrimatch.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Model representing a recipe entity (tabel resep) associated with a prepared dish.
 * Contains default cooking methods, oil absorption factor, vitamin retention factor,
 * and step-by-step cooking instructions.
 */
public class Resep {

    private String idResep;
    private String idMenu;
    private String metodeMasakDefault;
    private double faktorSerapanMinyak;
    private double faktorDegradasiVit;
    private String langkahPembuatan;
    private List<KomposisiBahan> daftarKomposisi;

    public Resep() {
        this.daftarKomposisi = new ArrayList<>();
    }

    /**
     * Parameterized constructor for Resep.
     */
    public Resep(String idResep, String idMenu, String metodeMasakDefault,
                 double faktorSerapanMinyak, double faktorDegradasiVit,
                 String langkahPembuatan) {
        this.idResep = idResep;
        this.idMenu = idMenu;
        this.metodeMasakDefault = metodeMasakDefault;
        this.faktorSerapanMinyak = Math.max(0.5, faktorSerapanMinyak);
        this.faktorDegradasiVit = Math.max(0.0, Math.min(1.0, faktorDegradasiVit));
        this.langkahPembuatan = langkahPembuatan;
        this.daftarKomposisi = new ArrayList<>();
    }

    public void tambahKomposisi(KomposisiBahan item) {
        if (item != null) {
            this.daftarKomposisi.add(item);
        }
    }

    /**
     * Retrieves the primary/main ingredient of the recipe (is_bahan_utama = true).
     *
     * @return KomposisiBahan marked as main, or first ingredient as fallback
     */
    public KomposisiBahan getBahanUtama() {
        for (KomposisiBahan kb : daftarKomposisi) {
            if (kb.isBahanUtama()) {
                return kb;
            }
        }
        return daftarKomposisi.isEmpty() ? null : daftarKomposisi.get(0);
    }

    /**
     * Retrieves all complementary/secondary ingredients.
     *
     * @return List of non-primary ingredients
     */
    public List<KomposisiBahan> getBahanPendamping() {
        List<KomposisiBahan> list = new ArrayList<>();
        for (KomposisiBahan kb : daftarKomposisi) {
            if (!kb.isBahanUtama()) {
                list.add(kb);
            }
        }
        return list;
    }

    public String getIdResep() {
        return idResep;
    }

    public void setIdResep(String idResep) {
        this.idResep = idResep;
    }

    public String getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(String idMenu) {
        this.idMenu = idMenu;
    }

    public String getMetodeMasakDefault() {
        return metodeMasakDefault;
    }

    public void setMetodeMasakDefault(String metodeMasakDefault) {
        this.metodeMasakDefault = metodeMasakDefault;
    }

    public double getFaktorSerapanMinyak() {
        return faktorSerapanMinyak;
    }

    public void setFaktorSerapanMinyak(double faktorSerapanMinyak) {
        this.faktorSerapanMinyak = Math.max(0.5, faktorSerapanMinyak);
    }

    public double getFaktorDegradasiVit() {
        return faktorDegradasiVit;
    }

    public void setFaktorDegradasiVit(double faktorDegradasiVit) {
        this.faktorDegradasiVit = Math.max(0.0, Math.min(1.0, faktorDegradasiVit));
    }

    public String getLangkahPembuatan() {
        return langkahPembuatan;
    }

    public void setLangkahPembuatan(String langkahPembuatan) {
        this.langkahPembuatan = langkahPembuatan;
    }

    public List<KomposisiBahan> getDaftarKomposisi() {
        return daftarKomposisi;
    }

    public void setDaftarKomposisi(List<KomposisiBahan> daftarKomposisi) {
        this.daftarKomposisi = daftarKomposisi != null ? daftarKomposisi : new ArrayList<>();
    }
}
