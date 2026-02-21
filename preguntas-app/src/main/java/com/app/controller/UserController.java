package com.app.controller;

import com.app.entity.User;
import com.app.service.TestService;
import com.app.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;
    private final TestService testService;
    private final com.app.service.AuditService auditService;

    public UserController(UserService userService, TestService testService, com.app.service.AuditService auditService) {
        this.userService = userService;
        this.testService = testService;
        this.auditService = auditService;
    }

    @GetMapping
    public String users(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model,
            java.security.Principal principal) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<User> users = userService.findAll(pageRequest);

        boolean isAdmin = false;
        if (principal != null) {
            org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication();
            isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        }

        // Compute average scores for each user
        Map<Long, Double> puntuaciones = new HashMap<>();
        Map<Long, Long> totalTests = new HashMap<>();
        for (User u : users.getContent()) {
            Double avg = testService.obtenerPuntuacionMedia(u.getId());
            puntuaciones.put(u.getId(), avg != null ? Math.round(avg * 100.0) / 100.0 : null);
            totalTests.put(u.getId(), testService.contarTestsPorUsuario(u.getId()));
        }

        model.addAttribute("page", users);
        model.addAttribute("users", users.getContent());
        model.addAttribute("size", size);
        model.addAttribute("isAuthenticated", principal != null);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("currentUsername", principal != null ? principal.getName() : null);
        model.addAttribute("puntuaciones", puntuaciones);
        model.addAttribute("totalTests", totalTests);

        return "admin/users";
    }

    @PostMapping("/create")
    public String createUser(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(defaultValue = "USER") String role,
            RedirectAttributes redirectAttributes) {

        try {
            User user = userService.createUser(username, email, password, role);
            auditService.log("CREAR", "USUARIO", user.getId(), "Username: " + username);
            redirectAttributes.addFlashAttribute("success", "Usuario creado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear usuario: " + e.getMessage());
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            auditService.log("ELIMINAR", "USUARIO", id, null);
            redirectAttributes.addFlashAttribute("success", "Usuario eliminado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar usuario: " + e.getMessage());
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/toggle/{id}")
    public String toggleUserStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
            userService.updateUser(id, user.getUsername(), null, null, null, !user.getEnabled());
            redirectAttributes.addFlashAttribute("success",
                    user.getEnabled() ? "Usuario deshabilitado" : "Usuario habilitado");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cambiar estado: " + e.getMessage());
        }

        return "redirect:/admin/users";
    }

    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable Long id, Model model, java.security.Principal principal) {
        try {
            User user = userService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

            boolean isAdmin = false;
            if (principal != null) {
                org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder
                        .getContext().getAuthentication();
                isAdmin = auth.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            }

            model.addAttribute("user", user);
            model.addAttribute("isAuthenticated", principal != null);
            model.addAttribute("isAdmin", isAdmin);

            return "admin/users-edit";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/admin/users";
        }
    }

    @PostMapping("/update/{id}")
    public String updateUser(
            @PathVariable Long id,
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam(required = false) String password,
            @RequestParam String role,
            @RequestParam(required = false) Boolean enabled,
            RedirectAttributes redirectAttributes) {

        try {
            userService.updateUser(id, username, email, password, role, enabled != null);
            redirectAttributes.addFlashAttribute("success", "Usuario actualizado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar usuario: " + e.getMessage());
        }

        return "redirect:/admin/users";
    }
}
