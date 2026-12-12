package carmine.pittella.home.repository;

import carmine.pittella.home.model.entity.UtenteEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class UtenteRepository implements PanacheRepository<UtenteEntity> {

    public Optional<UtenteEntity> findByUsername (String username) {
        return find("username", username).firstResultOptional();
    }

    public boolean existsByUsername (String username) {
        return count("username", username) > 0;
    }

    public List<UtenteEntity> findAllSorted () {
        return list("order by cognome, nome");
    }
}
