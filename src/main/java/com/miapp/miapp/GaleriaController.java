package com.miapp.miapp;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class GaleriaController {

    private final GaleriaService service;

    public GaleriaController(GaleriaService service) {
        this.service = service;
    }

    @GetMapping("/admin/galeria")
    public String listar(Model model) {
        model.addAttribute("fotos", service.listar());
        model.addAttribute("maximo", GaleriaService.MAXIMO);
        return "admin/galeria";
    }

    @PostMapping("/admin/galeria")
    public String agregar(@RequestParam("foto") MultipartFile foto,
                          @RequestParam(required = false) String descripcion,
                          RedirectAttributes redirect) {
        try {
            service.agregar(foto, descripcion);
            redirect.addFlashAttribute("mensaje", "Foto agregada a la galería");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/galeria";
    }

    @PostMapping("/admin/galeria/{id}/eliminar")
    public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
        service.eliminar(id);
        redirect.addFlashAttribute("mensaje", "Foto eliminada de la galería");
        return "redirect:/admin/galeria";
    }
}