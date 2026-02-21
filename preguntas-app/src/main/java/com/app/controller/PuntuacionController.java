package com.app.controller;

import com.app.entity.TestResult;
import com.app.entity.User;
import com.app.service.TestService;
import com.app.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/puntuacion")
public class PuntuacionController {

    private final TestService testService;
    private final UserService userService;

    public PuntuacionController(TestService testService, UserService userService) {
        this.testService = testService;
        this.userService = userService;
    }

    @GetMapping
    public String puntuacion(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null) {
            return "redirect:/";
        }

        Double puntuacionMedia = testService.obtenerPuntuacionMedia(user.getId());
        long totalTests = testService.contarTestsPorUsuario(user.getId());
        List<TestResult> historial = testService.obtenerHistorialCompleto(user);

        model.addAttribute("username", user.getUsername());
        model.addAttribute("puntuacionMedia",
                puntuacionMedia != null ? Math.round(puntuacionMedia * 100.0) / 100.0 : null);
        model.addAttribute("totalTests", totalTests);
        model.addAttribute("historial", historial);

        return "puntuacion";
    }
}
