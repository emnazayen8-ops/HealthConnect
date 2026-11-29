package rest;

import dao.Destinataire;
import dao.NotificationDao;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

@Path("/notifications")
@Produces(MediaType.APPLICATION_JSON)
public class NotificationResource {

    @Context
    private ContainerRequestContext requete;

    @GET
    public Response lister(@QueryParam("nonLues") boolean nonLues) throws SQLException {
        Destinataire moi = moi();
        if (moi == null) {
            return Reponses.erreur(403, "Ce compte n'a pas de notifications");
        }
        return Response.ok(NotificationDao.lister(moi.type(), moi.id(), nonLues)).build();
    }

    @GET
    @Path("/compteur")
    public Response compteur() throws SQLException {
        Destinataire moi = moi();
        if (moi == null) {
            return Reponses.erreur(403, "Ce compte n'a pas de notifications");
        }
        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("nonLues", NotificationDao.compterNonLues(moi.type(), moi.id()));
        return Response.ok(reponse).build();
    }

    @PUT
    @Path("/{id}/lue")
    public Response marquerLue(@PathParam("id") int id) throws SQLException {
        Destinataire moi = moi();
        if (moi == null) {
            return Reponses.erreur(403, "Ce compte n'a pas de notifications");
        }

        if (!NotificationDao.marquerLue(id, moi.type(), moi.id())) {
            return Reponses.erreur(404, "Notification introuvable : " + id);
        }

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("id", id);
        reponse.put("lue", true);
        return Response.ok(reponse).build();
    }

    @PUT
    @Path("/lues")
    public Response toutesLues() throws SQLException {
        Destinataire moi = moi();
        if (moi == null) {
            return Reponses.erreur(403, "Ce compte n'a pas de notifications");
        }

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("marquees", NotificationDao.marquerToutesLues(moi.type(), moi.id()));
        return Response.ok(reponse).build();
    }

    @SuppressWarnings("unchecked")
    private Destinataire moi() {
        Map<String, Object> claims = (Map<String, Object>) requete.getProperty("claims");
        if (claims == null) {
            return null;
        }
        Destinataire destinataire = Destinataire.de(claims);
        return (destinataire == null || destinataire.id() == null) ? null : destinataire;
    }
}