package com.app.api;

import com.app.dto.RespuestaDTO;
import com.app.dto.TestConfigDTO;
import com.app.dto.TestResultDTO;
import com.app.dto.TestSessionDTO;
import com.app.entity.Pregunta;
import com.app.entity.PreguntaSeleccionMultiple;
import com.app.entity.PreguntaSeleccionUnica;
import com.app.entity.PreguntaVerdaderoFalso;
import com.app.entity.TestResult;
import com.app.entity.User;
import com.app.service.TemaService;
import com.app.service.TestService;
import com.app.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tests")
@Tag(name = "Tests", description = "API para realizar tests y consultar resultados")
public class TestApiController {

    private final TestService testService;
    private final TemaService temaService;
    private final UserService userService;

    public TestApiController(TestService testService, TemaService temaService, UserService userService) {
        this.testService = testService;
        this.temaService = temaService;
        this.userService = userService;
    }

    @GetMapping("/config")
    @Operation(summary = "Obtener configuración disponible para tests")
    public ResponseEntity<?> getConfig() {
        Map<String, Object> config = new HashMap<>();

        // Temas disponibles
        config.put("temas", temaService.listar().stream().map(t -> Map.of(
                "id", t.getId(),
                "nombre", t.getNombre())).collect(Collectors.toList()));

        // Tipos de pregunta
        config.put("tipos", List.of(
                Map.of("value", "VERDADERO_FALSO", "label", "Verdadero/Falso"),
                Map.of("value", "SELECCION_UNICA", "label", "Selección Única"),
                Map.of("value", "SELECCION_MULTIPLE", "label", "Selección Múltiple")));

        // Modos
        config.put("modos", List.of(
                Map.of("value", "ALEATORIO", "label", "Aleatorio"),
                Map.of("value", "SECUENCIA", "label", "Secuencial")));

        return ResponseEntity.ok(config);
    }

