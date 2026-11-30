package dao;

import db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DossierDao {

    private static final String COLONNES_PATIENT =
            "id, nom, prenom, date_naissance AS dateNaissance, sexe, telephone, antecedents";

    public static List<Map<String, Object>> listerPatients() throws SQLException {
        String sql = "SELECT " + COLONNES_PATIENT + " FROM patient ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return lignes(rs);
        }
    }

    public static Map<String, Object> trouverPatient(String id) throws SQLException {
        String sqlPatient = "SELECT " + COLONNES_PATIENT + " FROM patient WHERE id = ?";
        String sqlConsultations = "SELECT c.id, c.date_consultation AS dateConsultation, "
                + "CONCAT('Dr ', m.prenom, ' ', m.nom) AS medecin, c.motif, c.diagnostic "
                + "FROM consultation c JOIN medecin m ON m.id = c.medecin_id "
                + "WHERE c.patient_id = ? ORDER BY c.date_consultation";

        try (Connection conn = DatabaseConnection.getConnection()) {

            Map<String, Object> patient;

            try (PreparedStatement ps = conn.prepareStatement(sqlPatient)) {
                ps.setString(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    List<Map<String, Object>> resultat = lignes(rs);
                    if (resultat.isEmpty()) {
                        return null;
                    }
                    patient = resultat.get(0);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlConsultations)) {
                ps.setString(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    patient.put("consultations", lignes(rs));
                }
            }

            return patient;
        }
    }

    public static List<Map<String, Object>> analysesDuPatient(String patientId) throws SQLException {
        String sql = "SELECT a.id, a.prescription_id AS prescriptionId, l.nom AS laboratoire, "
                + "a.nom_test AS nomTest, a.date_analyse AS dateAnalyse, a.valeur, a.unite, "
                + "a.valeur_normale AS valeurNormale, a.critique, a.statut "
                + "FROM analyse a JOIN laboratoire l ON l.id = a.laboratoire_id "
                + "WHERE a.patient_id = ? ORDER BY a.id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                return lignes(rs);
            }
        }
    }

    public static List<Map<String, Object>> prescriptionsPourPharmacie(String pharmacieId)
            throws SQLException {
        String sql = "SELECT id, patient_id AS patientId, date_prescription AS datePrescription, "
                + "medicaments, statut, pharmacie_id AS pharmacieId FROM prescription "
                + "WHERE medicaments IS NOT NULL AND (pharmacie_id = ? "
                + "OR (pharmacie_id IS NULL AND statut IN ('creee', 'envoyee'))) ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pharmacieId);
            try (ResultSet rs = ps.executeQuery()) {
                return lignes(rs);
            }
        }
    }

    public static void modifierPatient(String id, String nom, String prenom,
                                       LocalDate dateNaissance, String sexe,
                                       String telephone, String antecedents) throws SQLException {
        String sql = "UPDATE patient SET nom = ?, prenom = ?, date_naissance = ?, "
                + "sexe = ?, telephone = ?, antecedents = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setString(2, prenom);
            ps.setDate(3, java.sql.Date.valueOf(dateNaissance));
            ps.setString(4, sexe);
            ps.setString(5, telephone);
            ps.setString(6, antecedents);
            ps.setString(7, id);
            ps.executeUpdate();
        }
    }

     static List<Map<String, Object>> lignes(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int colonnes = meta.getColumnCount();
        List<Map<String, Object>> liste = new ArrayList<>();

        while (rs.next()) {
            Map<String, Object> ligne = new LinkedHashMap<>();
            for (int i = 1; i <= colonnes; i++) {
                Object valeur = rs.getObject(i);
                if (valeur instanceof java.sql.Date
                        || valeur instanceof java.sql.Timestamp
                        || valeur instanceof TemporalAccessor) {
                    valeur = valeur.toString();
                }
                ligne.put(meta.getColumnLabel(i), valeur);
            }
            liste.add(ligne);
        }
        return liste;
    }
    public static List<Map<String, Object>> radiologiesDuPatient(String patientId)
            throws SQLException {
        String sql = "SELECT r.id, r.prescription_id AS prescriptionId, c.nom AS centre, "
                + "r.type_examen AS typeExamen, r.region_examinee AS regionExaminee, "
                + "r.date_examen AS dateExamen, r.description, r.conclusion, r.radiologue, r.statut "
                + "FROM radiologie r JOIN centre_radiologie c ON c.id = r.centre_id "
                + "WHERE r.patient_id = ? ORDER BY r.id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                return lignes(rs);
            }
        }
    }

    public static List<Map<String, Object>> prescriptionsDuPatient(String patientId)
            throws SQLException {
        String sql = "SELECT p.id, CONCAT('Dr ', m.prenom, ' ', m.nom) AS medecin, "
                + "p.date_prescription AS datePrescription, "
                + "p.analyses_demandees AS analysesDemandees, "
                + "p.examens_demandes AS examensDemandes, p.medicaments, "
                + "ph.nom AS pharmacie, p.statut "
                + "FROM prescription p JOIN medecin m ON m.id = p.medecin_id "
                + "LEFT JOIN pharmacie ph ON ph.id = p.pharmacie_id "
                + "WHERE p.patient_id = ? ORDER BY p.id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                return lignes(rs);
            }
        }
    }

    public static String nomAffiche(String role, String reference) throws SQLException {
        if (role == null || reference == null) {
            return null;
        }

        String sql;
        switch (role) {
            case "PATIENT":
                sql = "SELECT CONCAT(prenom, ' ', nom) FROM patient WHERE id = ?";
                break;
            case "MEDECIN":
                sql = "SELECT CONCAT('Dr ', prenom, ' ', nom) FROM medecin WHERE id = ?";
                break;
            case "PHARMACIEN":
                sql = "SELECT nom FROM pharmacie WHERE id = ?";
                break;
            case "LABORANTIN":
                sql = "SELECT nom FROM laboratoire WHERE id = ?";
                break;
            case "RADIOLOGUE":
                sql = "SELECT nom FROM centre_radiologie WHERE id = ?";
                break;
            default:
                return null;
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }
}