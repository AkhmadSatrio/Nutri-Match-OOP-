package com.nutrimatch.service;

import com.nutrimatch.model.HasilSimulasiResep;
import com.nutrimatch.model.KomposisiBahan;
import com.nutrimatch.model.MenuMakanan;
import com.nutrimatch.model.Resep;
import com.nutrimatch.strategy.masak.CookingStrategyFactory;
import com.nutrimatch.strategy.masak.ICookingStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * Service orchestrating the Dynamic Recipe Scaler and Cooking Method Multiplier simulation.
 * Calculates linear proportional ingredient scaling when the primary ingredient gram weight changes,
 * and applies polymorphic ICookingStrategy behavior to compute final fat, oil calories,
 * vitamin retention, and clinical alerts in real-time.
 */
public class RecipeScalerService {

    /**
     * Simulates recipe nutrition outcomes based on primary ingredient gram adjustments
     * and cooking technique selection.
     *
     * @param menu                 Target MenuMakanan instance with populated Resep
     * @param gramBahanUtamaBaru   New desired gram weight for primary ingredient
     * @param metodeMasakDipilih   Selected cooking method (e.g. "Rebus/Kukus", "Goreng", "Tumis", "Panggang", "Mentah/Segar")
     * @return Populated HasilSimulasiResep entity
     */
    public HasilSimulasiResep simulasikanResep(MenuMakanan menu, double gramBahanUtamaBaru, String metodeMasakDipilih) {
        if (menu == null || menu.getResep() == null) {
            return new HasilSimulasiResep();
        }

        Resep resep = menu.getResep();
        KomposisiBahan bahanUtama = resep.getBahanUtama();

        // 1. Determine baseline standard gram weight of main ingredient
        double gramStandar = (bahanUtama != null && bahanUtama.getTakaranStandarGram() > 0)
                ? bahanUtama.getTakaranStandarGram()
                : 100.0;

        // Ensure safe positive value
        double gramBaru = Math.max(10.0, gramBahanUtamaBaru);

        // 2. Linear Scaling Ratio: Rasio = Gram_baru / Gram_standar
        double rasioSkala = gramBaru / gramStandar;

        // 3. Scale all constituent ingredients proportionally
        List<KomposisiBahan> daftarSkala = new ArrayList<>();
        double totalBeratSajiSkala = 0.0;

        if (resep.getDaftarKomposisi() != null) {
            for (KomposisiBahan kb : resep.getDaftarKomposisi()) {
                double gramTerskala = kb.getTakaranStandarGram() * rasioSkala;

                KomposisiBahan salinan = new KomposisiBahan(
                        kb.getIdRelasi(),
                        kb.getIdResep(),
                        kb.getIdBahan(),
                        kb.getTakaranStandarGram(),
                        kb.isBahanUtama(),
                        kb.getKeteranganBumbu()
                );
                salinan.setBahan(kb.getBahan());
                salinan.setTakaranSkalaGram(gramTerskala);

                daftarSkala.add(salinan);
                totalBeratSajiSkala += gramTerskala;
            }
        }

        // If recipe total serving weight is defined, scale it as well
        double beratSajiAkhir = (menu.getServingWeightGram() > 0)
                ? (menu.getServingWeightGram() * rasioSkala)
                : totalBeratSajiSkala;

        // 4. Baseline scaled macronutrients
        double kaloriDasar = menu.getKalori() * rasioSkala;
        double karboDasar = menu.getKarbohidrat() * rasioSkala;
        double proteinDasar = menu.getProtein() * rasioSkala;
        double lemakDasar = menu.getLemak() * rasioSkala;

        // 5. Apply Polymorphic ICookingStrategy (Cooking Multiplier)
        ICookingStrategy strategy = CookingStrategyFactory.createStrategy(metodeMasakDipilih);
        double faktorMinyakDefault = resep.getFaktorSerapanMinyak();

        // Final Fat: Lemak_akhir = Lemak_dasar * Rasio * (FaktorMinyak_aktif / FaktorMinyak_default)
        double lemakAkhir = strategy.hitungLemakAkhir(menu.getLemak(), rasioSkala, faktorMinyakDefault);

        // Extra Fat from oil absorption: DeltaLemak = max(0, Lemak_akhir - (Lemak_dasar * Rasio))
        double lemakDasarTerskala = lemakDasar;
        double deltaLemak = Math.max(0.0, lemakAkhir - lemakDasarTerskala);

        // Extra Calories: Kalori_tambahan = max(0, DeltaLemak * 9 kkal)
        double tambahanKaloriMinyak = strategy.hitungTambahanKaloriMinyak(deltaLemak);
        double kaloriAkhir = kaloriDasar + tambahanKaloriMinyak;

        // Vitamin C retention percentage
        double retensiVitaminCPersen = strategy.getFaktorRetensiVitaminC() * 100.0;

        // Clinical safety warning (e.g. for Goreng)
        String peringatanKlinis = strategy.getPeringatanKlinis();

        return new HasilSimulasiResep(
                gramBaru,
                rasioSkala,
                strategy.getNamaMetode(),
                beratSajiAkhir,
                kaloriAkhir,
                karboDasar,
                proteinDasar,
                lemakAkhir,
                tambahanKaloriMinyak,
                retensiVitaminCPersen,
                peringatanKlinis,
                daftarSkala
        );
    }
}