    @PostMapping("/start")
    @Operation(summary = "Iniciar un test generando las preguntas")
    public ResponseEntity<?> startTest(@RequestBody TestConfigDTO config) {
        try {
            // Normalize
            if (config.getTipo() != null && config.getTipo().isBlank()) {
                config.setTipo(null);
            }
            if (config.getModo() == null || config.getModo().isBlank()) {
                config.setModo("ALEATORIO");
            }
            if (config.getCantidad() == null) {
                config.setCantidad(10);
            }
            if (config.getCantidad() < 5 || config.getCantidad() > 30) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "La cantidad debe estar entre 5 y 30."));
            }

            List<Pregunta> preguntas = testService.generarPreguntas(config);

            // Build response with question data (without correct answers)
            List<Map<String, Object>> preguntasData = new ArrayList<>();
            for (Pregunta p : preguntas) {
                Map<String, Object> pData = new LinkedHashMap<>();
                pData.put("id", p.getId());
                pData.put("enunciado", p.getEnunciado());
                pData.put("tipoVista", p.getTipoVista());

                if (p instanceof PreguntaVerdaderoFalso) {
                    pData.put("tipo", "VERDADERO_FALSO");
                } else if (p instanceof PreguntaSeleccionUnica su) {
                    pData.put("tipo", "SELECCION_UNICA");
                    pData.put("opciones", su.getOpciones().stream().map(o -> Map.of(
                            "id", o.getId(),
                            "texto", o.getTexto())).collect(Collectors.toList()));
                } else if (p instanceof PreguntaSeleccionMultiple sm) {
                    pData.put("tipo", "SELECCION_MULTIPLE");
                    pData.put("opciones", sm.getOpciones().stream().map(o -> Map.of(
                            "id", o.getId(),
                            "texto", o.getTexto())).collect(Collectors.toList()));
                }

                preguntasData.add(pData);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("preguntas", preguntasData);
            response.put("config", Map.of(
                    "tipo", config.getTipo() != null ? config.getTipo() : "",
                    "temaId", config.getTemaId() != null ? config.getTemaId() : "",
                    "cantidad", config.getCantidad(),
                    "modo", config.getModo()));

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()));
        }
    }

    @PostMapping("/submit")
    @Operation(summary = "Enviar respuestas y obtener resultado")
    public ResponseEntity<?> submitTest(@RequestBody Map<String, Object> payload) {
        try {
            // Parse payload
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> respuestasRaw = (List<Map<String, Object>>) payload.get("respuestas");
            @SuppressWarnings("unchecked")
            Map<String, Object> configRaw = (Map<String, Object>) payload.get("config");

            if (respuestasRaw == null || respuestasRaw.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "No se enviaron respuestas."));
            }

            // Build TestSessionDTO from the payload
            TestSessionDTO session = new TestSessionDTO();
            List<Long> preguntaIds = new ArrayList<>();
            Map<Long, RespuestaDTO> respuestas = new LinkedHashMap<>();

            for (Map<String, Object> r : respuestasRaw) {
                Long preguntaId = toLong(r.get("preguntaId"));
                if (preguntaId == null)
                    continue;
                preguntaIds.add(preguntaId);

                RespuestaDTO dto = new RespuestaDTO();
                String tipo = (String) r.get("tipo");

                if ("VERDADERO_FALSO".equals(tipo)) {
                    Object vf = r.get("respuestaVF");
                    if (vf != null) {
                        dto.setRespuestaVF(Boolean.parseBoolean(vf.toString()));
                    }
                } else if ("SELECCION_UNICA".equals(tipo)) {
                    Long opcionId = toLong(r.get("opcionId"));
                    dto.setOpcionId(opcionId);
                } else if ("SELECCION_MULTIPLE".equals(tipo)) {
                    @SuppressWarnings("unchecked")
                    List<Object> ids = (List<Object>) r.get("opcionIds");
                    if (ids != null) {
                        dto.setOpcionIds(ids.stream()
                                .map(this::toLong)
                                .filter(Objects::nonNull)
                                .collect(Collectors.toList()));
                    }
                }

                respuestas.put(preguntaId, dto);
            }

            session.setPreguntaIds(preguntaIds);
            session.setRespuestas(respuestas);

            // Correct the test
            TestResultDTO result = testService.corregir(session);

            // Save result for current user
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User user = userService.findByUsername(username).orElse(null);

            if (user != null) {
                // Determine test type
                String testType = "MIXED";
                if (configRaw != null && configRaw.get("tipo") != null && !configRaw.get("tipo").toString().isBlank()) {
                    testType = configRaw.get("tipo").toString();
                }
                Long temaId = null;
                if (configRaw != null && configRaw.get("temaId") != null
                        && !configRaw.get("temaId").toString().isBlank()) {
                    temaId = toLong(configRaw.get("temaId"));
                }

                testService.guardarResultado(user, result, testType, temaId);
            }

            // Build response
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("total", result.getTotal());
            response.put("aciertos", result.getAciertos());
            response.put("fallos", result.getFallos());
            response.put("porcentaje", Math.round(result.getPorcentaje() * 100.0) / 100.0);
            response.put("notaSobre10", Math.round(result.getNotaSobre10() * 100.0) / 100.0);

            List<Map<String, Object>> items = new ArrayList<>();
            for (var item : result.getItems()) {
                Map<String, Object> itemMap = new LinkedHashMap<>();
                itemMap.put("enunciado", item.getPregunta().getEnunciado());
                itemMap.put("correcta", item.isCorrecta());
                itemMap.put("respuestaUsuario", item.getRespuestaUsuario());
                itemMap.put("respuestaCorrecta", item.getRespuestaCorrecta());
                items.add(itemMap);
            }
            response.put("items", items);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Error al procesar el test: " + e.getMessage()));
        }
    }

    @GetMapping("/history")
    @Operation(summary = "Obtener historial de resultados del usuario actual")
    public ResponseEntity<?> getHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User user = userService.findByUsername(username).orElse(null);

            if (user == null) {
                return ResponseEntity.status(401).body(Map.of("message", "Usuario no encontrado"));
            }

            Page<TestResult> results = testService.obtenerHistorial(
                    user.getId(),
                    PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "testDate")));

            List<Map<String, Object>> historyItems = new ArrayList<>();
            for (TestResult r : results.getContent()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("id", r.getId());
                item.put("fecha", r.getTestDate().toString());
                item.put("totalQuestions", r.getTotalQuestions());
                item.put("correctAnswers", r.getCorrectAnswers());
                item.put("score", r.getScore());
                item.put("testType", r.getTestType());
                item.put("temaId", r.getTemaId());
                historyItems.add(item);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("results", historyItems);
            response.put("totalPages", results.getTotalPages());
            response.put("currentPage", results.getNumber());
            response.put("totalElements", results.getTotalElements());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Error al obtener historial: " + e.getMessage()));
        }
    }

    private Long toLong(Object value) {
        if (value == null)
            return null;
        if (value instanceof Number n)
            return n.longValue();
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
