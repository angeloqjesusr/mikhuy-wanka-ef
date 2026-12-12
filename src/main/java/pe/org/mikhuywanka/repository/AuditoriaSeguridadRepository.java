package pe.org.mikhuywanka.repository;

import pe.org.mikhuywanka.model.AuditoriaSeguridad;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditoriaSeguridadRepository extends JpaRepository<AuditoriaSeguridad, Long> {
    List<AuditoriaSeguridad> findTop50ByOrderByFechaEventoDesc();
}
