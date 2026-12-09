package cogip;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicule_id", nullable = false)
    private Vehicule vehicule;

    private LocalDate jour;

    protected Emprunt() {}

    public Emprunt(Employe employe, Vehicule vehicule, LocalDate jour) {
        this.employe = employe;
        this.vehicule = vehicule;
        this.jour = jour;
        employe.getEmprunts().add(this);
        vehicule.getEmprunts().add(this);
    }

    public Employe getEmploye() { return employe; }
    public Vehicule getVehicule() { return vehicule; }
    public LocalDate getJour() { return jour; }
}
