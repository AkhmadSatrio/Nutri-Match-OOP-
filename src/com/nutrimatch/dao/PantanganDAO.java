package com.nutrimatch.dao;

import com.nutrimatch.config.DatabaseConnection;
import com.nutrimatch.exception.DatabaseConnectionException;
import com.nutrimatch.model.PantanganKlinis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Data Access Object for clinical food restrictions (tabel pantangan_klinis).
 * Used by Clinical Hard-Filtering to fetch contraindicated ingredients with medical justifications.
 */
public class PantanganDAO implements IBaseDAO<PantanganKlinis, Integer> {

    @Override
    public PantanganKlinis findById(Integer id) throws DatabaseConnectionException {
        String sql = "SELECT p.id_pantangan, p.id_kondisi, p.id_bahan, b.nama_bahan, p.alasan_medis " +
                     "FROM pantangan_klinis p " +
                     "JOIN bahan_makanan b ON p.id_bahan = b.id_bahan " +
                     "WHERE p.id_pantangan = ?";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new PantanganKlinis(
                            rs.getInt("id_pantangan"),
                            rs.getInt("id_kondisi"),
                            rs.getString("id_bahan"),
                            rs.getString("nama_bahan"),
                            rs.getString("alasan_medis")
                    );
                }
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Error finding pantangan by id: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<PantanganKlinis> findAll() throws DatabaseConnectionException {
        String sql = "SELECT p.id_pantangan, p.id_kondisi, p.id_bahan, b.nama_bahan, p.alasan_medis " +
                     "FROM pantangan_klinis p " +
                     "JOIN bahan_makanan b ON p.id_bahan = b.id_bahan " +
                     "ORDER BY p.id_kondisi, p.id_pantangan";

        List<PantanganKlinis> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new PantanganKlinis(
                        rs.getInt("id_pantangan"),
                        rs.getInt("id_kondisi"),
                        rs.getString("id_bahan"),
                        rs.getString("nama_bahan"),
                        rs.getString("alasan_medis")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Error finding all pantangan: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Retrieves all clinical food restrictions for a specific medical condition.
     * Displayed on Output 1 & 2 in the Clinical Hard-Filtering red alert banner.
     *
     * @param idKondisi Clinical condition ID (1-6)
     * @return List of contraindicated ingredients with medical rationale
     * @throws DatabaseConnectionException on database error
     */
    public List<PantanganKlinis> findByKondisi(int idKondisi) throws DatabaseConnectionException {
        String sql = "SELECT p.id_pantangan, p.id_kondisi, p.id_bahan, b.nama_bahan, p.alasan_medis " +
                     "FROM pantangan_klinis p " +
                     "JOIN bahan_makanan b ON p.id_bahan = b.id_bahan " +
                     "WHERE p.id_kondisi = ? " +
                     "ORDER BY p.id_pantangan ASC";

        List<PantanganKlinis> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idKondisi);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new PantanganKlinis(
                            rs.getInt("id_pantangan"),
                            rs.getInt("id_kondisi"),
                            rs.getString("id_bahan"),
                            rs.getString("nama_bahan"),
                            rs.getString("alasan_medis")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Error finding pantangan for kondisi " + idKondisi + ": " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Retrieves a set of forbidden ingredient IDs (e.g. {"BM04", "BM12"}) for quick lookup.
     *
     * @param idKondisi Clinical condition ID
     * @return Set of prohibited ingredient ID strings
     * @throws DatabaseConnectionException on database error
     */
    public Set<String> findBahanPantanganIds(int idKondisi) throws DatabaseConnectionException {
        Set<String> set = new HashSet<>();
        String sql = "SELECT id_bahan FROM pantangan_klinis WHERE id_kondisi = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idKondisi);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    set.add(rs.getString("id_bahan"));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Error finding pantangan IDs: " + e.getMessage(), e);
        }
        return set;
    }
}
