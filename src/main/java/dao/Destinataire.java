package dao;

import java.util.Map;

public record Destinataire(String type, String id) {

    public static Destinataire de(Utilisateur u) {
        return choisir(u.role(), u.patientId(), u.medecinId(), u.pharmacieId(),
                u.laboratoireId(), u.centreId());
    }

    public static Destinataire de(Map<String, Object> claims) {
        return choisir(texte(claims.get("role")), texte(claims.get("patientId")),
                texte(claims.get("medecinId")), texte(claims.get("pharmacieId")),
                texte(claims.get("laboratoireId")), texte(claims.get("centreId")));
    }

    private static Destinataire choisir(String role, String patientId, String medecinId,
                                        String pharmacieId, String laboratoireId, String centreId) {
        if (role == null) {
            return null;
        }
        switch (role) {
            case "PATIENT":
                return new Destinataire("PATIENT", patientId);
            case "MEDECIN":
                return new Destinataire("MEDECIN", medecinId);
            case "PHARMACIEN":
                return new Destinataire("PHARMACIE", pharmacieId);
            case "LABORANTIN":
                return new Destinataire("LABORATOIRE", laboratoireId);
            case "RADIOLOGUE":
                return new Destinataire("RADIOLOGIE", centreId);
            default:
                return null;
        }
    }

    private static String texte(Object valeur) {
        return valeur == null ? null : valeur.toString();
    }
}