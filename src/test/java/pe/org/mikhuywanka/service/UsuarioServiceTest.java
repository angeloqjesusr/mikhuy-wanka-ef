package pe.org.mikhuywanka.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import pe.org.mikhuywanka.model.Rol;
import pe.org.mikhuywanka.model.Usuario;
import pe.org.mikhuywanka.repository.UsuarioRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuditoriaService auditoriaService;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void registrarNuevoUsuarioImpideEscalamientoAAdminYCifraPassword() {
        Usuario u = new Usuario();
        u.setEmail("  Nuevo@Ejemplo.PE ");
        u.setOrganizacion("Olla Común Norte");
        u.setRol(Rol.ADMIN);

        when(usuarioRepository.existsByEmailIgnoreCase("nuevo@ejemplo.pe")).thenReturn(false);
        when(passwordEncoder.encode("ClaveSegura123")).thenReturn("$2a$10$hashsimulado");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario guardado = usuarioService.registrarNuevoUsuario(u, "ClaveSegura123");

        assertEquals("nuevo@ejemplo.pe", guardado.getEmail());
        assertEquals(Rol.COMEDOR, guardado.getRol());
        assertEquals("$2a$10$hashsimulado", guardado.getPasswordHash());
        assertTrue(guardado.isActivo());
        verify(auditoriaService).registrar(eq("nuevo@ejemplo.pe"), eq("REGISTRO_USUARIO"), anyString(), eq("BAJO"));
    }

    @Test
    void actualizarRolImpideQueAdminSeQuitePropioRol() {
        Usuario admin = new Usuario();
        admin.setId(1L);
        admin.setEmail("admin@mikhuywanka.pe");
        admin.setRol(Rol.ADMIN);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.actualizarRol(1L, Rol.COMEDOR, "admin@mikhuywanka.pe"));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarEstadoActivoImpideAutodesactivacionDeAdmin() {
        Usuario admin = new Usuario();
        admin.setId(1L);
        admin.setEmail("admin@mikhuywanka.pe");
        admin.setActivo(true);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.cambiarEstadoActivo(1L, "admin@mikhuywanka.pe"));

        verify(usuarioRepository, never()).save(any());
    }
}
