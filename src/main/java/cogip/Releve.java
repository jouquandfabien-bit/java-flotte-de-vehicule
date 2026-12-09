package cogip;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Releve {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicule_id", nullable = false)
    private Vehicule vehicule;

    private LocalDate jour;
    private int km;

    protected Releve() {}

    public Releve(Vehicule vehicule, LocalDate jour, int km) {
        this.vehicule = vehicule;
        this.jour = jour;
        this.km = km;
    }

    public LocalDate getJour() { return jour; }
    public int getKm() { return km; }
    public Vehicule getVehicule() { return vehicule; }
}
