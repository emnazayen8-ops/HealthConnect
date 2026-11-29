package app;

import dao.NotificationDao;

import java.util.List;
import java.util.Map;

public class NotificationsMain {

    public static void main(String[] args) throws Exception {
        String type = "MEDECIN";
        String id = "MED002";

        List<Map<String, Object>> avant = NotificationDao.lister(type, id, true);
        System.out.println("Notifications non lues de " + id + " : " + avant.size());

        if (avant.isEmpty()) {
            System.out.println("Rien a marquer.");
            return;
        }

        int premiere = ((Number) avant.get(0).get("id")).intValue();

        boolean intrus = NotificationDao.marquerLue(premiere, "MEDECIN", "MED001");
        System.out.println("MED001 essaie de marquer la notification " + premiere + " : " + intrus);

        boolean ok = NotificationDao.marquerLue(premiere, type, id);
        System.out.println(id + " marque la notification " + premiere + " comme lue : " + ok);

        System.out.println("Non lues apres : " + NotificationDao.lister(type, id, true).size());
    }
}