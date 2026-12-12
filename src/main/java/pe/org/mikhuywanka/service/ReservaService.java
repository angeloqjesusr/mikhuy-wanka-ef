package pe.org.mikhuywanka.service;

import pe.org.mikhuywanka.model.*;
import pe.org.mikhuywanka.repository.DonacionAlimentoRepository;
import pe.org.mikhuywanka.repository.ReservaEntregaRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Servicio transaccional para reservas de comedores populares y confirmación de entregas.
 */
@Service
public class ReservaService {

    private final ReservaEntregaRepository reservaRepository;
    private final DonacionAlimentoRepository donacionRepository;
    private final AuditoriaService auditoriaService;

    public ReservaService(ReservaEntregaRepository reservaRepository,
                          DonacionAlimentoRepository donacionRepository,
                          AuditoriaService auditoriaService) {
        this.reservaRepository = reservaRepository;
        this.donacionRepository = donacionRepository;
        this.auditoriaService = auditoriaService;
    }

    public List<ReservaEntrega> listarSegunRol(Usuario usuario) {
        if (usuario.getRol() == Rol.ADMIN) {
            return reservaRepository.findAllConDetalle();
        } else if (usuario.getRol() == Rol.DONANTE) {
            return reservaRepository.findByDonanteConDetalle(usuario.getId());
        } else {
            return reservaRepository.findByComedorConDetalle(usuario.getId());
        }
    }

    @Transactional
    public ReservaEntrega reservarLote(Long donacionId, Usuario comedor, String observaciones) {
        DonacionAlimento lote = donacionRepository.findByIdForUpdate(donacionId)
                .orElseThrow(() -> new IllegalArgumentException("Lote no encontrado."));

        if (lote.getEstado() != EstadoDonacion.DISPONIBLE) {
            throw new IllegalArgumentException("El lote " + lote.getCodigoLote() + " ya fue reservado, entregado o vencido.");
        }

        if (lote.getFechaVencimiento() != null && lote.getFechaVencimiento().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("El lote " + lote.getCodigoLote() + " ya se encuentra vencido y no puede reservarse por inocuidad alimentaria.");
        }

        lote.setEstado(EstadoDonacion.RESERVADO);
        donacionRepository.save(lote);

        ReservaEntrega reserva = new ReservaEntrega();
        reserva.setCodigoReserva("RES-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        reserva.setDonacion(lote);
        reserva.setComedor(comedor);
        reserva.setEstado(EstadoReserva.PENDIENTE_RECOJO);
        reserva.setObservaciones(observaciones != null && !observaciones.isBlank()
                ? observaciones.trim()
                : "Coordinación de recojo confirmada por " + comedor.getOrganizacion());

        ReservaEntrega guardada = reservaRepository.save(reserva);
        auditoriaService.registrar(comedor.getEmail(), "RESERVAR_LOTE",
                "Reserva " + guardada.getCodigoReserva() + " sobre lote " + lote.getCodigoLote(), "BAJO");
        return guardada;
    }

    @Transactional
    public void confirmarEntrega(Long reservaId, Usuario usuarioActual) {
        ReservaEntrega reserva = reservaRepository.findByIdConDetalle(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada."));

        boolean autorizado = usuarioActual.getRol() == Rol.ADMIN
                || reserva.getDonacion().getDonante().getId().equals(usuarioActual.getId())
                || reserva.getComedor().getId().equals(usuarioActual.getId());

        if (!autorizado) {
            auditoriaService.registrar(usuarioActual.getEmail(), "BLOQUEO_IDOR",
                    "Intento no autorizado de confirmar entrega " + reserva.getCodigoReserva(), "ALTO");
            throw new AccessDeniedException("No tiene autorización para confirmar esta entrega.");
        }

        if (reserva.getEstado() != EstadoReserva.PENDIENTE_RECOJO) {
            throw new IllegalArgumentException("Solo se puede confirmar la entrega de una reserva en estado PENDIENTE_RECOJO.");
        }

        reserva.setEstado(EstadoReserva.ENTREGADO);
        reserva.setFechaEntrega(LocalDateTime.now());
        reserva.getDonacion().setEstado(EstadoDonacion.ENTREGADO);
        donacionRepository.save(reserva.getDonacion());
        reservaRepository.save(reserva);

        auditoriaService.registrar(usuarioActual.getEmail(), "ENTREGA_CONFIRMADA",
                "Entrega completada " + reserva.getCodigoReserva() + " (" + reserva.getDonacion().getCantidadKg() + " kg).", "BAJO");
    }

    @Transactional
    public void cancelarReserva(Long reservaId, Usuario usuarioActual) {
        ReservaEntrega reserva = reservaRepository.findByIdConDetalle(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada."));

        boolean autorizado = usuarioActual.getRol() == Rol.ADMIN
                || reserva.getComedor().getId().equals(usuarioActual.getId());

        if (!autorizado) {
            auditoriaService.registrar(usuarioActual.getEmail(), "BLOQUEO_IDOR",
                    "Intento no autorizado de cancelar reserva " + reserva.getCodigoReserva(), "ALTO");
            throw new AccessDeniedException("No tiene autorización para cancelar esta reserva.");
        }

        if (reserva.getEstado() != EstadoReserva.PENDIENTE_RECOJO) {
            throw new IllegalArgumentException("Solo se pueden cancelar reservas en estado PENDIENTE_RECOJO.");
        }

        reserva.setEstado(EstadoReserva.CANCELADO);
        reserva.getDonacion().setEstado(EstadoDonacion.DISPONIBLE);
        donacionRepository.save(reserva.getDonacion());
        reservaRepository.save(reserva);

        auditoriaService.registrar(usuarioActual.getEmail(), "RESERVA_CANCELADA",
                "Reserva cancelada " + reserva.getCodigoReserva() + "; lote liberado nuevamente.", "MEDIO");
    }
}
