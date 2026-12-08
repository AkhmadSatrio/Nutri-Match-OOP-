package com.nutrimatch.model;

import com.nutrimatch.exception.InvalidBiometricException;
import com.nutrimatch.strategy.klinis.ProfilKlinis;

/**
 * Model encapsulating user personal and biometric inputs.
 * Implements strict Encapsulation with Fail-Fast invariant validation
 * for Age (5-110), Body Weight (15-300 kg), and Height (80-250 cm).
 */
public class ProfilPengguna {

    private int usia;
    private String jenisKelamin; // "Laki-laki" or "Perempuan"
    private double beratBadan; // kg
    private double tinggiBadan; // cm
    private ProfilKlinis profilKlinis;

    public ProfilPengguna() {
    }

    /**
     * Parameterized constructor validating input biometric ranges.
     *
     * @param usia         Age in years (5 - 110)
     * @param jenisKelamin Gender ("Laki-laki" or "Perempuan")
     * @param beratBadan   Body weight in kg (15 - 300)
     * @param tinggiBadan  Height in cm (80 - 250)
     * @param profilKlinis Clinical condition strategy instance
     * @throws InvalidBiometricException if any biometric parameter is out of range
     */
    public ProfilPengguna(int usia, String jenisKelamin, double beratBadan,
                          double tinggiBadan, ProfilKlinis profilKlinis)
            throws InvalidBiometricException {
        valiasiBiometrik(usia, beratBadan, tinggiBadan, jenisKelamin);
        this.usia = usia;
        this.jenisKelamin = jenisKelamin;
        this.beratBadan = beratBadan;
        this.tinggiBadan = tinggiBadan;
        this.profilKlinis = profilKlinis;
    }

    /**
     * Validates biometric invariants according to medical boundaries.
     */
    public static void valiasiBiometrik(int usia, double bb, double tb, String gender)
            throws InvalidBiometricException {
        if (usia < 5 || usia > 110) {
            throw new InvalidBiometricException("Usia harus berada dalam rentang wajar (5 - 110 tahun). Nilai input: " + usia);
        }
        if (bb < 15.0 || bb > 300.0) {
            throw new InvalidBiometricException("Berat badan harus berada dalam rentang wajar (15.0 - 300.0 kg). Nilai input: " + bb);
        }
        if (tb < 80.0 || tb > 250.0) {
            throw new InvalidBiometricException("Tinggi badan harus berada dalam rentang wajar (80.0 - 250.0 cm). Nilai input: " + tb);
        }
        if (gender == null || (!gender.equalsIgnoreCase("Laki-laki") && !gender.equalsIgnoreCase("Perempuan"))) {
            throw new InvalidBiometricException("Jenis kelamin harus dipilih: 'Laki-laki' atau 'Perempuan'.");
        }
    }

    public int getUsia() {
        return usia;
    }

    public void setUsia(int usia) throws InvalidBiometricException {
        if (usia < 5 || usia > 110) {
            throw new InvalidBiometricException("Usia harus antara 5 dan 110 tahun.");
        }
        this.usia = usia;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) throws InvalidBiometricException {
        if (jenisKelamin == null || (!jenisKelamin.equalsIgnoreCase("Laki-laki") && !jenisKelamin.equalsIgnoreCase("Perempuan"))) {
            throw new InvalidBiometricException("Jenis kelamin harus 'Laki-laki' atau 'Perempuan'.");
        }
        this.jenisKelamin = jenisKelamin;
    }

    public double getBeratBadan() {
        return beratBadan;
    }

    public void setBeratBadan(double beratBadan) throws InvalidBiometricException {
        if (beratBadan < 15.0 || beratBadan > 300.0) {
            throw new InvalidBiometricException("Berat badan harus antara 15.0 dan 300.0 kg.");
        }
        this.beratBadan = beratBadan;
    }

    public double getTinggiBadan() {
        return tinggiBadan;
    }

    public void setTinggiBadan(double tinggiBadan) throws InvalidBiometricException {
        if (tinggiBadan < 80.0 || tinggiBadan > 250.0) {
            throw new InvalidBiometricException("Tinggi badan harus antara 80.0 dan 250.0 cm.");
        }
        this.tinggiBadan = tinggiBadan;
    }

    public ProfilKlinis getProfilKlinis() {
        return profilKlinis;
    }

    public void setProfilKlinis(ProfilKlinis profilKlinis) {
        this.profilKlinis = profilKlinis;
    }

    @Override
    public String toString() {
        return String.format("%s, %d thn, BB: %.1f kg, TB: %.1f cm (%s)",
                jenisKelamin, usia, beratBadan, tinggiBadan,
                (profilKlinis != null ? profilKlinis.getNamaKondisi() : "Normal"));
    }
}
