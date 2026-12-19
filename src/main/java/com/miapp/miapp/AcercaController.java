package com.miapp.miapp;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AcercaController {

    private final AcercaService service;

    public AcercaController(AcercaService service) {
        this.service = service;
    }

    @GetMapping("/admin/acerca")
    public String ver(Model model) {
        AcercaDe a = service.obtener();
        AcercaForm form = new AcercaForm();
        form.setNombreNegocio(a.getNombreNegocio());
        form.setDescripcion(a.getDescripcion());
        form.setDireccion(a.getDireccion());
        form.setTelefono(a.getTelefono());
        form.setHorarioAtencion(a.getHorarioAtencion());
        model.addAttribute("acercaForm", form);
        return "admin/acerca";
    }

    @PostMapping("/admin/acerca")
    public String guardar(@Valid @ModelAttribute("acercaForm") AcercaForm form,
                          BindingResult result,
                          RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "admin/acerca";
        }
        service.guardar(form);
        redirect.addFlashAttribute("mensaje", "Información actualizada");
        return "redirect:/admin/acerca";
    }
}