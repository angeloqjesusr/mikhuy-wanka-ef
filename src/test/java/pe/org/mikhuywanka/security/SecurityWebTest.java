package pe.org.mikhuywanka.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import pe.org.mikhuywanka.controller.AdminController;
import pe.org.mikhuywanka.controller.DonacionController;
import pe.org.mikhuywanka.controller.GlobalExceptionHandler;
import pe.org.mikhuywanka.controller.HomeController;
import pe.org.mikhuywanka.model.Rol;
import pe.org.mikhuywanka.model.Usuario;
import pe.org.mikhuywanka.service.AuditoriaService;
import pe.org.mikhuywanka.service.DonacionService;
import pe.org.mikhuywanka.service.ReservaService;
import pe.org.mikhuywanka.service.UsuarioService;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {HomeController.class, AdminController.class, DonacionController.class})
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class SecurityWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DonacionService donacionService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private ReservaService reservaService;

    @MockBean
    private AuditoriaService auditoriaService;

    @Test
    void portadaPublicaResponde200ConCabecerasDefensivas() throws Exception {
        when(donacionService.totalKgRescatados()).thenReturn(BigDecimal.TEN);
        when(donacionService.totalRacionesRescatadas()).thenReturn(25L);
        when(donacionService.totalCo2EvitadoKg()).thenReturn(new BigDecimal("25.0"));
        when(donacionService.contarDisponibles()).thenReturn(3L);
        when(donacionService.listarDisponibles()).thenReturn(List.of());
        when(usuarioService.contarComedoresActivos()).thenReturn(2L);
        when(usuarioService.contarDonantesActivos()).thenReturn(2L);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")));
    }

    @Test
    void rutasAdminRedirigenALoginCuandoNoHaySesion() throws Exception {
        mockMvc.perform(get("/admin/usuarios"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "comedor@mikhuywanka.pe", roles = "COMEDOR")
    void comedorRecibe403EnRutasDeAdminYPublicacion() throws Exception {
        mockMvc.perform(get("/admin/usuarios"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/donaciones/nueva"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@mikhuywanka.pe", roles = "ADMIN")
    void adminAccedeAUsuariosYAuditoria() throws Exception {
        when(usuarioService.listarTodos()).thenReturn(List.of());
        when(auditoriaService.listarRecientes()).thenReturn(List.of());

        mockMvc.perform(get("/admin/usuarios"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/auditoria"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "donante@mikhuywanka.pe", roles = "DONANTE")
    void postSinTokenCsrfEsRechazadoCon403() throws Exception {
        mockMvc.perform(post("/donaciones/eliminar/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "donante@mikhuywanka.pe", roles = "DONANTE")
    void intentoIdorEnEdicionDevuelveHttp403() throws Exception {
        Usuario donante = new Usuario();
        donante.setId(2L);
        donante.setEmail("donante@mikhuywanka.pe");
        donante.setRol(Rol.DONANTE);

        when(usuarioService.buscarPorEmail("donante@mikhuywanka.pe")).thenReturn(donante);
        when(donacionService.obtenerParaEdicion(eq(99L), any(Usuario.class)))
                .thenThrow(new AccessDeniedException("Bloqueo IDOR"));

        mockMvc.perform(get("/donaciones/editar/99").with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"));
    }
}
