package carmine.pittella.home.repository;

import carmine.pittella.home.model.entity.ContoEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class ContoRepository implements PanacheRepository<ContoEntity> {

    public List<ContoEntity> findByUtente (Long idUtente) {
        return list("utente.id = ?1 order by descrizione", idUtente);
    }
}
