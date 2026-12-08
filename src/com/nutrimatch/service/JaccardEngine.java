package com.nutrimatch.service;

import com.nutrimatch.model.KomposisiBahan;
import com.nutrimatch.model.MenuMakanan;

import java.util.HashSet;
import java.util.Set;

/**
 * Computational engine for Jaccard Similarity coefficient matching.
 * Formula:
 * J(A, B) = |A cap B| / |A cup B|
 * where:
 * A = Set of ingredient IDs checked by the user in Step 2 (Output 2)
 * B = Set of constituent ingredient IDs in the dish's recipe (tabel resep_bahan_relasi)
 */
public class JaccardEngine {

    /**
     * Calculates Jaccard similarity coefficient between two sets of ingredient IDs.
     *
     * @param bahanPilihanUser Set of ingredient IDs chosen by user
     * @param bahanResep       Set of ingredient IDs in the recipe
     * @return Similarity score between 0.0 and 1.0
     */
    public double hitungJaccard(Set<String> bahanPilihanUser, Set<String> bahanResep) {
        if (bahanPilihanUser == null || bahanPilihanUser.isEmpty() ||
            bahanResep == null || bahanResep.isEmpty()) {
            return 0.0;
        }

        // Intersection (A cap B)
        Set<String> irisan = new HashSet<>(bahanPilihanUser);
        irisan.retainAll(bahanResep);

        // Union (A cup B)
        Set<String> gabungan = new HashSet<>(bahanPilihanUser);
        gabungan.addAll(bahanResep);

        if (gabungan.isEmpty()) {
            return 0.0;
        }

        return (double) irisan.size() / gabungan.size();
    }

    /**
     * Computes Jaccard similarity for a dish and updates its internal jaccardScore attribute.
     *
     * @param bahanPilihanUser Set of ingredient IDs chosen by user
     * @param menu             MenuMakanan dish instance
     * @return Computed Jaccard similarity score
     */
    public double hitungJaccardMenu(Set<String> bahanPilihanUser, MenuMakanan menu) {
        if (menu == null || menu.getResep() == null) {
            return 0.0;
        }

        Set<String> bahanResep = new HashSet<>();
        if (menu.getResep().getDaftarKomposisi() != null) {
            for (KomposisiBahan kb : menu.getResep().getDaftarKomposisi()) {
                if (kb.getIdBahan() != null) {
                    bahanResep.add(kb.getIdBahan().trim().toUpperCase());
                }
            }
        }

        // Normalize user IDs for case-insensitive matching
        Set<String> normalizedUser = new HashSet<>();
        if (bahanPilihanUser != null) {
            for (String id : bahanPilihanUser) {
                if (id != null) {
                    normalizedUser.add(id.trim().toUpperCase());
                }
            }
        }

        double score = hitungJaccard(normalizedUser, bahanResep);
        menu.setJaccardScore(score);
        return score;
    }
}
