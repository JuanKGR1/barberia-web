package com.miapp.miapp;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BarberoAdminController {

    private final BarberoService service;

    public BarberoAdminController(BarberoService service) {
        this.service = service;
    }

    @GetMapping("/admin/barberos")
    public String listar(Model model) {
        model.addAttribute("barberos", service.listarTodos());
        return "admin/barberos";
    }

    @GetMapping("/admin/barberos/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("barberoForm", new BarberoNuevoForm());
        return formulario(model, true, "/admin/barberos");
    }

    @PostMapping("/admin/barberos")
    public String crear(@Valid @ModelAttribute("barberoForm") BarberoNuevoForm form,
                        BindingResult result,
                        @RequestParam("foto") MultipartFile foto,
                        Model model,
                        RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                String temporal = service.crear(form, foto);
                redirect.addFlashAttribute("mensaje", "Barbero creado. Contraseña temporal: "
                        + temporal + " (anótala, no se volverá a mostrar)");
                return "redirect:/admin/barberos";
            } catch (IllegalArgumentException e) {
                model.addAttribute("errorGeneral", e.getMessage());
            }
        }
        return formulario(model, true, "/admin/barberos");
    }

    @GetMapping("/admin/barberos/{id}/editar")
    public String editar(@PathVariable Integer id, Model model) {
        PerfilBarbero p = service.buscar(id);
        BarberoPerfilForm form = new BarberoPerfilForm();
        form.setNombre(p.getUsuario().getNombre());
        form.setEdad(p.getEdad());
        form.setTelefono(p.getTelefono());
        form.setAniosExperiencia(p.getAniosExperiencia());
        form.setEspecialidad(p.getEspecialidad());
        form.setDescripcion(p.getDescripcion());
        model.addAttribute("barberoForm", form);
        return formulario(model, false, "/admin/barberos/" + id);
    }

    @PostMapping("/admin/barberos/{id}")
    public String actualizar(@PathVariable Integer id,
                             @Valid @ModelAttribute("barberoForm") BarberoPerfilForm form,
                             BindingResult result,
                             @RequestParam("foto") MultipartFile foto,
                             Model model,
                             RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                service.actualizar(id, form, foto);
                redirect.addFlashAttribute("mensaje", "Datos del barbero actualizados");
                return "redirect:/admin/barberos";
            } catch (IllegalArgumentException e) {
                model.addAttribute("errorGeneral", e.getMessage());
            }
        }
        return formulario(model, false, "/admin/barberos/" + id);
    }

    @PostMapping("/admin/barberos/{id}/estado")
    public String cambiarEstado(@PathVariable Integer id, RedirectAttributes redirect) {
        service.cambiarEstado(id);
        redirect.addFlashAttribute("mensaje", "Estado del barbero actualizado");
        return "redirect:/admin/barberos";
    }

    @PostMapping("/admin/barberos/{id}/reset")
    public String resetear(@PathVariable Integer id, RedirectAttributes redirect) {
        String temporal = service.resetearPassword(id);
        redirect.addFlashAttribute("mensaje", "Nueva contraseña temporal: "
                + temporal + " (anótala, no se volverá a mostrar)");
        return "redirect:/admin/barberos";
    }

    private String formulario(Model model, boolean esNuevo, String action) {
        model.addAttribute("esNuevo", esNuevo);
        model.addAttribute("action", action);
        return "admin/barbero-form";
    }
}