package carmine.pittella.home.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "hashtag")
public class HashtagEntity {

    @Id
    @Column(name = "id_hashtag")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "hashtag_seq")
    @SequenceGenerator(name = "hashtag_seq", sequenceName = "seq_hashtag", allocationSize = 50)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utente", nullable = false)
    private UtenteEntity utente;

    @Column(name = "hashtag", nullable = false, length = 50)
    private String hashtag;

    public HashtagEntity (UtenteEntity utente, String hashtag) {
        this.utente = utente;
        this.hashtag = hashtag;
    }
}
