package rest;

import dao.DemandesDao;
import dao.ResultatsDao;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

@Path("/radiologie")
@Produces(MediaType.APPLICATION_JSON)
public class RadiologieResource {

    @Context
    private ContainerRequestContext requete;

    @GET
    @Path("/demandes")
    public Response demandes() throws SQLException {
        String centreId = Contexte.claim(requete, "centreId");
        if (centreId == null) {
            return Reponses.erreur(403, "Compte non rattache a un centre de radiologie");
        }
        return Response.ok(DemandesDao.examensEnAttente(centreId)).build();
    }

    @GET
    @Path("/historique")
    public Response historique() throws SQLException {
        String centreId = Contexte.claim(requete, "centreId");
        if (centreId == null) {
            return Reponses.erreur(403, "Compte non rattache a un centre de radiologie");
        }
        return Response.ok(DemandesDao.historiqueExamens(centreId)).build();
    }

    @POST
    @Path("/comptes-rendus")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response envoyer(Map<String, Object> corps) throws SQLException {

        String centreId = Contexte.claim(requete, "centreId");
        if (centreId == null) {
            return Reponses.erreur(403, "Compte non rattache a un centre de radiologie");
        }
        if (corps == null) {
            return Reponses.erreur(400, "Corps JSON manquant");
        }

        String examenId = Reponses.texte(corps.get("examenId"));
        String description = Reponses.texte(corps.get("description"));
        String conclusion = Reponses.texte(corps.get("conclusion"));
        String radiologue = Reponses.texte(corps.get("radiologue"));

        if (examenId == null || conclusion == null) {
            return Reponses.erreur(400, "examenId et conclusion sont obligatoires");
        }
        if (radiologue == null) {
            radiologue = Contexte.claim(requete, "sub");
        }

        Map<String, Object> demande = ResultatsDao.demandeExamen(examenId, centreId);
        if (demande == null) {
            return Reponses.erreur(404, "Demande d'examen introuvable : " + examenId);
        }
        if (!"demandee".equals(demande.get("statut"))) {
            return Reponses.erreur(409, "Cet examen a deja recu son compte rendu");
        }

        ResultatsDao.saisirCompteRenduParId(examenId, description, conclusion, radiologue);

        String patientId = (String) demande.get("patientId");
        String medecinId = (String) demande.get("medecinId");
        String consultationId = (String) demande.get("consultationId");
        String prescriptionId = (String) demande.get("prescriptionId");

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("examenId", examenId);
        reponse.put("statut", "realisee");
        reponse.put("traitement",
                TraitementResultats.lancer(patientId, medecinId, consultationId, prescriptionId));
        return Response.status(201).entity(reponse).build();
    }
}