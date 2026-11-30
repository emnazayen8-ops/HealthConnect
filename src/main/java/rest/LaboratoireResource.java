package rest;

import choregraphie.BusPlateforme;
import choregraphie.Evenement;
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

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

@Path("/laboratoire")
@Produces(MediaType.APPLICATION_JSON)
public class LaboratoireResource {

    @Context
    private ContainerRequestContext requete;

    @GET
    @Path("/demandes")
    public Response demandes() throws SQLException {
        String laboratoireId = Contexte.claim(requete, "laboratoireId");
        if (laboratoireId == null) {
            return Reponses.erreur(403, "Compte non rattache a un laboratoire");
        }
        return Response.ok(DemandesDao.analysesEnAttente(laboratoireId)).build();
    }

    @GET
    @Path("/historique")
    public Response historique() throws SQLException {
        String laboratoireId = Contexte.claim(requete, "laboratoireId");
        if (laboratoireId == null) {
            return Reponses.erreur(403, "Compte non rattache a un laboratoire");
        }
        return Response.ok(DemandesDao.historiqueAnalyses(laboratoireId)).build();
    }

    @POST
    @Path("/resultats")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response envoyer(Map<String, Object> corps) throws SQLException {

        String laboratoireId = Contexte.claim(requete, "laboratoireId");
        if (laboratoireId == null) {
            return Reponses.erreur(403, "Compte non rattache a un laboratoire");
        }
        if (corps == null) {
            return Reponses.erreur(400, "Corps JSON manquant");
        }

        String analyseId = Reponses.texte(corps.get("analyseId"));
        String unite = Reponses.texte(corps.get("unite"));
        String valeurNormale = Reponses.texte(corps.get("valeurNormale"));
        boolean critique = Boolean.parseBoolean(String.valueOf(corps.get("critique")));

        if (analyseId == null || unite == null) {
            return Reponses.erreur(400, "analyseId et unite sont obligatoires");
        }

        BigDecimal valeur;
        try {
            valeur = new BigDecimal(String.valueOf(corps.get("valeur")).trim());
        } catch (NumberFormatException e) {
            return Reponses.erreur(400, "valeur doit etre un nombre");
        }

        Map<String, Object> demande = ResultatsDao.demandeAnalyse(analyseId, laboratoireId);
        if (demande == null) {
            return Reponses.erreur(404, "Demande d'analyse introuvable : " + analyseId);
        }
        if (!"demandee".equals(demande.get("statut"))) {
            return Reponses.erreur(409, "Cette analyse a deja recu son resultat");
        }

        ResultatsDao.saisirAnalyseParId(analyseId, valeur, unite, valeurNormale, critique);

        String patientId = (String) demande.get("patientId");
        String medecinId = (String) demande.get("medecinId");
        String consultationId = (String) demande.get("consultationId");
        String prescriptionId = (String) demande.get("prescriptionId");
        String nomTest = (String) demande.get("nomTest");

        if (critique) {
            BusPlateforme.BUS.publier(Evenement.resultatCritique(patientId, medecinId,
                    prescriptionId, nomTest + " = " + valeur.toPlainString() + " " + unite));
        }

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("analyseId", analyseId);
        reponse.put("statut", "realisee");
        reponse.put("critique", critique);
        reponse.put("traitement",
                TraitementResultats.lancer(patientId, medecinId, consultationId, prescriptionId));
        return Response.status(201).entity(reponse).build();
    }
}