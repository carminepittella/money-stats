package carmine.pittella.home.repository;

import carmine.pittella.home.model.entity.CategoriaEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class CategoriaRepository implements PanacheRepository<CategoriaEntity> {

    public List<CategoriaEntity> findByUtente (Long idUtente) {
        return list("utente.id = ?1 order by categoria", idUtente);
    }
}
