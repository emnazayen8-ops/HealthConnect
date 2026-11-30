package rest;

import orchestration.MoteurOrchestration;
import orchestration.Parcours;

public class TraitementResultats {

    public static String lancer(String patientId, String medecinId,
                                String consultationId, String prescriptionId) {
        try {
            Parcours parcours = new Parcours(patientId, medecinId, consultationId, prescriptionId);
            return new MoteurOrchestration().traiterResultats(parcours, false);
        } catch (Exception e) {
            return "A_TRAITER_PLUS_TARD : " + e.getMessage();
        }
    }
}