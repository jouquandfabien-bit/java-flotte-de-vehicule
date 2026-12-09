package cogip;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {
        SessionFactory sf = new Configuration()
            .addAnnotatedClass(Vehicule.class)
            .addAnnotatedClass(VoitureThermique.class)
            .addAnnotatedClass(VoitureElectrique.class)
            .addAnnotatedClass(UtilitaireThermique.class)
            .addAnnotatedClass(TrottinetteElectrique.class)
            .addAnnotatedClass(Releve.class)
            .addAnnotatedClass(Employe.class)
            .addAnnotatedClass(Emprunt.class)
            .buildSessionFactory();

        // 1) Insertion (une seule fois, si la base est vide)
        try (Session s = sf.openSession()) {
            Long nb = s.createQuery("select count(v) from Vehicule v", Long.class).getSingleResult();
            if (nb == 0) {
                inserer(s);
                System.out.println("Données insérées.");
            } else {
                System.out.println("Base déjà remplie : insertion ignorée.");
            }
        }

        // 2) Lectures dans une NOUVELLE session
        try (Session s = sf.openSession()) {
            var liste = s.createQuery(
                "select v from Vehicule v order by v.codeParc", Vehicule.class).list();

            System.out.println();
            System.out.println("=== ÉTAT DU PARC ===");
            for (Vehicule v : liste) {
                System.out.printf("%-10s %-24s compteur=%-6d marge=%-6d %s%n",
                    v.getCodeParc(), v.getClass().getSimpleName(),
                    v.compteurCourant(), v.margeAvantRevision(), v.decision());
            }

            System.out.println();
            System.out.println("=== BILAN JAVA ===");
            System.out.printf("%-10s | %-10s | %-16s%n", "code_parc", "nb_releves", "compteur_courant");
            for (Vehicule v : liste) {
                System.out.printf("%-10s | %10d | %16d%n",
                    v.getCodeParc(), v.getReleves().size(), v.compteurCourant());
            }
        }

        sf.close();
    }

    private static void inserer(Session s) {
        Transaction tx = s.beginTransaction();
        try {
            Vehicule vt = new VoitureThermique("CG-101-AA", 30_000);
            Vehicule ve = new VoitureElectrique("CG-202-BB", 40_000);
            Vehicule ut = new UtilitaireThermique("CG-303-CC", 10_000);
            Vehicule te = new TrottinetteElectrique("TR-004", 1_000);

            vt.ajouterReleve(LocalDate.of(2026, 3, 2), 44_920);
            vt.ajouterReleve(LocalDate.of(2026, 3, 3), 45_000);
            ve.ajouterReleve(LocalDate.of(2026, 3, 2), 59_900);
            ve.ajouterReleve(LocalDate.of(2026, 3, 3), 59_960);
            te.ajouterReleve(LocalDate.of(2026, 3, 2), 1_996);
            te.ajouterReleve(LocalDate.of(2026, 3, 3), 2_004);

            s.persist(vt);
            s.persist(ve);
            s.persist(ut);
            s.persist(te);

            Employe nora = new Employe("E17", "Nora Lopez");
            Employe yan = new Employe("E24", "Yan Martin");
            s.persist(nora);
            s.persist(yan);

            s.persist(new Emprunt(nora, vt, LocalDate.of(2026, 2, 27)));
            s.persist(new Emprunt(nora, vt, LocalDate.of(2026, 3, 2)));
            s.persist(new Emprunt(yan, te, LocalDate.of(2026, 3, 2)));
            s.persist(new Emprunt(nora, te, LocalDate.of(2026, 3, 3)));

            tx.commit();
        } catch (RuntimeException e) {
            tx.rollback();
            throw e;
        }
    }
}
