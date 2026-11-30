package dao;

import db.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class ResultatsDao {

    public static int saisirAnalyse(String prescriptionId, String nomTest, String valeur,
                                    String unite, String valeurNormale, boolean critique)
            throws SQLException {

        String sql = "UPDATE analyse SET date_analyse = CURDATE(), valeur = ?, unite = ?, "
                + "valeur_normale = ?, critique = ?, statut = 'realisee' "
                + "WHERE prescription_id = ? AND nom_test = ? AND statut = 'demandee'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, new BigDecimal(valeur));
            ps.setString(2, unite);
            ps.setString(3, valeurNormale);
            ps.setBoolean(4, critique);
            ps.setString(5, prescriptionId);
            ps.setString(6, nomTest);
            return ps.executeUpdate();
        }
    }

    public static int saisirCompteRendu(String prescriptionId, String typeExamen,
                                        String description, String conclusion, String radiologue)
            throws SQLException {

        String sql = "UPDATE radiologie SET date_examen = CURDATE(), description = ?, "
                + "conclusion = ?, radiologue = ?, statut = 'realisee' "
                + "WHERE prescription_id = ? AND type_examen = ? AND statut = 'demandee'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, description);
            ps.setString(2, conclusion);
            ps.setString(3, radiologue);
            ps.setString(4, prescriptionId);
            ps.setString(5, typeExamen);
            return ps.executeUpdate();
        }
    }

    public static int changerStatutAnalyses(String prescriptionId, String de, String vers)
            throws SQLException {
        return changerStatut("analyse", prescriptionId, de, vers);
    }

    public static int changerStatutExamens(String prescriptionId, String de, String vers)
            throws SQLException {
        return changerStatut("radiologie", prescriptionId, de, vers);
    }

    private static int changerStatut(String table, String prescriptionId, String de, String vers)
            throws SQLException {

        String sql = "UPDATE " + table + " SET statut = ? WHERE prescription_id = ? AND statut = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vers);
            ps.setString(2, prescriptionId);
            ps.setString(3, de);
            return ps.executeUpdate();
        }
    }

    // ===== NOUVEAU : par identifiant, pour l'API =====

    public static Map<String, Object> demandeAnalyse(String analyseId, String laboratoireId)
            throws SQLException {
        String sql = "SELECT a.id, a.patient_id, a.prescription_id, a.nom_test, a.statut, "
                + "p.medecin_id, p.consultation_id "
                + "FROM analyse a JOIN prescription p ON p.id = a.prescription_id "
                + "WHERE a.id = ? AND a.laboratoire_id = ?";
        return demande(sql, analyseId, laboratoireId, "nom_test", "nomTest");
    }

    public static Map<String, Object> demandeExamen(String examenId, String centreId)
            throws SQLException {
        String sql = "SELECT r.id, r.patient_id, r.prescription_id, r.type_examen, r.statut, "
                + "p.medecin_id, p.consultation_id "
                + "FROM radiologie r JOIN prescription p ON p.id = r.prescription_id "
                + "WHERE r.id = ? AND r.centre_id = ?";
        return demande(sql, examenId, centreId, "type_examen", "typeExamen");
    }

    private static Map<String, Object> demande(String sql, String id, String organisationId,
                                               String colonne, String cle) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, organisationId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", rs.getString("id"));
                m.put("patientId", rs.getString("patient_id"));
                m.put("prescriptionId", rs.getString("prescription_id"));
                m.put(cle, rs.getString(colonne));
                m.put("statut", rs.getString("statut"));
                m.put("medecinId", rs.getString("medecin_id"));
                m.put("consultationId", rs.getString("consultation_id"));
                return m;
            }
        }
    }

    public static boolean saisirAnalyseParId(String analyseId, BigDecimal valeur, String unite,
                                             String valeurNormale, boolean critique)
            throws SQLException {

        String sql = "UPDATE analyse SET date_analyse = CURDATE(), valeur = ?, unite = ?, "
                + "valeur_normale = ?, critique = ?, statut = 'realisee' "
                + "WHERE id = ? AND statut = 'demandee'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, valeur);
            ps.setString(2, unite);
            ps.setString(3, valeurNormale);
            ps.setBoolean(4, critique);
            ps.setString(5, analyseId);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean saisirCompteRenduParId(String examenId, String description,
                                                 String conclusion, String radiologue)
            throws SQLException {

        String sql = "UPDATE radiologie SET date_examen = CURDATE(), description = ?, "
                + "conclusion = ?, radiologue = ?, statut = 'realisee' "
                + "WHERE id = ? AND statut = 'demandee'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, description);
            ps.setString(2, conclusion);
            ps.setString(3, radiologue);
            ps.setString(4, examenId);
            return ps.executeUpdate() > 0;
        }
    }
}