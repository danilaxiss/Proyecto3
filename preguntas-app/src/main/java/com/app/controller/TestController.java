package com.app.controller;

import com.app.dto.RespuestaDTO;
import com.app.dto.TestConfigDTO;
import com.app.dto.TestResultDTO;
import com.app.dto.TestSessionDTO;
import com.app.entity.Pregunta;
import com.app.entity.PreguntaSeleccionMultiple;
import com.app.entity.PreguntaSeleccionUnica;
import com.app.entity.PreguntaVerdaderoFalso;
import com.app.entity.User;
import com.app.service.TemaService;
import com.app.service.TestService;
import com.app.service.UserService;
import jakarta.servlet.http.HttpSession;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/test")
public class TestController {

    private static final String SESSION_KEY = "testSession";

    private final TestService testService;
    private final TemaService temaService;
    private final UserService userService;

    public TestController(TestService testService, TemaService temaService, UserService userService) {
        this.testService = testService;
        this.temaService = temaService;
        this.userService = userService;
    }

    @GetMapping
    public String index(Model model) {
        TestConfigDTO config = new TestConfigDTO();
        config.setCantidad(10);
        config.setModo("ALEATORIO");
        prepareIndex(model, config, null);
        return "test/index";
    }

    @PostMapping("/start")
    public String start(@ModelAttribute("config") TestConfigDTO config, Model model, HttpSession session) {
        normalizeConfig(config);

        String error = validarConfig(config);
        if (error != null) {
            prepareIndex(model, config, error);
            return "test/index";
        }

        List<Pregunta> preguntas;
        try {
            preguntas = testService.generarPreguntas(config);
        } catch (IllegalArgumentException ex) {
            prepareIndex(model, config, ex.getMessage());
            return "test/index";
        }

        TestSessionDTO testSession = new TestSessionDTO();
        testSession.setConfig(config);
        testSession.setPreguntaIds(preguntas.stream().map(Pregunta::getId).toList());
        testSession.setIndiceActual(0);
        testSession.setRespuestas(new LinkedHashMap<>());

        session.setAttribute(SESSION_KEY, testSession);
        return "redirect:/test/question";
    }

    @GetMapping("/question")
    public String question(Model model, HttpSession session) {
        TestSessionDTO testSession = getSession(session);
        if (testSession == null || testSession.getPreguntaIds().isEmpty()) {
            return "redirect:/test";
        }

        int index = testSession.getIndiceActual();
        if (index >= testSession.getPreguntaIds().size()) {
            return "redirect:/test/result";
        }

        Long preguntaId = testSession.getPreguntaIds().get(index);
        Pregunta pregunta = testService.buscarPregunta(preguntaId);
        if (pregunta == null) {
            return "redirect:/test";
        }

        RespuestaDTO respuesta = testSession.getRespuestas().get(preguntaId);
        int total = testSession.getPreguntaIds().size();
        int actual = index + 1;
        int progreso = (int) Math.round((actual * 100.0) / total);
        boolean esUltima = actual == total;

        model.addAttribute("pregunta", pregunta);
        model.addAttribute("respuesta", respuesta);
        model.addAttribute("actual", actual);
        model.addAttribute("total", total);
        model.addAttribute("progreso", progreso);
        model.addAttribute("esUltima", esUltima);

        return "test/question";
    }

    @PostMapping("/answer")
    public String answer(
            @RequestParam Long preguntaId,
            @RequestParam(required = false) String respuestaVF,
            @RequestParam(required = false) Long opcionId,
            @RequestParam(required = false) List<Long> opcionIds,
            HttpSession session) {

        TestSessionDTO testSession = getSession(session);
        if (testSession == null) {
            return "redirect:/test";
        }

        Pregunta pregunta = testService.buscarPregunta(preguntaId);
        if (pregunta == null) {
            return "redirect:/test";
        }

        RespuestaDTO respuesta = new RespuestaDTO();
        if (pregunta instanceof PreguntaVerdaderoFalso) {
            if (respuestaVF != null && !respuestaVF.isBlank()) {
                respuesta.setRespuestaVF(Boolean.parseBoolean(respuestaVF));
            }
        } else if (pregunta instanceof PreguntaSeleccionUnica) {
            respuesta.setOpcionId(opcionId);
        } else if (pregunta instanceof PreguntaSeleccionMultiple) {
            respuesta.setOpcionIds(opcionIds == null ? List.of() : opcionIds);
        }

        testSession.getRespuestas().put(preguntaId, respuesta);
        testSession.setIndiceActual(testSession.getIndiceActual() + 1);

        if (testSession.getIndiceActual() >= testSession.getPreguntaIds().size()) {
            return "redirect:/test/result";
        }

        return "redirect:/test/question";
    }

