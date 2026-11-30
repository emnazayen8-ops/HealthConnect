package rest;

import jakarta.ws.rs.container.ContainerRequestContext;

import java.util.Map;

public class Contexte {

    @SuppressWarnings("unchecked")
    public static Map<String, Object> claims(ContainerRequestContext requete) {
        Object valeur = requete.getProperty("claims");
        return valeur == null ? Map.of() : (Map<String, Object>) valeur;
    }

    public static String claim(ContainerRequestContext requete, String cle) {
        Object valeur = claims(requete).get(cle);
        return valeur == null ? null : valeur.toString();
    }
}