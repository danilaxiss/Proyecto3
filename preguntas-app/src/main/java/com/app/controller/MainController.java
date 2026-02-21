package com.app.controller;

import com.app.entity.Pregunta;
import com.app.service.PreguntaService;
import com.app.service.TemaService;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MainController {

    private final PreguntaService preguntaService;
    private final TemaService temaService;
    private final com.app.service.AuditService auditService;

    public MainController(PreguntaService preguntaService, TemaService temaService,
            com.app.service.AuditService auditService) {
        this.preguntaService = preguntaService;
        this.temaService = temaService;
        this.auditService = auditService;
    }

    @GetMapping("/")
    public String home(Model model, java.security.Principal principal) {
        boolean isAuthenticated = principal != null;
        boolean isAdmin = false;

        if (isAuthenticated) {
            org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication();
            isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        }

        model.addAttribute("isAuthenticated", isAuthenticated);
        model.addAttribute("isAdmin", isAdmin);
        return "home";
    }

    @GetMapping("/admin")
    public String admin(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) Long temaId,
            Model model,
            java.security.Principal principal) {

        if (tipo != null && tipo.isBlank()) {
            tipo = null;
        }

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<Pregunta> preguntas = preguntaService.buscar(temaId, tipo, pageRequest);

        model.addAttribute("page", preguntas);
        model.addAttribute("preguntas", preguntas.getContent());
        model.addAttribute("temas", temaService.listar());
        model.addAttribute("tipos", tipoOptions());
        model.addAttribute("tipo", tipo);
        model.addAttribute("temaId", temaId);
        model.addAttribute("size", size);

        boolean isAdmin = false;
        if (principal != null) {
            org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication();
            isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        }
        model.addAttribute("isAuthenticated", principal != null);
        model.addAttribute("isAdmin", isAdmin);

        return "admin";
    }

    @GetMapping("/admin/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public String audit(Model model, java.security.Principal principal) {
        model.addAttribute("logs", auditService.obtenerRecientes());

        boolean isAdmin = false;
        if (principal != null) {
            org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication();
            isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        }
        model.addAttribute("isAuthenticated", principal != null);
        model.addAttribute("isAdmin", isAdmin);

        return "admin/audit";
    }

    @GetMapping("/tests")
    public String tests() {
        return "redirect:/test";
    }

    private Map<String, String> tipoOptions() {
        Map<String, String> opciones = new LinkedHashMap<>();
        opciones.put("VERDADERO_FALSO", "Verdadero/Falso");
        opciones.put("SELECCION_UNICA", "Seleccion unica");
        opciones.put("SELECCION_MULTIPLE", "Seleccion multiple");
        return opciones;
    }
}
