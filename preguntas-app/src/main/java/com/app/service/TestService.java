package com.app.service;

import com.app.dto.RespuestaDTO;
import com.app.dto.TestConfigDTO;
import com.app.dto.TestResultDTO;
import com.app.dto.TestResultItemDTO;
import com.app.dto.TestSessionDTO;
import com.app.entity.Opcion;
import com.app.entity.Pregunta;
import com.app.entity.PreguntaSeleccionMultiple;
import com.app.entity.PreguntaSeleccionUnica;
import com.app.entity.PreguntaVerdaderoFalso;
import com.app.entity.TestResult;
import com.app.entity.User;
import com.app.repository.PreguntaRepository;
import com.app.repository.TestResultRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TestService {

    private final PreguntaRepository preguntaRepository;
    private final TestResultRepository testResultRepository;

    public TestService(PreguntaRepository preguntaRepository, TestResultRepository testResultRepository) {
        this.preguntaRepository = preguntaRepository;
        this.testResultRepository = testResultRepository;
    }

    @Transactional(readOnly = true)
    public List<Pregunta> generarPreguntas(TestConfigDTO config) {
        Specification<Pregunta> spec = null;

        Class<? extends Pregunta> tipoClass = resolveTipo(config.getTipo());
        if (tipoClass != null) {
            Specification<Pregunta> tipoSpec = (root, query, cb) -> cb.equal(root.type(), tipoClass);
            spec = (spec == null) ? tipoSpec : spec.and(tipoSpec);
        }

        if (config.getTemaId() != null) {
            Specification<Pregunta> temaSpec = (root, query, cb) -> cb.equal(root.get("tema").get("id"),
                    config.getTemaId());
            spec = (spec == null) ? temaSpec : spec.and(temaSpec);
        }

        List<Pregunta> preguntas;
        if ("SECUENCIA".equalsIgnoreCase(config.getModo())) {
            preguntas = spec != null
                    ? preguntaRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "id"))
                    : preguntaRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        } else {
            preguntas = spec != null
                    ? preguntaRepository.findAll(spec)
                    : preguntaRepository.findAll();
            Collections.shuffle(preguntas);
        }

        if (preguntas.size() < config.getCantidad()) {
            throw new IllegalArgumentException("No hay suficientes preguntas para los filtros seleccionados.");
        }

        return preguntas.subList(0, config.getCantidad());
    }

    @Transactional(readOnly = true)
    public Pregunta buscarPregunta(Long id) {
        Pregunta pregunta = preguntaRepository.findById(id).orElse(null);
        if (pregunta instanceof PreguntaSeleccionUnica su) {
            su.getOpciones().size();
        } else if (pregunta instanceof PreguntaSeleccionMultiple sm) {
            sm.getOpciones().size();
        }
        return pregunta;
    }

    @Transactional(readOnly = true)
    public TestResultDTO corregir(TestSessionDTO session) {
        List<Long> ids = session.getPreguntaIds();
        List<Pregunta> preguntas = preguntaRepository.findAllById(ids);
        Map<Long, Pregunta> porId = preguntas.stream()
                .collect(Collectors.toMap(Pregunta::getId, p -> p));

        List<TestResultItemDTO> items = new ArrayList<>();
        int aciertos = 0;

        for (Long id : ids) {
            Pregunta pregunta = porId.get(id);
            RespuestaDTO respuesta = session.getRespuestas().get(id);
            TestResultItemDTO item = evaluar(pregunta, respuesta);
            items.add(item);
            if (item.isCorrecta()) {
                aciertos++;
            }
        }

        int total = ids.size();
        int fallos = total - aciertos;
        double porcentaje = total == 0 ? 0 : (aciertos * 100.0) / total;
        double nota = total == 0 ? 0 : (aciertos * 10.0) / total;

        TestResultDTO result = new TestResultDTO();
        result.setTotal(total);
        result.setAciertos(aciertos);
        result.setFallos(fallos);
        result.setPorcentaje(porcentaje);
        result.setNotaSobre10(nota);
        result.setItems(items);
        return result;
    }

    private TestResultItemDTO evaluar(Pregunta pregunta, RespuestaDTO respuesta) {
        TestResultItemDTO item = new TestResultItemDTO();
        item.setPregunta(pregunta);

        if (pregunta instanceof PreguntaVerdaderoFalso vf) {
            Boolean correcta = vf.getRespuestaCorrecta();
            Boolean marcada = respuesta != null ? respuesta.getRespuestaVF() : null;
            boolean ok = correcta != null && marcada != null && correcta.equals(marcada);
            item.setCorrecta(ok);
            item.setRespuestaCorrecta(correcta == null ? "Sin respuesta" : (correcta ? "Verdadero" : "Falso"));
            item.setRespuestaUsuario(marcada == null ? "Sin respuesta" : (marcada ? "Verdadero" : "Falso"));
            return item;
        }

        if (pregunta instanceof PreguntaSeleccionUnica su) {
            Map<Long, String> textos = mapOpciones(su.getOpciones());
            Long correctaId = su.getOpciones().stream()
                    .filter(Opcion::getCorrecta)
                    .map(Opcion::getId)
                    .findFirst()
                    .orElse(null);

            Long marcadaId = respuesta != null ? respuesta.getOpcionId() : null;
            boolean ok = correctaId != null && correctaId.equals(marcadaId);
            item.setCorrecta(ok);
            item.setRespuestaCorrecta(
                    correctaId == null ? "Sin respuesta" : textos.getOrDefault(correctaId, "Sin respuesta"));
            item.setRespuestaUsuario(
                    marcadaId == null ? "Sin respuesta" : textos.getOrDefault(marcadaId, "Sin respuesta"));
            return item;
        }

        if (pregunta instanceof PreguntaSeleccionMultiple sm) {
            Map<Long, String> textos = mapOpciones(sm.getOpciones());
            Set<Long> correctas = sm.getOpciones().stream()
                    .filter(Opcion::getCorrecta)
                    .map(Opcion::getId)
                    .collect(Collectors.toSet());
            Set<Long> marcadas = new HashSet<>();
            if (respuesta != null && respuesta.getOpcionIds() != null) {
                marcadas.addAll(respuesta.getOpcionIds());
            }

            boolean ok = !correctas.isEmpty() && correctas.equals(marcadas);
            item.setCorrecta(ok);
            item.setRespuestaCorrecta(joinOpciones(textos, correctas));
            item.setRespuestaUsuario(joinOpciones(textos, marcadas));
            return item;
        }

        item.setCorrecta(false);
        item.setRespuestaCorrecta("Sin respuesta");
        item.setRespuestaUsuario("Sin respuesta");
        return item;
    }

    private Map<Long, String> mapOpciones(List<Opcion> opciones) {
        Map<Long, String> map = new HashMap<>();
        for (Opcion opcion : opciones) {
            map.put(opcion.getId(), opcion.getTexto());
        }
        return map;
    }

    private String joinOpciones(Map<Long, String> textos, Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return "Sin respuesta";
        }
        return ids.stream()
                .map(id -> textos.getOrDefault(id, "Sin respuesta"))
                .collect(Collectors.joining(", "));
    }

    private Class<? extends Pregunta> resolveTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            return null;
        }
        return switch (tipo) {
            case "VERDADERO_FALSO" -> PreguntaVerdaderoFalso.class;
            case "SELECCION_UNICA" -> PreguntaSeleccionUnica.class;
            case "SELECCION_MULTIPLE" -> PreguntaSeleccionMultiple.class;
            default -> null;
        };
    }

    public TestResult guardarResultado(User user, TestResultDTO result, String testType, Long temaId) {
        TestResult testResult = new TestResult();
        testResult.setUser(user);
        testResult.setTotalQuestions(result.getTotal());
        testResult.setCorrectAnswers(result.getAciertos());
        testResult.setScore(result.getPorcentaje());
        testResult.setTestType(testType);
        testResult.setTemaId(temaId);
        return testResultRepository.save(testResult);
    }

    @Transactional(readOnly = true)
    public Page<TestResult> obtenerHistorial(Long userId, Pageable pageable) {
        return testResultRepository.findByUserIdOrderByTestDateDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Double obtenerPuntuacionMedia(Long userId) {
        return testResultRepository.findAverageScoreByUserId(userId);
    }

    @Transactional(readOnly = true)
    public long contarTestsPorUsuario(Long userId) {
        return testResultRepository.countByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<TestResult> obtenerHistorialCompleto(User user) {
        return testResultRepository.findByUserOrderByTestDateDesc(user);
    }
}
