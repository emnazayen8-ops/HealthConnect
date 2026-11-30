package choregraphie;

public class BusPlateforme {

    public static final BusEvenements BUS = creer();

    private static BusEvenements creer() {
        BusEvenements bus = new BusEvenements();
        bus.abonner("RESULTAT_CRITIQUE", new ReactionMedecin());
        bus.abonner("RESULTAT_CRITIQUE", new ReactionPatient());
        bus.abonner("RESULTAT_CRITIQUE", new ReactionPharmacie("PH001"));
        bus.abonner("RESULTAT_CRITIQUE", new ReactionJournal());
        return bus;
    }
}