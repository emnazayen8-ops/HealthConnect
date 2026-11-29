package dao;

import db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NotificationDao {

    public static void creer(String destinataireType, String destinataireId,
                             String type, String message) throws SQLException {

        String sql = "INSERT INTO notification (destinataire_type, destinataire_id, type, message) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, destinataireType);
            ps.setString(2, destinataireId);
            ps.setString(3, type);
            ps.setString(4, message);
            ps.executeUpdate();
        }
    }

    public static List<Map<String, Object>> lister(String destinataireType, String destinataireId,
                                                   boolean nonLuesSeulement) throws SQLException {

        String sql = "SELECT id, type, message, date_envoi, lue FROM notification "
                + "WHERE destinataire_type = ? AND destinataire_id = ?"
                + (nonLuesSeulement ? " AND lue = FALSE" : "")
                + " ORDER BY id DESC";

        List<Map<String, Object>> liste = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, destinataireType);
            ps.setString(2, destinataireId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> ligne = new LinkedHashMap<>();
                    ligne.put("id", rs.getInt("id"));
                    ligne.put("type", rs.getString("type"));
                    ligne.put("message", rs.getString("message"));
                    ligne.put("dateEnvoi", rs.getString("date_envoi"));
                    ligne.put("lue", rs.getBoolean("lue"));
                    liste.add(ligne);
                }
            }
        }
        return liste;
    }

    public static int compterNonLues(String destinataireType, String destinataireId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM notification "
                + "WHERE destinataire_type = ? AND destinataire_id = ? AND lue = FALSE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, destinataireType);
            ps.setString(2, destinataireId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public static boolean marquerLue(int id, String destinataireType, String destinataireId)
            throws SQLException {

        String sql = "UPDATE notification SET lue = TRUE "
                + "WHERE id = ? AND destinataire_type = ? AND destinataire_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, destinataireType);
            ps.setString(3, destinataireId);
            return ps.executeUpdate() > 0;
        }
    }

    public static int marquerToutesLues(String destinataireType, String destinataireId)
            throws SQLException {

        String sql = "UPDATE notification SET lue = TRUE "
                + "WHERE destinataire_type = ? AND destinataire_id = ? AND lue = FALSE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, destinataireType);
            ps.setString(2, destinataireId);
            return ps.executeUpdate();
        }
    }
}