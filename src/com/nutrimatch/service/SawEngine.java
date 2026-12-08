package com.nutrimatch.service;

import com.nutrimatch.model.KriteriaSAW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generic Simple Additive Weighting (SAW) ranking engine.
 * Demonstrates Java Generics (<T extends ISawRankable>) to process both raw ingredients
 * (BahanMakanan - Output 2) and prepared dishes (MenuMakanan - Output 3) with zero code duplication.
 *
 * Mathematical formulation:
 * - Benefit normalization: r_ij = x_ij / max(x_j)
 * - Cost normalization:    r_ij = min(x_j) / max(x_ij, epsilon)
 * - Composite score:       V_i  = sum_{j=1}^{m} (W_j * r_ij)
 *
 * @param <T> Entity type implementing ISawRankable
 */
public class SawEngine<T extends ISawRankable> {

    private static final double EPSILON = 0.01; // Protection value against division by zero

    /**
     * Evaluates, normalizes, scores, and ranks a list of candidate items using dynamic SAW.
     * Items are sorted in descending order of final composite score (Vi).
     *
     * @param items        List of candidates (BahanMakanan or MenuMakanan)
     * @param kriteriaList Decision criteria with dynamic ROC weights
     * @return Ranked list sorted from highest (#1) to lowest score
     */
    public List<T> rank(List<T> items, List<KriteriaSAW> kriteriaList) {
        if (items == null || items.isEmpty()) {
            return new ArrayList<>();
        }
        if (kriteriaList == null || kriteriaList.isEmpty()) {
            return new ArrayList<>(items);
        }

        // 1. Determine Max and Min values for each criterion across all candidate items
        Map<String, Double> maxMap = new HashMap<>();
        Map<String, Double> minMap = new HashMap<>();

        for (KriteriaSAW k : kriteriaList) {
            String field = k.getNama();
            double maxVal = Double.NEGATIVE_INFINITY;
            double minVal = Double.POSITIVE_INFINITY;

            for (T item : items) {
                double val = item.getNilaiKriteria(field);
                if (val > maxVal) maxVal = val;
                if (val < minVal) minVal = val;
            }

            // Ensure non-infinite fallbacks
            if (Double.isInfinite(maxVal)) maxVal = 1.0;
            if (Double.isInfinite(minVal)) minVal = 0.0;

            maxMap.put(field, maxVal);
            minMap.put(field, minVal);
        }

        // 2. Perform matrix normalization and weighted summation (V_i = sum(W_j * r_ij))
        for (T item : items) {
            double totalScore = 0.0;

            for (KriteriaSAW k : kriteriaList) {
                String field = k.getNama();
                double x_ij = item.getNilaiKriteria(field);
                double w_j = k.getBobot();
                double r_ij;

                if (k.isBenefit()) {
                    // Benefit attribute: higher is better
                    double max_j = maxMap.get(field);
                    r_ij = (max_j > 0.0) ? (x_ij / max_j) : 0.0;
                } else {
                    // Cost attribute: lower is better (protected against zero division)
                    double min_j = minMap.get(field);
                    double safeDivisor = Math.max(x_ij, EPSILON);
                    r_ij = Math.max(min_j, EPSILON) / safeDivisor;
                }

                // Bound normalized score between 0.0 and 1.0
                r_ij = Math.max(0.0, Math.min(1.0, r_ij));
                totalScore += w_j * r_ij;
            }

            item.setSawScore(totalScore);
        }

        // 3. Sort items descending by composite score (V_i)
        List<T> rankedList = new ArrayList<>(items);
        Collections.sort(rankedList, (a, b) -> Double.compare(b.getSawScore(), a.getSawScore()));

        // 4. Assign 1-based sequential rank indexes (#1, #2, ...)
        for (int i = 0; i < rankedList.size(); i++) {
            rankedList.get(i).setRanking(i + 1);
        }

        return rankedList;
    }
}
