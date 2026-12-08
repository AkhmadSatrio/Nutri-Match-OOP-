package com.nutrimatch.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Model encapsulating the output of the Dynamic Recipe Scaler and Cooking Multiplier.
 * Stores scaled weights of ingredients, final dish nutrition, added fat/calories from cooking oil,
 * vitamin retention percentage, and clinical warnings.
 */
public class HasilSimulasiResep {

    private double gramasiBahanUtama;
    private double rasioSkala;
    private String metodeMasakAktif;
    private double beratSajiAkhir;
    private double kaloriAkhir;
    private double karbohidratAkhir;
    private double proteinAkhir;
    private double lemakAkhir;
    private double tambahanKaloriMinyak;
    private double retensiVitaminCPersen;
    private String peringatanKlinis;
    private List<KomposisiBahan> daftarKomposisiSkala;

    public HasilSimulasiResep() {
        this.daftarKomposisiSkala = new ArrayList<>();
    }

    /**
     * Parameterized constructor for simulated recipe nutrition outcome.
     */
    public HasilSimulasiResep(double gramasiBahanUtama, double rasioSkala,
                              String metodeMasakAktif, double beratSajiAkhir,
                              double kaloriAkhir, double karbohidratAkhir,
                              double proteinAkhir, double lemakAkhir,
                              double tambahanKaloriMinyak,
                              double retensiVitaminCPersen,
                              String peringatanKlinis,
                              List<KomposisiBahan> daftarKomposisiSkala) {
        this.gramasiBahanUtama = gramasiBahanUtama;
        this.rasioSkala = rasioSkala;
        this.metodeMasakAktif = metodeMasakAktif;
        this.beratSajiAkhir = beratSajiAkhir;
        this.kaloriAkhir = kaloriAkhir;
        this.karbohidratAkhir = karbohidratAkhir;
        this.proteinAkhir = proteinAkhir;
        this.lemakAkhir = lemakAkhir;
        this.tambahanKaloriMinyak = tambahanKaloriMinyak;
        this.retensiVitaminCPersen = retensiVitaminCPersen;
        this.peringatanKlinis = peringatanKlinis;
        this.daftarKomposisiSkala = daftarKomposisiSkala != null ? daftarKomposisiSkala : new ArrayList<>();
    }

    public double getGramasiBahanUtama() {
        return gramasiBahanUtama;
    }

    public void setGramasiBahanUtama(double gramasiBahanUtama) {
        this.gramasiBahanUtama = gramasiBahanUtama;
    }

    public double getRasioSkala() {
        return rasioSkala;
    }

    public void setRasioSkala(double rasioSkala) {
        this.rasioSkala = rasioSkala;
    }

    public String getMetodeMasakAktif() {
        return metodeMasakAktif;
    }

    public void setMetodeMasakAktif(String metodeMasakAktif) {
        this.metodeMasakAktif = metodeMasakAktif;
    }

    public double getBeratSajiAkhir() {
        return beratSajiAkhir;
    }

    public void setBeratSajiAkhir(double beratSajiAkhir) {
        this.beratSajiAkhir = beratSajiAkhir;
    }

    public double getKaloriAkhir() {
        return kaloriAkhir;
    }

    public void setKaloriAkhir(double kaloriAkhir) {
        this.kaloriAkhir = kaloriAkhir;
    }

    public double getKarbohidratAkhir() {
        return karbohidratAkhir;
    }

    public void setKarbohidratAkhir(double karbohidratAkhir) {
        this.karbohidratAkhir = karbohidratAkhir;
    }

    public double getProteinAkhir() {
        return proteinAkhir;
    }

    public void setProteinAkhir(double proteinAkhir) {
        this.proteinAkhir = proteinAkhir;
    }

    public double getLemakAkhir() {
        return lemakAkhir;
    }

    public void setLemakAkhir(double lemakAkhir) {
        this.lemakAkhir = lemakAkhir;
    }

    public double getTambahanKaloriMinyak() {
        return tambahanKaloriMinyak;
    }

    public void setTambahanKaloriMinyak(double tambahanKaloriMinyak) {
        this.tambahanKaloriMinyak = tambahanKaloriMinyak;
    }

    public double getRetensiVitaminCPersen() {
        return retensiVitaminCPersen;
    }

    public void setRetensiVitaminCPersen(double retensiVitaminCPersen) {
        this.retensiVitaminCPersen = retensiVitaminCPersen;
    }

    public String getPeringatanKlinis() {
        return peringatanKlinis;
    }

    public void setPeringatanKlinis(String peringatanKlinis) {
        this.peringatanKlinis = peringatanKlinis;
    }

    public List<KomposisiBahan> getDaftarKomposisiSkala() {
        return daftarKomposisiSkala;
    }

    public void setDaftarKomposisiSkala(List<KomposisiBahan> daftarKomposisiSkala) {
        this.daftarKomposisiSkala = daftarKomposisiSkala;
    }
}
