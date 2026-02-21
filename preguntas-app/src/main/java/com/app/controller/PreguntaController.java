package com.app.controller;

import com.app.entity.Pregunta;
import com.app.entity.PreguntaSeleccionMultiple;
import com.app.entity.PreguntaSeleccionUnica;
import com.app.entity.PreguntaVerdaderoFalso;
import com.app.entity.Tema;
import com.app.entity.Opcion;
import com.app.service.PreguntaService;
import com.app.service.TemaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/preguntas")
public class PreguntaController {

    private final PreguntaService preguntaService;
    private final TemaService temaService;
    private final com.app.service.AuditService auditService;

    public PreguntaController(PreguntaService preguntaService, TemaService temaService,
            com.app.service.AuditService auditService) {
        this.preguntaService = preguntaService;
        this.temaService = temaService;
        this.auditService = auditService;
    }

    @GetMapping("/nueva")
    public String nuevaPregunta(@RequestParam(required = false) String tipo, Model model) {
        model.addAttribute("temas", temaService.listar());
        model.addAttribute("tipo", tipo);
        return "admin/pregunta-form";
    }

    @PostMapping("/crear")
    public String crearPregunta(
            @RequestParam String tipo,
            @RequestParam String enunciado,
            @RequestParam(required = false) Long temaId,
            @RequestParam(required = false) Boolean respuestaVF,
            @RequestParam(required = false) List<String> opcionTexto,
            @RequestParam(required = false) List<Integer> opcionCorrecta,
            @RequestParam(required = false) List<Integer> opcionCorrectaMultiple,
            RedirectAttributes redirectAttributes) {

        try {
            Pregunta pregunta;
            Tema tema = temaId != null ? temaService.buscarPorId(temaId).orElse(null) : null;

            switch (tipo) {
                case "VERDADERO_FALSO":
                    PreguntaVerdaderoFalso pvf = new PreguntaVerdaderoFalso();
                    pvf.setEnunciado(enunciado);
                    pvf.setTema(tema);
                    pvf.setRespuestaCorrecta(respuestaVF != null ? respuestaVF : false);
                    pregunta = pvf;
                    break;

                case "SELECCION_UNICA":
                    PreguntaSeleccionUnica psu = new PreguntaSeleccionUnica();
                    psu.setEnunciado(enunciado);
                    psu.setTema(tema);

                    if (opcionTexto != null) {
                        for (int i = 0; i < opcionTexto.size(); i++) {
                            if (opcionTexto.get(i) != null && !opcionTexto.get(i).isBlank()) {
                                Opcion opcion = new Opcion();
                                opcion.setTexto(opcionTexto.get(i));
                                opcion.setCorrecta(opcionCorrecta != null && opcionCorrecta.contains(i));
                                opcion.setPregunta(psu);
                                psu.getOpciones().add(opcion);
                            }
                        }
                    }
                    pregunta = psu;
                    break;

                case "SELECCION_MULTIPLE":
                    PreguntaSeleccionMultiple psm = new PreguntaSeleccionMultiple();
                    psm.setEnunciado(enunciado);
                    psm.setTema(tema);

                    if (opcionTexto != null) {
                        for (int i = 0; i < opcionTexto.size(); i++) {
                            if (opcionTexto.get(i) != null && !opcionTexto.get(i).isBlank()) {
                                Opcion opcion = new Opcion();
                                opcion.setTexto(opcionTexto.get(i));
                                opcion.setCorrecta(
                                        opcionCorrectaMultiple != null && opcionCorrectaMultiple.contains(i));
                                opcion.setPregunta(psm);
                                psm.getOpciones().add(opcion);
                            }
                        }
                    }
                    pregunta = psm;
                    break;

                default:
                    redirectAttributes.addFlashAttribute("error", "Tipo de pregunta no válido");
                    return "redirect:/admin";
            }

            preguntaService.guardar(pregunta);
            auditService.log("CREAR", "PREGUNTA", pregunta.getId(), "Enunciado: " + enunciado);
            redirectAttributes.addFlashAttribute("success", "Pregunta creada exitosamente");
            return "redirect:/admin";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear pregunta: " + e.getMessage());
            return "redirect:/admin/preguntas/nueva?tipo=" + tipo;
        }
    }

