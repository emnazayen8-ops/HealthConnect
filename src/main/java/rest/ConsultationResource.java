package rest;

import dao.ConsultationDao;
import dao.DossierDao;
import dao.NotificationDao;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

@Path("/consultations")
@Produces(MediaType.APPLICATION_JSON)
public class ConsultationResource {

    @Context
    private ContainerRequestContext requete;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response creer(Map<String, Object> corps) throws SQLException {

        String medecinId = Contexte.claim(requete, "medecinId");
        if (medecinId == null) {
            return Reponses.erreur(403, "Compte non rattache a un medecin");
        }
        if (corps == null) {
            return Reponses.erreur(400, "Corps JSON manquant");
        }

        String patientId = Reponses.texte(corps.get("patientId"));
        String motif = Reponses.texte(corps.get("motif"));

        if (patientId == null || motif == null) {
            return Reponses.erreur(400, "patientId et motif sont obligatoires");
        }
        if (DossierDao.trouverPatient(patientId) == null) {
            return Reponses.erreur(404, "Patient introuvable : " + patientId);
        }

        String id = ConsultationDao.creer(patientId, medecinId, motif);

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("id", id);
        reponse.put("patientId", patientId);
        reponse.put("medecinId", medecinId);
        reponse.put("motif", motif);
        return Response.status(201).entity(reponse).build();
    }

    @PUT
    @Path("/{id}/diagnostic")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response diagnostic(@PathParam("id") String id, Map<String, Object> corps)
            throws SQLException {

        String medecinId = Contexte.claim(requete, "medecinId");
        if (medecinId == null) {
            return Reponses.erreur(403, "Compte non rattache a un medecin");
        }

        String diagnostic = (corps == null) ? null : Reponses.texte(corps.get("diagnostic"));
        if (diagnostic == null) {
            return Reponses.erreur(400, "diagnostic est obligatoire");
        }

        Map<String, String> consultation = ConsultationDao.trouver(id);
        if (consultation == null) {
            return Reponses.erreur(404, "Consultation introuvable : " + id);
        }
        if (!consultation.get("medecinId").equals(medecinId)) {
            return Reponses.erreur(403,
                    "Seul le medecin de la consultation peut enregistrer le diagnostic");
        }

        ConsultationDao.enregistrerDiagnostic(id, diagnostic);
        NotificationDao.creer("PATIENT", consultation.get("patientId"), "diagnostic",
                "Votre medecin a enregistre un diagnostic");

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("id", id);
        reponse.put("diagnostic", diagnostic);
        return Response.ok(reponse).build();
    }
}