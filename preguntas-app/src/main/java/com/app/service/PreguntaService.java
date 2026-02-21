package com.app.service;

import com.app.entity.Pregunta;
import com.app.entity.PreguntaSeleccionMultiple;
import com.app.entity.PreguntaSeleccionUnica;
import com.app.entity.PreguntaVerdaderoFalso;
import com.app.repository.PreguntaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.List;

@Service
@Transactional
public class PreguntaService {

    private final PreguntaRepository preguntaRepository;

    public PreguntaService(PreguntaRepository preguntaRepository) {
        this.preguntaRepository = preguntaRepository;
    }

    public Page<Pregunta> buscar(Long temaId, String tipo, Pageable pageable) {
        Specification<Pregunta> spec = null;

        if (temaId != null) {
            Specification<Pregunta> temaSpec = (root, query, cb) -> cb.equal(root.get("tema").get("id"), temaId);
            spec = (spec == null) ? temaSpec : spec.and(temaSpec);
        }

        if (tipo != null && !tipo.isBlank()) {
            Class<?> tipoClass = switch (tipo) {
                case "VERDADERO_FALSO" -> PreguntaVerdaderoFalso.class;
                case "SELECCION_UNICA" -> PreguntaSeleccionUnica.class;
                case "SELECCION_MULTIPLE" -> PreguntaSeleccionMultiple.class;
                default -> null;
            };
            if (tipoClass != null) {
                Specification<Pregunta> tipoSpec = (root, query, cb) -> cb.equal(root.type(), tipoClass);
                spec = (spec == null) ? tipoSpec : spec.and(tipoSpec);
            }
        }

        return spec != null
                ? preguntaRepository.findAll(spec, pageable)
                : preguntaRepository.findAll(pageable);
    }

    public Optional<Pregunta> buscarPorId(Long id) {
        return preguntaRepository.findById(id);
    }

    public List<Pregunta> listarTodas() {
        return preguntaRepository.findAll();
    }

    public Pregunta guardar(Pregunta pregunta) {
        return preguntaRepository.save(pregunta);
    }

    public void eliminar(Long id) {
        preguntaRepository.deleteById(id);
    }

    public void eliminarTodas() {
        preguntaRepository.deleteAll();
    }

    public long contar() {
        return preguntaRepository.count();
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
}
