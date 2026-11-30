package dao;

import db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class PharmacieDao {

    public static Map<String, Object> trouverPrescription(String id) throws SQLException {
        String sql = "SELECT id, patient_id, pharmacie_id, statut, medicaments "
                + "FROM prescription WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", rs.getString("id"));
                m.put("patientId", rs.getString("patient_id"));
                m.put("pharmacieId", rs.getString("pharmacie_id"));
                m.put("statut", rs.getString("statut"));
                m.put("aMedicaments", rs.getString("medicaments") != null);
                return m;
            }
        }
    }

    public static boolean preparer(String id, String pharmacieId) throws SQLException {
        String sql = "UPDATE prescription SET statut = 'preparee', pharmacie_id = ? "
                + "WHERE id = ? AND medicaments IS NOT NULL "
                + "AND statut IN ('creee', 'envoyee') "
                + "AND (pharmacie_id IS NULL OR pharmacie_id = ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pharmacieId);
            ps.setString(2, id);
            ps.setString(3, pharmacieId);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean delivrer(String id, String pharmacieId) throws SQLException {
        String sql = "UPDATE prescription SET statut = 'delivree' "
                + "WHERE id = ? AND pharmacie_id = ? AND statut = 'preparee'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, pharmacieId);
            return ps.executeUpdate() > 0;
        }
    }
}