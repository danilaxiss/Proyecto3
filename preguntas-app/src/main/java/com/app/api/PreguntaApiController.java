package com.app.api;

import com.app.entity.Pregunta;
import com.app.service.PreguntaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/preguntas")
@Tag(name = "Preguntas", description = "API para gestión de preguntas")
public class PreguntaApiController {

    private final PreguntaService preguntaService;

    public PreguntaApiController(PreguntaService preguntaService) {
        this.preguntaService = preguntaService;
    }

    @GetMapping
    @Operation(summary = "Listar preguntas", description = "Obtiene listado paginado de preguntas con filtros opcionales")
    public ResponseEntity<Page<Pregunta>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) Long temaId) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Pregunta> preguntas = preguntaService.buscar(temaId, tipo, pageable);
        return ResponseEntity.ok(preguntas);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener pregunta por ID")
    public ResponseEntity<Pregunta> obtenerPorId(@PathVariable Long id) {
        return preguntaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear nueva pregunta")
    public ResponseEntity<Pregunta> crear(@RequestBody Pregunta pregunta) {
        Pregunta nuevaPregunta = preguntaService.guardar(pregunta);
        return ResponseEntity.ok(nuevaPregunta);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar pregunta existente")
    public ResponseEntity<Pregunta> actualizar(@PathVariable Long id, @RequestBody Pregunta pregunta) {
        if (!preguntaService.buscarPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        pregunta.setId(id); // Ensure the ID from path is used
        Pregunta actualizada = preguntaService.guardar(pregunta);
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar pregunta")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!preguntaService.buscarPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        preguntaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
