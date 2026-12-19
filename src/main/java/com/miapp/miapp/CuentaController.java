package com.miapp.miapp;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

@Controller
public class CuentaController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    public CuentaController(UsuarioService usuarioService, UsuarioRepository usuarioRepository) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/cuenta/password")
    public String formulario(Authentication auth, Model model) {
        model.addAttribute("cambioPasswordForm", new CambioPasswordForm());
        model.addAttribute("debeCambiar", debeCambiar(auth));
        return "cuenta/password";
    }

    @PostMapping("/cuenta/password")
    public String cambiar(@Valid @ModelAttribute("cambioPasswordForm") CambioPasswordForm form,
                          BindingResult result,
                          Authentication auth,
                          Model model,
                          RedirectAttributes redirect) {
        if (!result.hasFieldErrors("confirmacion")
                && !Objects.equals(form.getPasswordNueva(), form.getConfirmacion())) {
            result.rejectValue("confirmacion", "noCoincide", "Las contraseñas no coinciden");
        }

        if (!result.hasErrors()) {
            try {
                usuarioService.cambiarPassword(auth.getName(),
                        form.getPasswordActual(), form.getPasswordNueva());
                redirect.addFlashAttribute("mensaje", "Tu contraseña se actualizó correctamente");
                return "redirect:/cuenta/password";
            } catch (IllegalArgumentException e) {
                model.addAttribute("errorGeneral", e.getMessage());
            }
        }
        model.addAttribute("debeCambiar", debeCambiar(auth));
        return "cuenta/password";
    }

    private boolean debeCambiar(Authentication auth) {
        return usuarioRepository.findByEmail(auth.getName())
                .map(Usuario::isDebeCambiarPassword)
                .orElse(false);
    }
}