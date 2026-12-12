package pe.org.mikhuywanka.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import pe.org.mikhuywanka.model.*;
import pe.org.mikhuywanka.repository.DonacionAlimentoRepository;
import pe.org.mikhuywanka.repository.ReservaEntregaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaEntregaRepository reservaRepository;

    @Mock
    private DonacionAlimentoRepository donacionRepository;

    @Mock
    private AuditoriaService auditoriaService;

    @InjectMocks
    private ReservaService reservaService;

    private Usuario donante;
    private Usuario comedor;
    private Usuario otroComedor;
    private DonacionAlimento lote;
    private ReservaEntrega reserva;

    @BeforeEach
    void setUp() {
        donante = new Usuario();
        donante.setId(10L);
        donante.setEmail("donante@mikhuywanka.pe");
        donante.setRol(Rol.DONANTE);

        comedor = new Usuario();
        comedor.setId(30L);
        comedor.setEmail("comedor@mikhuywanka.pe");
        comedor.setOrganizacion("Comedor Virgen de Cocharcas");
        comedor.setRol(Rol.COMEDOR);

        otroComedor = new Usuario();
        otroComedor.setId(40L);
        otroComedor.setEmail("otrocomedor@mikhuywanka.pe");
        otroComedor.setRol(Rol.COMEDOR);

        lote = new DonacionAlimento();
        lote.setId(100L);
        lote.setCodigoLote("MW-RES01");
        lote.setCantidadKg(new BigDecimal("15.00"));
        lote.setFechaVencimiento(LocalDate.now().plusDays(1));
        lote.setEstado(EstadoDonacion.DISPONIBLE);
        lote.setDonante(donante);

        reserva = new ReservaEntrega();
        reserva.setId(500L);
        reserva.setCodigoReserva("RES-ABC123");
        reserva.setDonacion(lote);
        reserva.setComedor(comedor);
        reserva.setEstado(EstadoReserva.PENDIENTE_RECOJO);
    }

    @Test
    void reservarLoteDisponibleCambiaEstadoYCreaReserva() {
        when(donacionRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(lote));
        when(reservaRepository.save(any(ReservaEntrega.class))).thenAnswer(inv -> inv.getArgument(0));

        ReservaEntrega guardada = reservaService.reservarLote(100L, comedor, "Recojo 3pm");

        assertEquals(EstadoDonacion.RESERVADO, lote.getEstado());
        assertEquals(EstadoReserva.PENDIENTE_RECOJO, guardada.getEstado());
        assertEquals("Recojo 3pm", guardada.getObservaciones());
        verify(auditoriaService).registrar(eq("comedor@mikhuywanka.pe"), eq("RESERVAR_LOTE"), contains("MW-RES01"), eq("BAJO"));
    }

    @Test
    void reservarLoteVencidoEsRechazadoPorInocuidad() {
        lote.setFechaVencimiento(LocalDate.now().minusDays(1));
        when(donacionRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(lote));

        assertThrows(IllegalArgumentException.class,
                () -> reservaService.reservarLote(100L, comedor, null));

        verify(reservaRepository, never()).save(any());
    }

    @Test
    void confirmarEntregaRechazaReservaCancelada() {
        reserva.setEstado(EstadoReserva.CANCELADO);
        when(reservaRepository.findByIdConDetalle(500L)).thenReturn(Optional.of(reserva));

        assertThrows(IllegalArgumentException.class,
                () -> reservaService.confirmarEntrega(500L, donante));

        verify(reservaRepository, never()).save(any());
    }

    @Test
    void confirmarEntregaBloqueaTerceroNoAutorizadoYRegistraIdor() {
        when(reservaRepository.findByIdConDetalle(500L)).thenReturn(Optional.of(reserva));

        assertThrows(AccessDeniedException.class,
                () -> reservaService.confirmarEntrega(500L, otroComedor));

        verify(auditoriaService).registrar(eq("otrocomedor@mikhuywanka.pe"), eq("BLOQUEO_IDOR"), contains("RES-ABC123"), eq("ALTO"));
    }

    @Test
    void cancelarReservaImpideDobleCancelacion() {
        reserva.setEstado(EstadoReserva.CANCELADO);
        when(reservaRepository.findByIdConDetalle(500L)).thenReturn(Optional.of(reserva));

        assertThrows(IllegalArgumentException.class,
                () -> reservaService.cancelarReserva(500L, comedor));

        verify(donacionRepository, never()).save(any());
    }
}
