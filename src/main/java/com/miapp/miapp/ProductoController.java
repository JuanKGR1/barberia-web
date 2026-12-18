package com.miapp.miapp;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    // Lo ven todos los usuarios con sesión iniciada
    @GetMapping("/productos")
    public String catalogo(Authentication auth, Model model) {
        boolean esAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        model.addAttribute("productos", service.listarActivos());
        model.addAttribute("esAdmin", esAdmin);
        return "productos/catalogo";
    }

    // Lo siguiente solo lo puede usar el ADMIN (por la ruta /admin/**)
    @GetMapping("/admin/productos/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("productoForm", new ProductoForm());
        return "admin/producto-nuevo";
    }

    @PostMapping("/admin/productos")
    public String crear(@Valid @ModelAttribute("productoForm") ProductoForm form,
                        BindingResult result,
                        @RequestParam("imagen") MultipartFile imagen,
                        Model model) {
        if (!result.hasErrors()) {
            try {
                service.crear(form, imagen);
                return "redirect:/productos";
            } catch (IllegalArgumentException e) {
                model.addAttribute("errorImagen", e.getMessage());
            }
        }
        return "admin/producto-nuevo";
    }

    @PostMapping("/admin/productos/{id}/retirar")
    public String retirar(@PathVariable Integer id) {
        service.retirar(id);
        return "redirect:/productos";
    }
}