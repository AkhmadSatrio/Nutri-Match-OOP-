package com.nutrimatch.service;

import com.nutrimatch.model.KriteriaSAW;

import java.util.List;

/**
 * Computational engine for Dynamic Rank Order Centroid (ROC) weighting.
 * Formula:
 * W_k = (1 / m) * sum_{i=k}^{m} (1 / i)
 * where m is the total number of decision criteria, and k is the priority rank (1 <= k <= m).
 */
public class DynamicRocEngine {

    /**
     * Calculates ROC weights for m criteria and returns an array of size m,
     * where index 0 is priority 1, index 1 is priority 2, etc.
     *
     * @param m Total number of criteria
     * @return Array of normalized weights summing to 1.0
     */
    public double[] hitungBobot(int m) {
        if (m <= 0) {
            return new double[0];
        }
        double[] bobot = new double[m];
        for (int k = 1; k <= m; k++) {
            double sum = 0.0;
            for (int i = k; i <= m; i++) {
                sum += 1.0 / i;
            }
            bobot[k - 1] = sum / m;
        }
        return bobot;
    }

    /**
     * Assigns dynamically computed ROC weights into a list of KriteriaSAW.
     * Preserves list ordering as priority ranking (index 0 = priority 1).
     *
     * @param kriteriaList List of criteria to be weighted
     */
    public void assignBobot(List<KriteriaSAW> kriteriaList) {
        if (kriteriaList == null || kriteriaList.isEmpty()) {
            return;
        }
        int m = kriteriaList.size();
        double[] bobot = hitungBobot(m);
        for (int i = 0; i < m; i++) {
            KriteriaSAW k = kriteriaList.get(i);
            k.setPrioritas(i + 1);
            k.setBobot(bobot[i]);
        }
    }
}
