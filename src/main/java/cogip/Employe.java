package cogip;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Employe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String matricule;
    private String nom;

    @OneToMany(mappedBy = "employe")
    private List<Emprunt> emprunts = new ArrayList<>();

    protected Employe() {}

    public Employe(String matricule, String nom) {
        this.matricule = matricule;
        this.nom = nom;
    }

    public String getMatricule() { return matricule; }
    public String getNom() { return nom; }
    public List<Emprunt> getEmprunts() { return emprunts; }
}
