package com.nutrimatch.service;

/**
 * Interface defining the contract for domain entities evaluated and ranked
 * by the generic Simple Additive Weighting (SAW) Engine.
 * Implemented by BahanMakanan (Step 1) and MenuMakanan (Step 2).
 */
public interface ISawRankable {

    /**
     * Returns the unique identifier of the entity (e.g. "BM01", "MJ01").
     *
     * @return String ID
     */
    String getId();

    /**
     * Returns the human-readable display name of the entity.
     *
     * @return Display name
     */
    String getDisplayName();

    /**
     * Retrieves the numerical value of a specified decision criterion for SAW normalization.
     *
     * @param field Name or key of the criterion
     * @return Numeric value of the specified criterion
     */
    double getNilaiKriteria(String field);

    /**
     * Assigns the final normalized and weighted SAW composite score to this entity.
     *
     * @param score Computed SAW score Vi
     */
    void setSawScore(double score);

    /**
     * Retrieves the computed SAW composite score.
     *
     * @return SAW score Vi
     */
    double getSawScore();

    /**
     * Sets the final ranking position (#1, #2, ...).
     *
     * @param ranking Rank position
     */
    void setRanking(int ranking);

    /**
     * Retrieves the final ranking position.
     *
     * @return Rank position
     */
    int getRanking();
}
