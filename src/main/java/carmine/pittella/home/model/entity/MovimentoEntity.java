package carmine.pittella.home.model.entity;

import carmine.pittella.home.model.enums.TipologiaEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "movimento")
public class MovimentoEntity {

    @Id
    @Column(name = "id_movimento")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "movimento_seq")
    @SequenceGenerator(name = "movimento_seq", sequenceName = "seq_movimento", allocationSize = 50)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utente", nullable = false)
    private UtenteEntity utente;

    @Column(name = "data", nullable = false)
    private LocalDate data;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipologia", nullable = false, length = 10)
    private TipologiaEnum tipologia;

    @Column(name = "titolo", nullable = false, length = 100)
    private String titolo;

    @Column(name = "importo", nullable = false, precision = 12, scale = 2)
    private BigDecimal importo;

    @Column(name = "commento")
    private String commento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_conto", nullable = false)
    private ContoEntity conto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria")
    private CategoriaEntity categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_hashtag")
    private HashtagEntity hashtag;
}
