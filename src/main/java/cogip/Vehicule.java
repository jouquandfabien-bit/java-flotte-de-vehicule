package cogip;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type_vehicule")
public abstract class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_parc")
    private String codeParc;

    @Column(name = "km_revision")
    private int kmRevision;

    @OneToMany(mappedBy = "vehicule", cascade = CascadeType.PERSIST)
    @OrderBy("jour")
    private List<Releve> releves = new ArrayList<>();

    @OneToMany(mappedBy = "vehicule")
    private List<Emprunt> emprunts = new ArrayList<>();

    protected Vehicule() {}

    protected Vehicule(String codeParc, int kmRevision) {
        this.codeParc = codeParc;
        this.kmRevision = kmRevision;
    }

    protected abstract int intervalleRevision();

    public void ajouterReleve(LocalDate jour, int km) {
        if (km < 0) {
            throw new IllegalArgumentException("Compteur négatif : " + km);
        }
        if (!releves.isEmpty()) {
            Releve dernier = releves.get(releves.size() - 1);
            if (!jour.isAfter(dernier.getJour())) {
                throw new IllegalArgumentException("Le jour doit être postérieur au dernier relevé : " + dernier.getJour());
            }
        }
        if (km < compteurCourant()) {
            throw new IllegalArgumentException("Le compteur ne peut pas diminuer : " + compteurCourant() + " -> " + km);
        }
        Releve r = new Releve(this, jour, km);
        releves.add(r);
    }

    public int compteurCourant() {
        if (releves.isEmpty()) {
            return kmRevision;
        }
        return releves.get(releves.size() - 1).getKm();
    }

    public int margeAvantRevision() {
        return kmRevision + intervalleRevision() - compteurCourant();
    }

    public String decision() {
        return margeAvantRevision() <= 0 ? "CONVOQUER" : "OK";
    }

    public List<Releve> getReleves() {
        return List.copyOf(releves);   // consultation seule
    }

    public String getCodeParc() { return codeParc; }
    public Long getId() { return id; }
    public List<Emprunt> getEmprunts() { return emprunts; }
}
