package pe.org.mikhuywanka.controller;

import pe.org.mikhuywanka.model.Usuario;
import pe.org.mikhuywanka.service.ReservaService;
import pe.org.mikhuywanka.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;
    private final UsuarioService usuarioService;

    public ReservaController(ReservaService reservaService, UsuarioService usuarioService) {
        this.reservaService = reservaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Authentication auth, Model model) {
        Usuario actual = usuarioService.buscarPorEmail(auth.getName());
        model.addAttribute("usuarioActual", actual);
        model.addAttribute("reservas", reservaService.listarSegunRol(actual));
        return "reservas/lista";
    }

    @PostMapping("/crear/{donacionId}")
    public String reservar(@PathVariable Long donacionId,
                           @RequestParam(required = false) String observaciones,
                           Authentication auth,
                           RedirectAttributes redirect) {
        Usuario comedor = usuarioService.buscarPorEmail(auth.getName());
        try {
            var reserva = reservaService.reservarLote(donacionId, comedor, observaciones);
            redirect.addFlashAttribute("mensajeExito",
                    "Reserva " + reserva.getCodigoReserva() + " confirmada. Coordina el recojo con el comercio donante.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/reservas";
    }

    @PostMapping("/entregar/{id}")
    public String confirmarEntrega(@PathVariable Long id, Authentication auth, RedirectAttributes redirect) {
        Usuario actual = usuarioService.buscarPorEmail(auth.getName());
        try {
            reservaService.confirmarEntrega(id, actual);
            redirect.addFlashAttribute("mensajeExito", "Entrega solidaria confirmada y contabilizada en las métricas de impacto.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/reservas";
    }

    @PostMapping("/cancelar/{id}")
    public String cancelar(@PathVariable Long id, Authentication auth, RedirectAttributes redirect) {
        Usuario actual = usuarioService.buscarPorEmail(auth.getName());
        try {
            reservaService.cancelarReserva(id, actual);
            redirect.addFlashAttribute("mensajeExito", "Reserva cancelada. El lote volvió a estar disponible para otros comedores.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/reservas";
    }
}
