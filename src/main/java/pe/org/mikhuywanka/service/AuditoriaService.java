package pe.org.mikhuywanka.service;

import pe.org.mikhuywanka.model.AuditoriaSeguridad;
import pe.org.mikhuywanka.repository.AuditoriaSeguridadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditoriaService {

    private final AuditoriaSeguridadRepository auditoriaRepository;

    public AuditoriaService(AuditoriaSeguridadRepository auditoriaRepository) {
        this.auditoriaRepository = auditoriaRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(String email, String tipoEvento, String detalle, String nivelRiesgo) {
        auditoriaRepository.save(new AuditoriaSeguridad(email, tipoEvento, detalle, nivelRiesgo));
    }

    public List<AuditoriaSeguridad> listarRecientes() {
        return auditoriaRepository.findTop50ByOrderByFechaEventoDesc();
    }
}
