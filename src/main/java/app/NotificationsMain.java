package app;

import dao.Destinataire;
import dao.NotificationDao;
import dao.Utilisateur;
import dao.UtilisateurDao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NotificationsMain {

    private static int reussis = 0;
    private static int total = 0;

    public static void main(String[] args) throws Exception {
        List<Utilisateur> utilisateurs = UtilisateurDao.tous();
        List<Destinataire> destinataires = new ArrayList<>();

        System.out.println("=== Preparation : une notification de test pour chaque compte ===");
        for (Utilisateur u : utilisateurs) {
            Destinataire d = Destinataire.de(u);

            if (d == null || d.id() == null) {
                System.out.println("(pas de notifications pour " + u.login() + ", role " + u.role() + ")");
                continue;
            }
            NotificationDao.creer(d.type(), d.id(), "test", "Notification de test pour " + u.login());
            destinataires.add(d);
            System.out.println("Notification creee pour " + u.login() + " -> " + d.type() + " " + d.id());
        }

        System.out.println();
        System.out.println("=== Verifications pour chaque compte ===");
        for (Utilisateur u : utilisateurs) {
            Destinataire d = Destinataire.de(u);
            if (d == null || d.id() == null) {
                continue;
            }

            List<Map<String, Object>> avant = NotificationDao.lister(d.type(), d.id(), true);
            verifier(u.login() + " : a au moins une notification non lue", !avant.isEmpty());
            if (avant.isEmpty()) {
                continue;
            }

            int id = ((Number) avant.get(0).get("id")).intValue();

            Destinataire autre = autreQue(d, destinataires);
            if (autre != null) {
                boolean refuse = !NotificationDao.marquerLue(id, autre.type(), autre.id());
                verifier(u.login() + " : " + autre.type() + " " + autre.id()
                        + " ne peut PAS la marquer lue", refuse);
            }

            boolean marquee = NotificationDao.marquerLue(id, d.type(), d.id());
            verifier(u.login() + " : le destinataire la marque lue", marquee);

            int apres = NotificationDao.lister(d.type(), d.id(), true).size();
            verifier(u.login() + " : le compteur passe de " + avant.size() + " a " + apres,
                    apres == avant.size() - 1);
        }

        System.out.println();
        System.out.println("Resultat : " + reussis + " verification(s) reussie(s) sur " + total);
        System.out.println("Pour nettoyer : DELETE FROM notification WHERE type = 'test';");
    }

    private static Destinataire autreQue(Destinataire d, List<Destinataire> liste) {
        for (Destinataire x : liste) {
            if (!x.equals(d)) {
                return x;
            }
        }
        return null;
    }

    private static void verifier(String intitule, boolean condition) {
        total++;
        if (condition) {
            reussis++;
        }
        System.out.println((condition ? "  OK     " : "  ECHEC  ") + intitule);
    }
}