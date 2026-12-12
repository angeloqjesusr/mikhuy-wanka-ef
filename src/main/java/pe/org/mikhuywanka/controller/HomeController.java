package pe.org.mikhuywanka.controller;

import jakarta.validation.Valid;
import pe.org.mikhuywanka.model.Rol;
import pe.org.mikhuywanka.model.Usuario;
import pe.org.mikhuywanka.service.DonacionService;
import pe.org.mikhuywanka.service.ReservaService;
import pe.org.mikhuywanka.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controlador MVC principal: portada pública de impacto social, autenticación,
 * registro seguro y panel personalizado por rol.
 */
@Controller
public class HomeController {

    private static final List<String> DISTRITOS_HUANCAYO = List.of(
            "Huancayo Cercado", "El Tambo", "Chilca", "Pilcomayo", "San Agustín de Cajas", "Huancán"
    );

    private final DonacionService donacionService;
    private final UsuarioService usuarioService;
    private final ReservaService reservaService;

    public HomeController(DonacionService donacionService,
                          UsuarioService usuarioService,
                          ReservaService reservaService) {
        this.donacionService = donacionService;
        this.usuarioService = usuarioService;
        this.reservaService = reservaService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("kgRescatados", donacionService.totalKgRescatados());
        model.addAttribute("racionesEstimadas", donacionService.totalRacionesRescatadas());
        model.addAttribute("co2Evitado", donacionService.totalCo2EvitadoKg());
        model.addAttribute("lotesDisponibles", donacionService.contarDisponibles());
        model.addAttribute("comedoresActivos", usuarioService.contarComedoresActivos());
        model.addAttribute("donantesActivos", usuarioService.contarDonantesActivos());
        model.addAttribute("destacados", donacionService.listarDisponibles().stream().limit(3).toList());
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("distritos", DISTRITOS_HUANCAYO);
        return "registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(@Valid @ModelAttribute("usuario") Usuario usuario,
                                   BindingResult bindingResult,
                                   @RequestParam("passwordPlano") String passwordPlano,
                                   @RequestParam("rolSeleccionado") String rolSeleccionado,
                                   Model model,
                                   RedirectAttributes redirect) {
        model.addAttribute("distritos", DISTRITOS_HUANCAYO);
        if (passwordPlano == null || passwordPlano.length() < 8) {
            model.addAttribute("errorPassword", "La contraseña debe tener mínimo 8 caracteres.");
            return "registro";
        }
        if (bindingResult.hasErrors()) {
            return "registro";
        }
        try {
            usuario.setRol("DONANTE".equalsIgnoreCase(rolSeleccionado) ? Rol.DONANTE : Rol.COMEDOR);
            usuarioService.registrarNuevoUsuario(usuario, passwordPlano);
            redirect.addFlashAttribute("mensajeExito",
                    "Cuenta creada correctamente. Ya puede iniciar sesión con su correo.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorRegistro", ex.getMessage());
            return "registro";
        }
    }

    @GetMapping("/panel")
    public String panel(Authentication auth, Model model) {
        Usuario actual = usuarioService.buscarPorEmail(auth.getName());
        model.addAttribute("usuarioActual", actual);
        model.addAttribute("kgRescatados", donacionService.totalKgRescatados());
        model.addAttribute("racionesEstimadas", donacionService.totalRacionesRescatadas());
        model.addAttribute("co2Evitado", donacionService.totalCo2EvitadoKg());
        model.addAttribute("lotesDisponibles", donacionService.contarDisponibles());
        model.addAttribute("misReservas", reservaService.listarSegunRol(actual).stream().limit(5).toList());
        return "panel";
    }

    @GetMapping("/acceso-denegado")
    @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.FORBIDDEN)
    public String accesoDenegado() {
        return "error/403";
    }
}
