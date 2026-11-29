package app;

import dao.UtilisateurDao;
import securite.MotDePasse;

public class ComptesMain {

    public static void main(String[] args) {
        // Patients
        creer("ahmed.benali", "patient123", "PATIENT", "P001", null, null, null, null);
        creer("salma.gharbi", "patient123", "PATIENT", "P002", null, null, null, null);

        // Medecins (clinique)
        creer("dr.trabelsi", "medecin123", "MEDECIN", null, "MED001", null, null, null);
        creer("dr.karray", "medecin123", "MEDECIN", null, "MED002", null, null, null);

        // Pharmacies
        creer("pharmacie.centrale", "pharma123", "PHARMACIEN", null, null, "PH001", null, null);
        creer("pharmacie.elamel", "pharma123", "PHARMACIEN", null, null, "PH002", null, null);

        // Laboratoire et radiologie
        creer("labo.alshifa", "labo123", "LABORANTIN", null, null, null, "LAB001", null);
        creer("radio.imagerie", "radio123", "RADIOLOGUE", null, null, null, null, "RAD001");

        // Administration
        creer("admin", "admin123", "ADMIN", null, null, null, null, null);
    }

    private static void creer(String login, String motDePasse, String role,
                              String patientId, String medecinId, String pharmacieId,
                              String laboratoireId, String centreId) {
        try {
            if (UtilisateurDao.trouverParLogin(login) != null) {
                System.out.println("Existe deja : " + login);
                return;
            }
            UtilisateurDao.creer(login, MotDePasse.hasher(motDePasse), role,
                    patientId, medecinId, pharmacieId, laboratoireId, centreId);
            System.out.println("Compte cree : " + login + " (" + role + ")");
        } catch (Exception e) {
            System.out.println("Erreur pour " + login + " : " + e.getMessage());
        }
    }
}