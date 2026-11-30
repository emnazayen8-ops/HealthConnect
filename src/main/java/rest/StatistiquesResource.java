package rest;

import dao.StatistiquesDao;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;

@Path("/statistiques")
@Produces(MediaType.APPLICATION_JSON)
public class StatistiquesResource {

    @GET
    public Response statistiques() throws SQLException {
        return Response.ok(StatistiquesDao.calculer()).build();
    }
}