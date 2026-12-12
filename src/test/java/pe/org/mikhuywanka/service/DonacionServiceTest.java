package pe.org.mikhuywanka.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import pe.org.mikhuywanka.model.DonacionAlimento;
import pe.org.mikhuywanka.model.EstadoDonacion;
import pe.org.mikhuywanka.model.Rol;
import pe.org.mikhuywanka.model.Usuario;
import pe.org.mikhuywanka.repository.DonacionAlimentoRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DonacionServiceTest {

    @Mock
    private DonacionAlimentoRepository donacionRepository;

    @Mock
    private AuditoriaService auditoriaService;

    @InjectMocks
    private DonacionService donacionService;

    private Usuario donantePropietario;
    private Usuario otroDonante;
    private Usuario admin;
    private DonacionAlimento lote;

    @BeforeEach
    void setUp() {
        donantePropietario = new Usuario();
        donantePropietario.setId(10L);
        donantePropietario.setEmail("donante@mikhuywanka.pe");
        donantePropietario.setRol(Rol.DONANTE);

        otroDonante = new Usuario();
        otroDonante.setId(20L);
        otroDonante.setEmail("otro@mikhuywanka.pe");
        otroDonante.setRol(Rol.DONANTE);

        admin = new Usuario();
        admin.setId(1L);
        admin.setEmail("admin@mikhuywanka.pe");
        admin.setRol(Rol.ADMIN);

        lote = new DonacionAlimento();
        lote.setId(100L);
        lote.setCodigoLote("MW-TEST01");
        lote.setTitulo("Pan integral del día");
        lote.setCategoria("Panadería y Horno");
        lote.setDescripcion("Bolsas selladas listas para consumo inmediato.");
        lote.setCantidadKg(new BigDecimal("10.00"));
        lote.setFechaVencimiento(LocalDate.now().plusDays(1));
        lote.setDistrito("Huancayo Cercado");
        lote.setDireccionRecojo("Jr. Ancash 480");
        lote.setEstado(EstadoDonacion.DISPONIBLE);
        lote.setDonante(donantePropietario);
    }

    @Test
    void calcularRacionesYCo2SigueEstandarFao() {
        assertEquals(25, donacionService.calcularRaciones(new BigDecimal("10.00")));
        assertEquals(0, donacionService.calcularRaciones(null));

        when(donacionRepository.sumarKgRescatados()).thenReturn(new BigDecimal("40.00"));
        assertEquals(new BigDecimal("100.0"), donacionService.totalCo2EvitadoKg());
    }

    @Test
    void crearLoteAsignaCodigoEstadoRacionesYAudita() {
        when(donacionRepository.save(any(DonacionAlimento.class))).thenAnswer(inv -> inv.getArgument(0));

        DonacionAlimento creado = donacionService.crearLote(lote, donantePropietario);

        assertNotNull(creado.getCodigoLote());
        assertTrue(creado.getCodigoLote().startsWith("MW-"));
        assertEquals(EstadoDonacion.DISPONIBLE, creado.getEstado());
        assertEquals(25, creado.getRacionesEstimadas());
        verify(auditoriaService).registrar(eq("donante@mikhuywanka.pe"), eq("CREAR_DONACION"), anyString(), eq("BAJO"));
    }

    @Test
    void obtenerParaEdicionBloqueaIdorYRegistraAuditoria() {
        when(donacionRepository.findByIdWithDonante(100L)).thenReturn(Optional.of(lote));

        assertThrows(AccessDeniedException.class,
                () -> donacionService.obtenerParaEdicion(100L, otroDonante));

        verify(auditoriaService).registrar(eq("otro@mikhuywanka.pe"), eq("BLOQUEO_IDOR"), contains("MW-TEST01"), eq("ALTO"));
    }

    @Test
    void eliminarLoteBloqueaIdorYRegistraAuditoria() {
        when(donacionRepository.findByIdWithDonante(100L)).thenReturn(Optional.of(lote));

        assertThrows(AccessDeniedException.class,
                () -> donacionService.eliminarLote(100L, otroDonante));

        verify(donacionRepository, never()).delete(any());
        verify(auditoriaService).registrar(eq("otro@mikhuywanka.pe"), eq("BLOQUEO_IDOR"), contains("ELIMINAR_DONACION"), eq("ALTO"));
    }

    @Test
    void eliminarLoteImpideBorrarLotesReservadosOEntregados() {
        lote.setEstado(EstadoDonacion.RESERVADO);
        when(donacionRepository.findByIdWithDonante(100L)).thenReturn(Optional.of(lote));

        assertThrows(IllegalArgumentException.class,
                () -> donacionService.eliminarLote(100L, donantePropietario));

        lote.setEstado(EstadoDonacion.ENTREGADO);
        assertThrows(IllegalArgumentException.class,
                () -> donacionService.eliminarLote(100L, admin));

        verify(donacionRepository, never()).delete(any());
    }

    @Test
    void actualizarLoteImpideEditarLoteEntregado() {
        lote.setEstado(EstadoDonacion.ENTREGADO);
        when(donacionRepository.findByIdWithDonante(100L)).thenReturn(Optional.of(lote));

        assertThrows(IllegalArgumentException.class,
                () -> donacionService.actualizarLote(100L, lote, donantePropietario));
        verify(donacionRepository, never()).save(any());
    }
}
