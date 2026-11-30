package securite;

import dao.JournalDao;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;
import rest.Reponses;
import java.util.Set;

import java.util.Map;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class FiltreSecurite implements ContainerRequestFilter {
    private static final Set<String> SOUS_RESSOURCES_PATIENT =
            Set.of("analyses", "radiologies", "prescriptions");

    @Override
    public void filter(ContainerRequestContext ctx) {
        String chemin = ctx.getUriInfo().getPath();
        while (chemin.startsWith("/")) {
            chemin = chemin.substring(1);
        }
        String methode = ctx.getMethod();

        // Seule route publique : la connexion
        if (chemin.equals("auth/login")) {
            return;
        }

        // 1. AUTHENTIFICATION : le jeton est-il present et valide ?
        String entete = ctx.getHeaderString("Authorization");
        if (entete == null || !entete.startsWith("Bearer ")) {
            ctx.abortWith(Reponses.erreur(401, "Authentification requise : jeton manquant"));
            return;
        }

        Map<String, Object> claims = JwtService.verifier(entete.substring(7).trim());
        if (claims == null) {
            ctx.abortWith(Reponses.erreur(401, "Jeton invalide ou expire"));
            return;
        }

        // 2. AUTORISATION : le role a-t-il le droit ?
        String role = String.valueOf(claims.get("role"));
        String[] segments = chemin.split("/");
        boolean permis = autorise(role, methode, segments, claims, ctx);

        // 3. TRACABILITE : on note l'acces a un dossier patient
        String patientCible = (segments.length >= 2 && segments[0].equals("patients")) ? segments[1] : null;
        String action = (permis ? "" : "REFUSE ") + methode + " /" + chemin;
        journaliser(claims, patientCible, action);

        if (!permis) {
            ctx.abortWith(Reponses.erreur(403, "Acces interdit pour le role " + role));
            return;
        }

        ctx.setProperty("claims", claims);
    }

    private boolean autorise(String role, String methode, String[] s,
                             Map<String, Object> claims, ContainerRequestContext ctx) {
        String ressource = s[0];

        if (ressource.equals("moi")) {
            return methode.equals("GET") && s.length == 1;
        }

        if (ressource.equals("notifications")) {
            boolean roleAvecNotifications = role.equals("PATIENT") || role.equals("MEDECIN")
                    || role.equals("PHARMACIEN") || role.equals("LABORANTIN")
                    || role.equals("RADIOLOGUE");
            return roleAvecNotifications && (methode.equals("GET") || methode.equals("PUT"));
        }

        switch (role) {
            case "PATIENT":
                if (!ressource.equals("patients") || !methode.equals("GET")) {
                    return false;
                }
                if (s.length < 2 || s.length > 3) {
                    return false;
                }
                if (s.length == 3 && !SOUS_RESSOURCES_PATIENT.contains(s[2])) {
                    return false;
                }
                return s[1].equals(claims.get("patientId"));

            case "MEDECIN":
                if (ressource.equals("patients")) {
                    if (methode.equals("POST")) {
                        return s.length == 1;
                    }
                    return methode.equals("GET") || methode.equals("PUT");
                }
                if (ressource.equals("consultations")) {
                    if (methode.equals("POST")) {
                        return s.length == 1;
                    }
                    return methode.equals("PUT") && s.length == 3 && s[2].equals("diagnostic");
                }
                return ressource.equals("prescriptions") && methode.equals("POST") && s.length == 1;

            case "PHARMACIEN":
                if (!ressource.equals("prescriptions")) {
                    return false;
                }
                if (methode.equals("GET") && s.length == 1) {
                    String demandee = ctx.getUriInfo().getQueryParameters().getFirst("pharmacie");
                    return demandee != null && demandee.equals(claims.get("pharmacieId"));
                }
                return methode.equals("PUT") && s.length == 3 && s[2].equals("statut");

            case "LABORANTIN":
                return ressource.equals("laboratoire") && s.length == 2
                        && ((methode.equals("GET")
                        && (s[1].equals("demandes") || s[1].equals("historique")))
                        || (methode.equals("POST") && s[1].equals("resultats")));

            case "RADIOLOGUE":
                return ressource.equals("radiologie") && s.length == 2
                        && ((methode.equals("GET")
                        && (s[1].equals("demandes") || s[1].equals("historique")))
                        || (methode.equals("POST") && s[1].equals("comptes-rendus")));

            case "ADMIN":
                return methode.equals("GET") && s.length == 1
                        && (ressource.equals("journal") || ressource.equals("statistiques"));

            default:
                return false;
        }
    }

    private void journaliser(Map<String, Object> claims, String patientId, String action) {
        if (patientId == null) {
            return;
        }
        try {
            int utilisateurId = ((Number) claims.get("uid")).intValue();
            JournalDao.enregistrer(utilisateurId, patientId, action);
        } catch (Exception e) {
            System.out.println("[SECURITE] journal non enregistre : " + e.getMessage());
        }
    }
}