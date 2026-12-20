package com.miapp.miapp;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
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
        form.setEslogan(a.getEslogan());
        form.setDescripcion(a.getDescripcion());
        form.setDireccion(a.getDireccion());
        form.setTelefono(a.getTelefono());
        form.setCorreo(a.getCorreo());
        form.setHorarioAtencion(a.getHorarioAtencion());
        form.setInstagram(a.getInstagram());
        form.setFacebook(a.getFacebook());
        form.setTiktok(a.getTiktok());
        form.setWhatsapp(a.getWhatsapp());
        model.addAttribute("acercaForm", form);
        model.addAttribute("logoActual", a.getLogo());
        return "admin/acerca";
    }

    @PostMapping("/admin/acerca")
    public String guardar(@Valid @ModelAttribute("acercaForm") AcercaForm form,
                          BindingResult result,
                          @RequestParam(value = "logo", required = false) MultipartFile logo,
                          @RequestParam(defaultValue = "false") boolean quitarLogo,
                          Model model,
                          RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                service.guardar(form, logo, quitarLogo);
                redirect.addFlashAttribute("mensaje", "Información actualizada");
                return "redirect:/admin/acerca";
            } catch (IllegalArgumentException e) {
                model.addAttribute("errorGeneral", e.getMessage());
            }
        }
        model.addAttribute("logoActual", service.obtener().getLogo());
        return "admin/acerca";
    }
}