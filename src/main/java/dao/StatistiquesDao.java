package dao;

import db.DatabaseConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class StatistiquesDao {

    public static Map<String, Object> calculer() throws SQLException {
        Map<String, Object> resultat = new LinkedHashMap<>();

        try (Connection conn = DatabaseConnection.getConnection()) {
            resultat.put("patients", compter(conn, "SELECT COUNT(*) FROM patient"));
            resultat.put("patientsDiabetiques",
                    compter(conn, "SELECT COUNT(*) FROM patient WHERE antecedents LIKE '%Diab%'"));
            resultat.put("consultations", compter(conn, "SELECT COUNT(*) FROM consultation"));
            resultat.put("resultatsCritiques",
                    compter(conn, "SELECT COUNT(*) FROM analyse WHERE critique = TRUE"));
            resultat.put("notificationsNonLues",
                    compter(conn, "SELECT COUNT(*) FROM notification WHERE lue = FALSE"));
            resultat.put("prescriptionsParStatut", parStatut(conn, "prescription"));
            resultat.put("analysesParStatut", parStatut(conn, "analyse"));
            resultat.put("examensParStatut", parStatut(conn, "radiologie"));
        }
        return resultat;
    }

    private static int compter(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static Map<String, Object> parStatut(Connection conn, String table) throws SQLException {
        Map<String, Object> resultat = new LinkedHashMap<>();
        String sql = "SELECT statut, COUNT(*) FROM " + table + " GROUP BY statut ORDER BY statut";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                resultat.put(rs.getString(1), rs.getInt(2));
            }
        }
        return resultat;
    }
}