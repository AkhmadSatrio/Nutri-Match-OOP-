package com.nutrimatch.service;

import com.nutrimatch.model.BahanMakanan;

import java.util.ArrayList;
import java.util.List;

/**
 * Service generating clinical Nutrient Synergy Alerts and medical consumption recommendations.
 * Evaluates biochemical interactions such as Vitamin C boosting non-heme Iron absorption,
 * fat-soluble vitamins requiring healthy lipids, dietary fiber binding cholesterol, and mineral balance.
 */
public class SynergyAlertService {

    /**
     * Generates a list of biochemical synergy alerts for a given food ingredient.
     *
     * @param bahan BahanMakanan entity to analyze
     * @return List of synergy alert messages
     */
    public List<String> generateAlerts(BahanMakanan bahan) {
        List<String> alerts = new ArrayList<>();
        if (bahan == null) {
            return alerts;
        }

        String nama = bahan.getNama().toLowerCase();

        // 1. High Vitamin C Synergy (Ascorbic acid enhances non-heme iron absorption)
        if (bahan.getVitaminC() >= 30.0) {
            alerts.add("Sinergi Absorpsi Zat Besi (Fe): Kandungan Vitamin C yang tinggi (" +
                    String.format("%.1f", bahan.getVitaminC()) + " mg) pada bahan ini meningkatkan " +
                    "penyerapan zat besi non-heme hingga 3x lipat bila dikombinasikan dengan sayuran berdaun hijau atau polong-polongan.");
        }

        // 2. High Iron (Zat Besi) Synergy & Inhibitor Warning
        if (bahan.getZatBesi() >= 2.5) {
            alerts.add("Katalis Hemoglobin: Pangan kaya zat besi (" +
                    String.format("%.1f", bahan.getZatBesi()) + " mg Fe). Disarankan dikonsumsi bersama sumber " +
                    "Vitamin C dan hindari teh pekat/kopi dalam waktu 1 jam setelah makan karena polifenol & tanin dapat menghambat serapan zat besi.");
        }

        // 3. High Vitamin A / Beta-Carotene (Requires dietary fat matrix)
        if (bahan.getVitaminA() >= 300.0) {
            alerts.add("Sinergi Vitamin Larut Lemak (A/D/E/K): Vitamin A (" +
                    String.format("%.0f", bahan.getVitaminA()) + " mcg) membutuhkan sedikit medium lipid sehat " +
                    "(seperti minyak zaitun atau santan encer) agar bioavailabilitasnya di lumen usus meningkat maksimal.");
        }

        // 4. High Dietary Fiber (Cholesterol binding & glycemic stabilization)
        if (bahan.getSerat() >= 3.0) {
            alerts.add("Sinergi Kontrol Lipid & Glikemik: Serat pangan tinggi (" +
                    String.format("%.1f", bahan.getSerat()) + " g) memperlambat pengosongan lambung, " +
                    "mencegah lonjakan insulin pasca-makan, serta mengikat asam empedu untuk menurunkan kolesterol darah.");
        }

        // 5. High Calcium & Phosphorus balance
        if (bahan.getKalsium() >= 100.0) {
            alerts.add("Sinergi Mineral Tulang: Kalsium (" +
                    String.format("%.0f", bahan.getKalsium()) + " mg) dan Fosfor bekerja secara sinergis untuk " +
                    "mineralisasi tulang. Cukupi paparan sinar matahari pagi sebagai aktivator sintesis Vitamin D.");
        }

        // 6. Curcuminoid / Bioactive botanical synergy
        if (nama.contains("kunyit") || nama.contains("temulawak")) {
            alerts.add("Bioavailabilitas Kurkumin: Senyawa aktif kurkuminoid memiliki absorpsi rendah secara mandiri; " +
                    "tambahkan sejumput lada hitam (piperin) dan sedikit minyak kelapa murni/zaitun untuk melipatgandakan serapannya hingga 2000%.");
        }

        // 7. Low Sodium & High Potassium synergy
        if (bahan.getNatrium() <= 50.0 && bahan.getSerat() >= 2.0) {
            alerts.add("Sinergi Kardiovaskular (DASH): Rendah natrium alami (" +
                    String.format("%.1f", bahan.getNatrium()) + " mg), sangat ideal untuk regulasi tekanan darah arteri.");
        }

        if (alerts.isEmpty()) {
            alerts.add("Nutrisi Seimbang: Pangan ini kaya akan makronutrien esensial alami untuk metabolisme energi harian.");
        }

        return alerts;
    }

    /**
     * Formats multiple synergy alert strings into a clean cohesive summary paragraph.
     *
     * @param bahan BahanMakanan instance
     * @return Formatted multi-line text string
     */
    public String getFormattedSynergySummary(BahanMakanan bahan) {
        List<String> list = generateAlerts(bahan);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append("• ").append(list.get(i));
            if (i < list.size() - 1) {
                sb.append("\n\n");
            }
        }
        return sb.toString();
    }
}