    @GetMapping("/editar/{id}")
    public String editarPregunta(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Pregunta pregunta = preguntaService.buscarPorId(id).orElse(null);
        if (pregunta == null) {
            redirectAttributes.addFlashAttribute("error", "Pregunta no encontrada");
            return "redirect:/admin";
        }

        model.addAttribute("pregunta", pregunta);
        model.addAttribute("temas", temaService.listar());
        model.addAttribute("tipoPregunta", pregunta.getTipoVista());
        return "admin/pregunta-edit";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizarPregunta(
            @PathVariable Long id,
            @RequestParam String enunciado,
            @RequestParam String tipo,
            @RequestParam(required = false) Long temaId,
            @RequestParam(required = false) Boolean respuestaVF,
            @RequestParam(required = false) List<String> opcionTexto,
            @RequestParam(required = false) List<Integer> opcionCorrecta,
            @RequestParam(required = false) List<Integer> opcionCorrectaMultiple,
            RedirectAttributes redirectAttributes) {

        try {
            Pregunta pregunta = preguntaService.buscarPorId(id).orElse(null);
            if (pregunta == null) {
                redirectAttributes.addFlashAttribute("error", "Pregunta no encontrada");
                return "redirect:/admin";
            }

            Tema tema = temaId != null ? temaService.buscarPorId(temaId).orElse(null) : null;
            pregunta.setEnunciado(enunciado);
            pregunta.setTema(tema);

            if (pregunta instanceof PreguntaVerdaderoFalso pvf) {
                pvf.setRespuestaCorrecta(respuestaVF != null ? respuestaVF : false);
            } else if (pregunta instanceof PreguntaSeleccionUnica psu) {
                updateOpciones(psu, opcionTexto, opcionCorrecta, false);
            } else if (pregunta instanceof PreguntaSeleccionMultiple psm) {
                updateOpciones(psm, opcionTexto, opcionCorrectaMultiple, true);
            }

            preguntaService.guardar(pregunta);
            auditService.log("ACTUALIZAR", "PREGUNTA", id, "Tipo: " + tipo);
            redirectAttributes.addFlashAttribute("success", "Pregunta actualizada exitosamente");
            return "redirect:/admin";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar pregunta: " + e.getMessage());
            return "redirect:/admin/preguntas/editar/" + id;
        }
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarPregunta(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            preguntaService.eliminar(id);
            auditService.log("ELIMINAR", "PREGUNTA", id, null);
            redirectAttributes.addFlashAttribute("success", "Pregunta eliminada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar pregunta: " + e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/eliminar-todas")
    public String eliminarTodas(RedirectAttributes redirectAttributes) {
        try {
            preguntaService.eliminarTodas();
            redirectAttributes.addFlashAttribute("success", "Todas las preguntas han sido eliminadas correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar preguntas: " + e.getMessage());
        }
        return "redirect:/admin";
    }

    private void updateOpciones(Pregunta pregunta, List<String> opcionTexto,
            List<Integer> opcionesCorrectas, boolean esMultiple) {
        List<Opcion> opciones;
        if (pregunta instanceof PreguntaSeleccionUnica psu) {
            opciones = psu.getOpciones();
        } else if (pregunta instanceof PreguntaSeleccionMultiple psm) {
            opciones = psm.getOpciones();
        } else {
            return;
        }

        // Remove existing options not in the update
        opciones.clear();

        // Add/update options
        if (opcionTexto != null) {
            for (int i = 0; i < opcionTexto.size(); i++) {
                if (opcionTexto.get(i) != null && !opcionTexto.get(i).isBlank()) {
                    Opcion opcion = new Opcion();
                    opcion.setTexto(opcionTexto.get(i));
                    opcion.setCorrecta(opcionesCorrectas != null && opcionesCorrectas.contains(i));
                    opcion.setPregunta(pregunta);
                    opciones.add(opcion);
                }
            }
        }
    }
}