    @GetMapping("/result")
    public String result(Model model, HttpSession session) {
        TestSessionDTO testSession = getSession(session);
        if (testSession == null || testSession.getPreguntaIds().isEmpty()) {
            return "redirect:/test";
        }

        TestResultDTO result = testService.corregir(testSession);

        // Save result for the current user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            User user = userService.findByUsername(auth.getName()).orElse(null);
            if (user != null) {
                TestConfigDTO config = testSession.getConfig();
                String testType = (config != null && config.getTipo() != null) ? config.getTipo() : "MIXED";
                Long temaId = (config != null) ? config.getTemaId() : null;
                testService.guardarResultado(user, result, testType, temaId);
            }
        }

        // Clear the session so it's not re-submitted
        session.removeAttribute(SESSION_KEY);

        model.addAttribute("result", result);
        return "test/result";
    }

    @GetMapping("/exit")
    public String exit(HttpSession session) {
        session.removeAttribute(SESSION_KEY);
        return "redirect:/test";
    }

    @GetMapping("/restart")
    public String restart(HttpSession session) {
        session.removeAttribute(SESSION_KEY);
        return "redirect:/test";
    }

    private void prepareIndex(Model model, TestConfigDTO config, String error) {
        model.addAttribute("config", config);
        model.addAttribute("temas", temaService.listar());
        model.addAttribute("tipos", tipoOptions());
        model.addAttribute("error", error);
    }

    private Map<String, String> tipoOptions() {
        Map<String, String> opciones = new LinkedHashMap<>();
        opciones.put("VERDADERO_FALSO", "Verdadero/Falso");
        opciones.put("SELECCION_UNICA", "Seleccion unica");
        opciones.put("SELECCION_MULTIPLE", "Seleccion multiple");
        return opciones;
    }

    private void normalizeConfig(TestConfigDTO config) {
        if (config.getTipo() != null && config.getTipo().isBlank()) {
            config.setTipo(null);
        }
        if (config.getModo() == null || config.getModo().isBlank()) {
            config.setModo("ALEATORIO");
        }
        if (!"ALEATORIO".equalsIgnoreCase(config.getModo()) && !"SECUENCIA".equalsIgnoreCase(config.getModo())) {
            config.setModo("ALEATORIO");
        }
        if (config.getCantidad() == null) {
            config.setCantidad(10);
        }
    }

    private String validarConfig(TestConfigDTO config) {
        if (config.getCantidad() < 5 || config.getCantidad() > 30) {
            return "La cantidad debe estar entre 5 y 30.";
        }
        return null;
    }

    private TestSessionDTO getSession(HttpSession session) {
        Object value = session.getAttribute(SESSION_KEY);
        if (value instanceof TestSessionDTO testSession) {
            return testSession;
        }
        return null;
    }

    @GetMapping("/quick")
    public String quick(HttpSession session) {
        TestConfigDTO config = new TestConfigDTO();
        config.setCantidad(10);
        config.setModo("ALEATORIO");
        // Default: 10 random questions

        List<Pregunta> preguntas = testService.generarPreguntas(config);

        TestSessionDTO testSession = new TestSessionDTO();
        testSession.setConfig(config);
        testSession.setPreguntaIds(preguntas.stream().map(Pregunta::getId).toList());
        testSession.setIndiceActual(0);
        testSession.setRespuestas(new LinkedHashMap<>());

        session.setAttribute(SESSION_KEY, testSession);
        return "redirect:/test/question";
    }

}
