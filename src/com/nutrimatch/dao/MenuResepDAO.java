package com.nutrimatch.dao;

import com.nutrimatch.config.DatabaseConnection;
import com.nutrimatch.exception.DatabaseConnectionException;
import com.nutrimatch.model.BahanMakanan;
import com.nutrimatch.model.KomposisiBahan;
import com.nutrimatch.model.MenuMakanan;
import com.nutrimatch.model.Resep;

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
 * Data Access Object managing MenuMakanan, Resep, and KomposisiBahan relations.
 * Executes clinical hard-filtering for dishes ensuring ZERO forbidden
 * ingredients.
 */
public class MenuResepDAO implements IBaseDAO<MenuMakanan, String> {

    @Override
    public MenuMakanan findById(String idMenu) throws DatabaseConnectionException {
        String sql = "SELECT m.*, r.id_resep, r.metode_masak_default, r.faktor_serapan_minyak, " +
                "       r.faktor_degradasi_vit, r.langkah_pembuatan " +
                "FROM menu_makanan m " +
                "LEFT JOIN resep r ON m.id_menu = r.id_menu " +
                "WHERE m.id_menu = ?";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idMenu);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    MenuMakanan menu = mapRowToMenuMakanan(rs);
                    if (menu.getResep() != null) {
                        loadKomposisiBahan(menu.getResep());
                    }
                    return menu;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Error finding menu by ID (" + idMenu + "): " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<MenuMakanan> findAll() throws DatabaseConnectionException {
        String sql = "SELECT m.*, r.id_resep, r.metode_masak_default, r.faktor_serapan_minyak, " +
                "       r.faktor_degradasi_vit, r.langkah_pembuatan " +
                "FROM menu_makanan m " +
                "LEFT JOIN resep r ON m.id_menu = r.id_menu " +
                "ORDER BY m.id_menu ASC";

