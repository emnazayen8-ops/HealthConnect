package rest;

import dao.DossierDao;
import dao.PrescriptionDao;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import dao.NotificationDao;
import dao.PharmacieDao;
import integration.Middleware;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;

@Path("/prescriptions")
@Produces(MediaType.APPLICATION_JSON)
public class PrescriptionResource {
    @Context
    private ContainerRequestContext requete;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response creer(Map<String, Object> corps) throws SQLException {

        if (corps == null) {
            return Reponses.erreur(400, "Corps JSON manquant");
        }

        String consultationId = Reponses.texte(corps.get("consultationId"));
        String analyses = Reponses.texte(corps.get("analysesDemandees"));
        String examens = Reponses.texte(corps.get("examensDemandes"));
        String medicaments = Reponses.texte(corps.get("medicaments"));

        if (consultationId == null) {
            return Reponses.erreur(400, "consultationId est obligatoire");
        }
        if (analyses == null && examens == null && medicaments == null) {
            return Reponses.erreur(400, "la prescription est vide");
        }

        String id = PrescriptionDao.creer(consultationId, analyses, examens, medicaments);

        if (id == null) {
            return Reponses.erreur(404, "Consultation introuvable : " + consultationId);
        }

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("id", id);
        reponse.put("consultationId", consultationId);
        reponse.put("statut", "creee");
        String acheminement;
        try {
            new Middleware().acheminerPrescription(id);
            acheminement = "ENVOYE";
        } catch (Exception e) {
            acheminement = "ECHEC : " + e.getMessage();
        }
        reponse.put("acheminement", acheminement);

        return Response.status(201).entity(reponse).build();
    }

    @GET
    public Response pourPharmacie(@QueryParam("pharmacie") String pharmacieId) throws SQLException {
        if (pharmacieId == null || pharmacieId.isBlank()) {
            return Reponses.erreur(400, "le parametre pharmacie est obligatoire");
        }
        return Response.ok(DossierDao.prescriptionsPourPharmacie(pharmacieId.trim())).build();
    }
    @PUT
    @Path("/{id}/statut")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response changerStatut(@PathParam("id") String id, Map<String, Object> corps)
            throws SQLException {

        String pharmacieId = Contexte.claim(requete, "pharmacieId");
        if (pharmacieId == null) {
            return Reponses.erreur(403, "Compte non rattache a une pharmacie");
        }

        String statut = (corps == null) ? null : Reponses.texte(corps.get("statut"));
        if (statut == null || (!statut.equals("preparee") && !statut.equals("delivree"))) {
            return Reponses.erreur(400, "statut doit etre preparee ou delivree");
        }

        Map<String, Object> p = PharmacieDao.trouverPrescription(id);
        String proprietaire = (p == null) ? null : (String) p.get("pharmacieId");
        boolean visible = p != null && Boolean.TRUE.equals(p.get("aMedicaments"))
                && (proprietaire == null || proprietaire.equals(pharmacieId));

        if (!visible) {
            return Reponses.erreur(404, "Prescription introuvable : " + id);
        }

        String patientId = (String) p.get("patientId");
        boolean ok;

        if (statut.equals("preparee")) {
            ok = PharmacieDao.preparer(id, pharmacieId);
            if (ok) {
                NotificationDao.creer("PATIENT", patientId, "traitement_pret",
                        "Votre traitement est pret a la pharmacie");
            }
        } else {
            ok = PharmacieDao.delivrer(id, pharmacieId);
            if (ok) {
                NotificationDao.creer("PATIENT", patientId, "traitement_delivre",
                        "Votre traitement vous a ete delivre");
            }
        }

        if (!ok) {
            return Reponses.erreur(409,
                    "Changement impossible depuis l'etat actuel : " + p.get("statut"));
        }

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("id", id);
        reponse.put("statut", statut);
        return Response.ok(reponse).build();
    }
}
