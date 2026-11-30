package carmine.pittella.home.repository;

import carmine.pittella.home.model.entity.HashtagEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class HashtagRepository implements PanacheRepository<HashtagEntity> {

    public List<HashtagEntity> findByUtente (Long idUtente) {
        return list("utente.id = ?1 order by hashtag", idUtente);
    }
}
