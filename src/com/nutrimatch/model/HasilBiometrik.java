package com.nutrimatch.model;

/**
 * Model encapsulating Output 1 of the SPK system:
 * Ideal Body Weight (Broca), BMI (IMT), Nutritional Status,
 * Daily Calorie Target (Mifflin-St Jeor with clinical adjustment),
 * Daily Hydration (30 ml * BB), Macronutrient Targets, and 6 Micronutrient Targets.
 */
public class HasilBiometrik {

    // Anthropometry & Energy
    private double bbi; // Ideal Body Weight (kg) via Broca
    private double bmi; // Body Mass Index (IMT) kg/m^2
    private String statusGizi; // "Kurus", "Normal", "Kelebihan BB", "Obesitas"
    private double bmr; // Basal Metabolic Rate (Mifflin-St Jeor)
    private double tdee; // Total Daily Energy Expenditure (BMR * PAL)
    private double targetKaloriHarian; // Clinically adjusted daily calorie goal (kkal)
    private double kebutuhanCairanMl; // 30 ml * BB

    // Macronutrients
    private double targetKarbohidratGram;
    private double targetProteinGram;
    private double targetLemakGram;
    private double batasNatriumMg;
    private double batasKolesterolMg;

    // 6 Micronutrients
    private double targetVitaminAMcg;
    private double targetVitaminBMg;
    private double targetVitaminCMg;
    private double targetKalsiumMg;
    private double targetFosforMg;
    private double targetZatBesiMg;

    public HasilBiometrik() {
    }

    /**
     * Parameterized constructor for complete biometric output representation.
     */
    public HasilBiometrik(double bbi, double bmi, String statusGizi, double bmr,
                          double tdee, double targetKaloriHarian, double kebutuhanCairanMl,
                          double targetKarbohidratGram, double targetProteinGram,
                          double targetLemakGram, double batasNatriumMg,
                          double batasKolesterolMg, double targetVitaminAMcg,
                          double targetVitaminBMg, double targetVitaminCMg,
                          double targetKalsiumMg, double targetFosforMg,
                          double targetZatBesiMg) {
        this.bbi = bbi;
        this.bmi = bmi;
        this.statusGizi = statusGizi;
        this.bmr = bmr;
        this.tdee = tdee;
        this.targetKaloriHarian = targetKaloriHarian;
        this.kebutuhanCairanMl = kebutuhanCairanMl;
        this.targetKarbohidratGram = targetKarbohidratGram;
        this.targetProteinGram = targetProteinGram;
        this.targetLemakGram = targetLemakGram;
        this.batasNatriumMg = batasNatriumMg;
        this.batasKolesterolMg = batasKolesterolMg;
        this.targetVitaminAMcg = targetVitaminAMcg;
        this.targetVitaminBMg = targetVitaminBMg;
        this.targetVitaminCMg = targetVitaminCMg;
        this.targetKalsiumMg = targetKalsiumMg;
        this.targetFosforMg = targetFosforMg;
        this.targetZatBesiMg = targetZatBesiMg;
    }

    public double getBbi() {
        return bbi;
    }

    public void setBbi(double bbi) {
        this.bbi = bbi;
    }

    public double getBmi() {
        return bmi;
    }

    public void setBmi(double bmi) {
        this.bmi = bmi;
    }

    public String getStatusGizi() {
        return statusGizi;
    }

    public void setStatusGizi(String statusGizi) {
        this.statusGizi = statusGizi;
    }

    public double getBmr() {
        return bmr;
    }

    public void setBmr(double bmr) {
        this.bmr = bmr;
    }

    public double getTdee() {
        return tdee;
    }

    public void setTdee(double tdee) {
        this.tdee = tdee;
    }

    public double getTargetKaloriHarian() {
        return targetKaloriHarian;
    }

    public void setTargetKaloriHarian(double targetKaloriHarian) {
        this.targetKaloriHarian = targetKaloriHarian;
    }

    public double getKebutuhanCairanMl() {
        return kebutuhanCairanMl;
    }

    public void setKebutuhanCairanMl(double kebutuhanCairanMl) {
        this.kebutuhanCairanMl = kebutuhanCairanMl;
    }

    public double getTargetKarbohidratGram() {
        return targetKarbohidratGram;
    }

    public void setTargetKarbohidratGram(double targetKarbohidratGram) {
        this.targetKarbohidratGram = targetKarbohidratGram;
    }

    public double getTargetProteinGram() {
        return targetProteinGram;
    }

    public void setTargetProteinGram(double targetProteinGram) {
        this.targetProteinGram = targetProteinGram;
    }

    public double getTargetLemakGram() {
        return targetLemakGram;
    }

    public void setTargetLemakGram(double targetLemakGram) {
        this.targetLemakGram = targetLemakGram;
    }

    public double getBatasNatriumMg() {
        return batasNatriumMg;
    }

    public void setBatasNatriumMg(double batasNatriumMg) {
        this.batasNatriumMg = batasNatriumMg;
    }

    public double getBatasKolesterolMg() {
        return batasKolesterolMg;
    }

    public void setBatasKolesterolMg(double batasKolesterolMg) {
        this.batasKolesterolMg = batasKolesterolMg;
    }

    public double getTargetVitaminAMcg() {
        return targetVitaminAMcg;
    }

    public void setTargetVitaminAMcg(double targetVitaminAMcg) {
        this.targetVitaminAMcg = targetVitaminAMcg;
    }

    public double getTargetVitaminBMg() {
        return targetVitaminBMg;
    }

    public void setTargetVitaminBMg(double targetVitaminBMg) {
        this.targetVitaminBMg = targetVitaminBMg;
    }

    public double getTargetVitaminCMg() {
        return targetVitaminCMg;
    }

    public void setTargetVitaminCMg(double targetVitaminCMg) {
        this.targetVitaminCMg = targetVitaminCMg;
    }

    public double getKalsiumMg() {
        return targetKalsiumMg;
    }

    public void setKalsiumMg(double targetKalsiumMg) {
        this.targetKalsiumMg = targetKalsiumMg;
    }

    public double getFosforMg() {
        return targetFosforMg;
    }

    public void setFosforMg(double targetFosforMg) {
        this.targetFosforMg = targetFosforMg;
    }

    public double getZatBesiMg() {
        return targetZatBesiMg;
    }

    public void setZatBesiMg(double targetZatBesiMg) {
        this.targetZatBesiMg = targetZatBesiMg;
    }
}
