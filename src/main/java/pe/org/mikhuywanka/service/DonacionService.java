package pe.org.mikhuywanka.service;

import pe.org.mikhuywanka.model.DonacionAlimento;
import pe.org.mikhuywanka.model.EstadoDonacion;
import pe.org.mikhuywanka.model.Rol;
import pe.org.mikhuywanka.model.Usuario;
import pe.org.mikhuywanka.repository.DonacionAlimentoRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Capa de servicio para la gestión CRUD de lotes alimentarios.
 * Aplica validación de propiedad anti-IDOR y cálculo automático de impacto social.
 */
@Service
public class DonacionService {

    private final DonacionAlimentoRepository donacionRepository;
    private final AuditoriaService auditoriaService;

    public DonacionService(DonacionAlimentoRepository donacionRepository,
                           AuditoriaService auditoriaService) {
        this.donacionRepository = donacionRepository;
        this.auditoriaService = auditoriaService;
    }

    public List<DonacionAlimento> buscarConFiltros(String distrito, String categoria, EstadoDonacion estado) {
        return donacionRepository.buscarConFiltros(distrito, categoria, estado);
    }

    public List<DonacionAlimento> listarDisponibles() {
        return donacionRepository.findDisponiblesConDonante();
    }

    public DonacionAlimento obtenerPorId(Long id) {
        return donacionRepository.findByIdWithDonante(id)
                .orElseThrow(() -> new IllegalArgumentException("Lote de donación no encontrado."));
    }

    public DonacionAlimento obtenerParaEdicion(Long id, Usuario usuarioActual) {
        DonacionAlimento lote = obtenerPorId(id);
        validarPropiedadAntiIdor(lote, usuarioActual, "ACCEDER_EDICION_DONACION");
        if (lote.getEstado() == EstadoDonacion.ENTREGADO) {
            throw new IllegalArgumentException("No se puede editar un lote ya entregado por trazabilidad social.");
        }
        return lote;
    }

    @Transactional
    public DonacionAlimento crearLote(DonacionAlimento lote, Usuario donante) {
        String codigo = "MW-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        lote.setCodigoLote(codigo);
        lote.setDonante(donante);
        lote.setEstado(EstadoDonacion.DISPONIBLE);
        lote.setRacionesEstimadas(calcularRaciones(lote.getCantidadKg()));
        DonacionAlimento guardado = donacionRepository.save(lote);
        auditoriaService.registrar(donante.getEmail(), "CREAR_DONACION",
                "Lote publicado " + codigo + " (" + lote.getTitulo() + " - " + lote.getCantidadKg() + " kg).", "BAJO");
        return guardado;
    }

    @Transactional
    public DonacionAlimento actualizarLote(Long id, DonacionAlimento datos, Usuario usuarioActual) {
        DonacionAlimento existente = obtenerPorId(id);
        validarPropiedadAntiIdor(existente, usuarioActual, "EDITAR_DONACION");

        if (existente.getEstado() == EstadoDonacion.ENTREGADO) {
            throw new IllegalArgumentException("No se puede modificar un lote ya entregado por trazabilidad social.");
        }

        existente.setTitulo(datos.getTitulo());
        existente.setCategoria(datos.getCategoria());
        existente.setDescripcion(datos.getDescripcion());
        existente.setCantidadKg(datos.getCantidadKg());
        existente.setRacionesEstimadas(calcularRaciones(datos.getCantidadKg()));
        existente.setFechaVencimiento(datos.getFechaVencimiento());
        existente.setDistrito(datos.getDistrito());
        existente.setDireccionRecojo(datos.getDireccionRecojo());

        DonacionAlimento actualizado = donacionRepository.save(existente);
        auditoriaService.registrar(usuarioActual.getEmail(), "ACTUALIZAR_DONACION",
                "Lote actualizado " + existente.getCodigoLote() + " (" + existente.getCantidadKg() + " kg).", "BAJO");
        return actualizado;
    }

    @Transactional
    public void eliminarLote(Long id, Usuario usuarioActual) {
        DonacionAlimento existente = obtenerPorId(id);
        validarPropiedadAntiIdor(existente, usuarioActual, "ELIMINAR_DONACION");

        if (existente.getEstado() == EstadoDonacion.ENTREGADO) {
            throw new IllegalArgumentException("No se puede eliminar un lote ya entregado por trazabilidad social.");
        }
        if (existente.getEstado() == EstadoDonacion.RESERVADO) {
            throw new IllegalArgumentException("No se puede eliminar un lote con una reserva pendiente de recojo. Primero debe cancelarse la reserva.");
        }
        String codigo = existente.getCodigoLote();
        donacionRepository.delete(existente);
        auditoriaService.registrar(usuarioActual.getEmail(), "ELIMINAR_DONACION",
                "Lote eliminado " + codigo + ".", "MEDIO");
    }

    @Transactional
    @Scheduled(fixedDelay = 3600000)
    public int marcarLotesVencidos() {
        return donacionRepository.marcarLotesVencidos(LocalDate.now());
    }

    /**
     * Contramedida contra vulnerabilidad IDOR (Insecure Direct Object Reference):
     * Garantiza que un DONANTE solo pueda modificar o eliminar sus propios lotes.
     */
    private void validarPropiedadAntiIdor(DonacionAlimento lote, Usuario usuarioActual, String accion) {
        boolean esAdmin = usuarioActual.getRol() == Rol.ADMIN;
        boolean esPropietario = lote.getDonante().getId().equals(usuarioActual.getId());
        if (!esAdmin && !esPropietario) {
            auditoriaService.registrar(usuarioActual.getEmail(), "BLOQUEO_IDOR",
                    "Intento no autorizado de " + accion + " sobre lote ajeno " + lote.getCodigoLote(), "ALTO");
            throw new AccessDeniedException("Acceso denegado: no tiene permisos sobre este lote de donación.");
        }
    }

    public int calcularRaciones(BigDecimal kg) {
        if (kg == null) return 0;
        // Estándar nutricional FAO/MIDIS: ~400 g por ración solidaria (2.5 raciones por kg)
        return kg.multiply(BigDecimal.valueOf(2.5)).setScale(0, RoundingMode.HALF_UP).intValue();
    }

    public BigDecimal totalKgRescatados() {
        return donacionRepository.sumarKgRescatados();
    }

    public long totalRacionesRescatadas() {
        return donacionRepository.sumarRacionesRescatadas();
    }

    public BigDecimal totalCo2EvitadoKg() {
        // Factor ambiental FAO: 1 kg de alimento rescatado evita ~2.5 kg de CO2e
        return totalKgRescatados().multiply(BigDecimal.valueOf(2.5)).setScale(1, RoundingMode.HALF_UP);
    }

    public long contarDisponibles() {
        return donacionRepository.countByEstado(EstadoDonacion.DISPONIBLE);
    }
}
