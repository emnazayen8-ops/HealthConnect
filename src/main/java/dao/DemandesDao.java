package dao;

import db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class DemandesDao {

    public static List<Map<String, Object>> analysesEnAttente(String laboratoireId)
            throws SQLException {
        String sql = "SELECT a.id, a.patient_id AS patientId, a.prescription_id AS prescriptionId, "
                + "a.nom_test AS nomTest, p.date_prescription AS datePrescription "
                + "FROM analyse a JOIN prescription p ON p.id = a.prescription_id "
                + "WHERE a.laboratoire_id = ? AND a.statut = 'demandee' ORDER BY a.id";
        return lire(sql, laboratoireId);
    }

    public static List<Map<String, Object>> historiqueAnalyses(String laboratoireId)
            throws SQLException {
        String sql = "SELECT a.id, a.patient_id AS patientId, a.prescription_id AS prescriptionId, "
                + "a.nom_test AS nomTest, a.date_analyse AS dateAnalyse, a.valeur, a.unite, "
                + "a.valeur_normale AS valeurNormale, a.critique, a.statut "
                + "FROM analyse a WHERE a.laboratoire_id = ? AND a.statut <> 'demandee' "
                + "ORDER BY a.id DESC LIMIT 100";
        return lire(sql, laboratoireId);
    }

    public static List<Map<String, Object>> examensEnAttente(String centreId) throws SQLException {
        String sql = "SELECT r.id, r.patient_id AS patientId, r.prescription_id AS prescriptionId, "
                + "r.type_examen AS typeExamen, r.region_examinee AS regionExaminee, "
                + "p.date_prescription AS datePrescription "
                + "FROM radiologie r JOIN prescription p ON p.id = r.prescription_id "
                + "WHERE r.centre_id = ? AND r.statut = 'demandee' ORDER BY r.id";
        return lire(sql, centreId);
    }

    public static List<Map<String, Object>> historiqueExamens(String centreId) throws SQLException {
        String sql = "SELECT r.id, r.patient_id AS patientId, r.prescription_id AS prescriptionId, "
                + "r.type_examen AS typeExamen, r.region_examinee AS regionExaminee, "
                + "r.date_examen AS dateExamen, r.conclusion, r.radiologue, r.statut "
                + "FROM radiologie r WHERE r.centre_id = ? AND r.statut <> 'demandee' "
                + "ORDER BY r.id DESC LIMIT 100";
        return lire(sql, centreId);
    }

    private static List<Map<String, Object>> lire(String sql, String parametre) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, parametre);
            try (ResultSet rs = ps.executeQuery()) {
                return DossierDao.lignes(rs);
            }
        }
    }
}