        List<MenuMakanan> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                MenuMakanan menu = mapRowToMenuMakanan(rs);
                list.add(menu);
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Error retrieving all menu: " + e.getMessage(), e);
        }

        // Populate recipe ingredient composition
        for (MenuMakanan m : list) {
            if (m.getResep() != null) {
                loadKomposisiBahan(m.getResep());
            }
        }
        return list;
    }

    /**
     * Retrieves all dishes completely free of any ingredients contraindicated for
     * the given condition.
     * A dish is eliminated if even ONE of its constituent ingredients is in
     * pantangan_klinis.
     *
     * @param idKondisi Clinical condition ID (1-6)
     * @return List of safe MenuMakanan instances populated with complete recipe
     *         details
     * @throws DatabaseConnectionException on database error
     */
    public List<MenuMakanan> findMenuBebasPantangan(int idKondisi) throws DatabaseConnectionException {
        String sql = "SELECT m.*, r.id_resep, r.metode_masak_default, r.faktor_serapan_minyak, " +
                "       r.faktor_degradasi_vit, r.langkah_pembuatan " +
                "FROM menu_makanan m " +
                "JOIN resep r ON m.id_menu = r.id_menu " +
                "WHERE r.id_resep NOT IN (" +
                "    SELECT rb.id_resep " +
                "    FROM resep_bahan_relasi rb " +
                "    WHERE rb.id_bahan IN (" +
                "        SELECT p.id_bahan FROM pantangan_klinis p WHERE p.id_kondisi = ?" +
                "    )" +
                ") " +
                "ORDER BY m.id_menu ASC";

        List<MenuMakanan> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idKondisi);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    MenuMakanan menu = mapRowToMenuMakanan(rs);
                    list.add(menu);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException(
                    "Error filtering safe menu for kondisi " + idKondisi + ": " + e.getMessage(), e);
        }

        // Populate recipe ingredients for each safe dish
        for (MenuMakanan m : list) {
            if (m.getResep() != null) {
                loadKomposisiBahan(m.getResep());
            }
        }
        return list;
    }

    /**
     * Loads the full ingredient composition for a recipe, joining with
     * bahan_makanan
     * to populate ingredient names and nutritional data.
     *
     * @param resep Recipe instance to populate
     * @throws DatabaseConnectionException on database error
     */
    public void loadKomposisiBahan(Resep resep) throws DatabaseConnectionException {
        if (resep == null || resep.getIdResep() == null) {
            return;
        }

        String sql = "SELECT rb.id_relasi, rb.id_resep, rb.id_bahan, rb.takaran_standar_gram, " +
                "       rb.is_bahan_utama, rb.keterangan_bumbu, " +
                "       b.nama_bahan, b.bdd_persen, b.kalori, b.protein, b.lemak, b.karbohidrat, b.foto_url " +
                "FROM resep_bahan_relasi rb " +
                "JOIN bahan_makanan b ON rb.id_bahan = b.id_bahan " +
                "WHERE rb.id_resep = ? " +
                "ORDER BY rb.is_bahan_utama DESC, rb.id_relasi ASC";

        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, resep.getIdResep());
            try (ResultSet rs = stmt.executeQuery()) {
                List<KomposisiBahan> items = new ArrayList<>();
                while (rs.next()) {
                    KomposisiBahan kb = new KomposisiBahan(
                            rs.getInt("id_relasi"),
                            rs.getString("id_resep"),
                            rs.getString("id_bahan"),
                            rs.getDouble("takaran_standar_gram"),
                            rs.getBoolean("is_bahan_utama"),
                            rs.getString("keterangan_bumbu"));

                    // Attach lightweight BahanMakanan object
                    BahanMakanan b = new BahanMakanan();
                    b.setId(rs.getString("id_bahan"));
                    b.setNama(rs.getString("nama_bahan"));
                    b.setBddPersen(rs.getDouble("bdd_persen"));
                    b.setKalori(rs.getDouble("kalori"));
                    b.setProtein(rs.getDouble("protein"));
                    b.setLemak(rs.getDouble("lemak"));
                    b.setKarbohidrat(rs.getDouble("karbohidrat"));
                    b.setFotoUrl(rs.getString("foto_url"));

                    kb.setBahan(b);
                    items.add(kb);
                }
                resep.setDaftarKomposisi(items);
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException(
                    "Error loading komposisi bahan for resep " + resep.getIdResep() + ": " + e.getMessage(), e);
        }
    }

    /**
     * Maps a ResultSet row to MenuMakanan and its associated Resep metadata.
     */
    private MenuMakanan mapRowToMenuMakanan(ResultSet rs) throws SQLException {
        Set<String> cols = getColumnNames(rs);

        String idMenu = rs.getString("id_menu");
        String namaMenu = rs.getString("nama_menu");
        String deskripsi = getStringValue(rs, cols, "-", "deskripsi");
        double servingWeight = getDoubleValue(rs, cols, "serving_weight_gram", "serving_weight");
        double kalori = getDoubleValue(rs, cols, "kalori_total", "total_kalori", "kalori");
        double karbo = getDoubleValue(rs, cols, "karbohidrat_total", "total_karbohidrat", "karbohidrat");
        double protein = getDoubleValue(rs, cols, "protein_total", "total_protein", "protein");
        double lemak = getDoubleValue(rs, cols, "lemak_total", "total_lemak", "lemak");
        double kolesterol = getDoubleValue(rs, cols, "kolesterol_total", "total_kolesterol", "kolesterol");
        double natrium = getDoubleValue(rs, cols, "natrium_total", "total_natrium", "natrium");
        String fotoUrl = getStringValue(rs, cols, "", "foto_url", "foto", "gambar");

        MenuMakanan menu = new MenuMakanan(
                idMenu, namaMenu, deskripsi, servingWeight, kalori, karbo,
                protein, lemak, kolesterol, natrium, fotoUrl);

        // Check if recipe data is joined in result set
        if (cols.contains("id_resep") && rs.getString("id_resep") != null) {
            String idResep = rs.getString("id_resep");
            String metode = getStringValue(rs, cols, "Rebus/Kukus", "metode_masak_default");
            double serapan = getDoubleValue(rs, cols, "faktor_serapan_minyak");
            double degradasi = getDoubleValue(rs, cols, "faktor_degradasi_vit");
            String langkah = getStringValue(rs, cols, "-", "langkah_pembuatan");

            Resep r = new Resep(idResep, idMenu, metode, serapan, degradasi, langkah);
            menu.setResep(r);
        }

        return menu;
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

    private String getStringValue(ResultSet rs, Set<String> cols, String defaultVal, String... candidates)
            throws SQLException {
        for (String c : candidates) {
            if (cols.contains(c.toLowerCase())) {
                String val = rs.getString(c);
                return val != null ? val : defaultVal;
            }
        }
        return defaultVal;
    }
}
