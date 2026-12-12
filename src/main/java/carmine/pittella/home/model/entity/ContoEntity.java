package carmine.pittella.home.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "conto")
public class ContoEntity {

    @Id
    @Column(name = "id_conto")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "conto_seq")
    @SequenceGenerator(name = "conto_seq", sequenceName = "seq_conto", allocationSize = 50)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utente", nullable = false)
    private UtenteEntity utente;

    @Column(name = "descrizione", nullable = false, length = 50)
    private String descrizione;

    public ContoEntity (UtenteEntity utente, String descrizione) {
        this.utente = utente;
        this.descrizione = descrizione;
    }
}
