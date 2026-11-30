package rest;

import dao.DossierDao;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

@Path("/moi")
@Produces(MediaType.APPLICATION_JSON)
public class MoiResource {

    @Context
    private ContainerRequestContext requete;

    @GET
    public Response moi() throws SQLException {
        Map<String, Object> claims = Contexte.claims(requete);
        String role = Contexte.claim(requete, "role");

        String reference = null;
        if (role != null) {
            switch (role) {
                case "PATIENT":
                    reference = Contexte.claim(requete, "patientId");
                    break;
                case "MEDECIN":
                    reference = Contexte.claim(requete, "medecinId");
                    break;
                case "PHARMACIEN":
                    reference = Contexte.claim(requete, "pharmacieId");
                    break;
                case "LABORANTIN":
                    reference = Contexte.claim(requete, "laboratoireId");
                    break;
                case "RADIOLOGUE":
                    reference = Contexte.claim(requete, "centreId");
                    break;
                default:
                    break;
            }
        }

        String nom = DossierDao.nomAffiche(role, reference);
        if (nom == null) {
            nom = "ADMIN".equals(role) ? "Administration" : String.valueOf(claims.get("sub"));
        }

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("login", claims.get("sub"));
        reponse.put("role", role);
        reponse.put("nom", nom);
        reponse.put("reference", reference);
        reponse.put("expireLe", claims.get("exp"));
        return Response.ok(reponse).build();
    }
}