package com.nutrimatch.strategy.klinis;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory Pattern implementation for ProfilKlinis instances.
 * Centralizes the creation of clinical strategies based on condition ID (1-6) or name,
 * decoupling caller classes (e.g. UI ToggleGroups) from concrete subclass constructors.
 */
public class ProfilKlinisFactory {

    /**
     * Creates a ProfilKlinis instance corresponding to the given database ID (1 - 6).
     *
     * @param idKondisi Clinical condition ID (1: Normal, 2: Diabetes, 3: Hipertensi, 4: Obesitas, 5: Anemia, 6: Autoimun)
     * @return Concrete ProfilKlinis subclass instance
     */
    public static ProfilKlinis createProfilKlinis(int idKondisi) {
        switch (idKondisi) {
            case 2:
                return new KondisiDiabetes();
            case 3:
                return new KondisiHipertensi();
            case 4:
                return new KondisiObesitas();
            case 5:
                return new KondisiAnemia();
            case 6:
                return new KondisiAutoimun();
            case 1:
            default:
                return new KondisiNormal();
        }
    }

    /**
     * Creates a ProfilKlinis instance based on condition name string.
     *
     * @param namaKondisi Name of clinical condition
     * @return Concrete ProfilKlinis subclass instance
     */
    public static ProfilKlinis createProfilKlinis(String namaKondisi) {
        if (namaKondisi == null) {
            return new KondisiNormal();
        }
        String clean = namaKondisi.trim().toLowerCase();
        if (clean.contains("diabet")) {
            return new KondisiDiabetes();
        } else if (clean.contains("hipertensi") || clean.contains("darah tinggi")) {
            return new KondisiHipertensi();
        } else if (clean.contains("obesi") || clean.contains("kolesterol")) {
            return new KondisiObesitas();
        } else if (clean.contains("anemia") || clean.contains("darah rendah")) {
            return new KondisiAnemia();
        } else if (clean.contains("autoimun")) {
            return new KondisiAutoimun();
        } else {
            return new KondisiNormal();
        }
    }

    /**
     * Returns a list containing one instance of each of the 6 clinical condition strategies.
     * Useful for UI option population.
     *
     * @return List of all 6 ProfilKlinis strategies
     */
    public static List<ProfilKlinis> getAllKondisi() {
        List<ProfilKlinis> list = new ArrayList<>();
        list.add(new KondisiNormal());
        list.add(new KondisiDiabetes());
        list.add(new KondisiHipertensi());
        list.add(new KondisiObesitas());
        list.add(new KondisiAnemia());
        list.add(new KondisiAutoimun());
        return list;
    }
}
