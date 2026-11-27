package cl.huka.backend.repository;

import cl.huka.backend.model.Cabana;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CabanaRepository extends JpaRepository<Cabana, Long> {
    boolean existsByCodigo(String codigo);
}
