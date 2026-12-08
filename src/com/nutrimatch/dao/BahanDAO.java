package com.nutrimatch.dao;

import com.nutrimatch.config.DatabaseConnection;
import com.nutrimatch.exception.DatabaseConnectionException;
import com.nutrimatch.model.BahanMakanan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Data Access Object for raw food ingredients (tabel bahan_makanan).
 * Executes Clinical Hard-Filtering queries and maps all 12 nutritional parameters.
 */
public class BahanDAO implements IBaseDAO<BahanMakanan, String> {

    @Override
    public BahanMakanan findById(String idBahan) throws DatabaseConnectionException {
        String sql = "SELECT * FROM bahan_makanan WHERE id_bahan = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idBahan);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBahanMakanan(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Error finding bahan by ID (" + idBahan + "): " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<BahanMakanan> findAll() throws DatabaseConnectionException {
        String sql = "SELECT * FROM bahan_makanan ORDER BY id_bahan ASC";
        List<BahanMakanan> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToBahanMakanan(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Error retrieving all bahan makanan: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Executes Clinical Hard-Filtering to retrieve only medically safe ingredients
     * for the selected clinical condition.
     * Excludes all ingredients present in pantangan_klinis for id_kondisi.
     *
     * @param idKondisi Clinical condition ID (1-6)
     * @return List of safe BahanMakanan instances
     * @throws DatabaseConnectionException on database error
     */
    public List<BahanMakanan> findBahanAmanByKondisi(int idKondisi) throws DatabaseConnectionException {
        String sql = "SELECT * FROM bahan_makanan " +
                     "WHERE id_bahan NOT IN (" +
                     "    SELECT id_bahan FROM pantangan_klinis WHERE id_kondisi = ?" +
                     ") " +
                     "ORDER BY id_bahan ASC";

        List<BahanMakanan> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idKondisi);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToBahanMakanan(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Error filtering safe bahan for kondisi " + idKondisi + ": " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Helper method to map a ResultSet row to a BahanMakanan instance.
     * Supports flexible column naming variations (e.g. vit_a vs vitamin_a, takaran_urt vs urt).
     */
    private BahanMakanan mapRowToBahanMakanan(ResultSet rs) throws SQLException {
        Set<String> cols = getColumnNames(rs);

        String idBahan = rs.getString("id_bahan");
        String namaBahan = rs.getString("nama_bahan");
        double bdd = getDoubleValue(rs, cols, "bdd_persen", "bdd");
        double kalori = getDoubleValue(rs, cols, "kalori", "kalori_100g");
        double protein = getDoubleValue(rs, cols, "protein", "protein_100g");
        double lemak = getDoubleValue(rs, cols, "lemak", "lemak_100g");
        double karbo = getDoubleValue(rs, cols, "karbohidrat", "karbo", "karbohidrat_100g");
        double kalsium = getDoubleValue(rs, cols, "kalsium", "kalsium_mg");
        double fosfor = getDoubleValue(rs, cols, "fosfor", "fosfor_mg");
        double zatBesi = getDoubleValue(rs, cols, "zat_besi", "zatbesi", "fe");
        double vitA = getDoubleValue(rs, cols, "vit_a", "vitamin_a");
        double vitB1 = getDoubleValue(rs, cols, "vit_b", "vit_b1", "vitamin_b1", "vitamin_b");
        double vitC = getDoubleValue(rs, cols, "vit_c", "vitamin_c");
        double serat = getDoubleValue(rs, cols, "serat", "serat_100g");
        double air = getDoubleValue(rs, cols, "air", "air_100g");
        double natrium = getDoubleValue(rs, cols, "natrium", "natrium_mg");
        double kolesterol = getDoubleValue(rs, cols, "kolesterol", "kolesterol_mg");
        String urt = getStringValue(rs, cols, "-", "takaran_urt", "urt");
        String fotoUrl = getStringValue(rs, cols, "", "foto_url", "gambar", "foto");

        return new BahanMakanan(
                idBahan, namaBahan, bdd, kalori, protein, lemak, karbo,
                kalsium, fosfor, zatBesi, vitA, vitB1, vitC, serat, air,
                natrium, kolesterol, urt, fotoUrl
        );
    }

    private Set<String> getColumnNames(ResultSet rs) throws SQLException {
        Set<String> set = new HashSet<>();
        ResultSetMetaData md = rs.getMetaData();
        int count = md.getColumnCount();
        for (int i = 1; i <= count; i++) {
            set.add(md.getColumnLabel(i).toLowerCase());
        }
        return set;
    }

    private double getDoubleValue(ResultSet rs, Set<String> cols, String... candidates) throws SQLException {
        for (String c : candidates) {
            if (cols.contains(c.toLowerCase())) {
                return rs.getDouble(c);
            }
        }
        return 0.0;
    }

    private String getStringValue(ResultSet rs, Set<String> cols, String defaultVal, String... candidates) throws SQLException {
        for (String c : candidates) {
            if (cols.contains(c.toLowerCase())) {
                String val = rs.getString(c);
                return val != null ? val : defaultVal;
            }
        }
        return defaultVal;
    }
}
