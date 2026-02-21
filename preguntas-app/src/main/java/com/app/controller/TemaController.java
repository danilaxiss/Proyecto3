package com.app.controller;

import com.app.entity.Tema;
import com.app.service.TemaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/temas")
public class TemaController {

    private final TemaService temaService;

    public TemaController(TemaService temaService) {
        this.temaService = temaService;
    }

    @GetMapping
    public String listarTemas(Model model) {
        model.addAttribute("temas", temaService.listar());
        return "admin/temas";
    }

    @PostMapping("/crear")
    public String crearTema(@RequestParam String nombre, RedirectAttributes redirectAttributes) {
        try {
            Tema tema = new Tema(nombre);
            temaService.guardar(tema);
            redirectAttributes.addFlashAttribute("success", "Tema creado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear tema: " + e.getMessage());
        }
        return "redirect:/admin/temas";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizarTema(@PathVariable Long id, @RequestParam String nombre,
            RedirectAttributes redirectAttributes) {
        try {
            Tema tema = temaService.buscarPorId(id).orElseThrow();
            tema.setNombre(nombre);
            temaService.guardar(tema);
            redirectAttributes.addFlashAttribute("success", "Tema actualizado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar tema: " + e.getMessage());
        }
        return "redirect:/admin/temas";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarTema(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            temaService.eliminar(id);
            redirectAttributes.addFlashAttribute("success", "Tema eliminado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar tema: " + e.getMessage());
        }
        return "redirect:/admin/temas";
    }
}
