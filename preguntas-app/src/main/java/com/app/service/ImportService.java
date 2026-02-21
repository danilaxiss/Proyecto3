package com.app.service;

import com.app.entity.Opcion;
import com.app.entity.Pregunta;
import com.app.entity.PreguntaSeleccionMultiple;
import com.app.entity.PreguntaSeleccionUnica;
import com.app.entity.PreguntaVerdaderoFalso;
import com.app.entity.Tema;
import com.app.repository.TemaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Service
public class ImportService {

    private final PreguntaService preguntaService;
    private final TemaRepository temaRepository;

    public ImportService(PreguntaService preguntaService, TemaRepository temaRepository) {
        this.preguntaService = preguntaService;
        this.temaRepository = temaRepository;
    }

    @Transactional
    public int importarPreguntas(MultipartFile file) throws Exception {
        int count = 0;
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#") || line.startsWith("TIPO;")) {
                    continue;
                }

                String[] parts = line.split(";");
                if (parts.length < 4) {
                    continue;
                }

                String tipo = parts[0].trim().toUpperCase();
                String temaNombre = parts[1].trim();
                String enunciado = parts[2].trim();
                String correcta = parts[3].trim();

                Tema tema = temaRepository.findByNombre(temaNombre)
                        .orElseGet(() -> temaRepository.save(new Tema(temaNombre)));

                Pregunta pregunta = null;

                switch (tipo) {
                    case "VERDADERO_FALSO":
                        PreguntaVerdaderoFalso pvf = new PreguntaVerdaderoFalso();
                        pvf.setEnunciado(enunciado);
                        pvf.setTema(tema);
                        pvf.setRespuestaCorrecta(Boolean.parseBoolean(correcta));
                        pregunta = pvf;
                        break;

                    case "SELECCION_UNICA":
                        PreguntaSeleccionUnica psu = new PreguntaSeleccionUnica();
                        psu.setEnunciado(enunciado);
                        psu.setTema(tema);
                        int correctaIndex = Integer.parseInt(correcta);
                        for (int i = 4; i < parts.length; i++) {
                            String textoOpcion = parts[i].trim();
                            if (!textoOpcion.isEmpty()) {
                                Opcion opcion = new Opcion();
                                opcion.setTexto(textoOpcion);
                                opcion.setCorrecta((i - 4) == correctaIndex);
                                opcion.setPregunta(psu);
                                psu.getOpciones().add(opcion);
                            }
                        }
                        pregunta = psu;
                        break;

                    case "SELECCION_MULTIPLE":
                        PreguntaSeleccionMultiple psm = new PreguntaSeleccionMultiple();
                        psm.setEnunciado(enunciado);
                        psm.setTema(tema);
                        List<String> correctasIndices = Arrays.asList(correcta.split(","));
                        for (int i = 4; i < parts.length; i++) {
                            String textoOpcion = parts[i].trim();
                            if (!textoOpcion.isEmpty()) {
                                Opcion opcion = new Opcion();
                                opcion.setTexto(textoOpcion);
                                opcion.setCorrecta(correctasIndices.contains(String.valueOf(i - 4)));
                                opcion.setPregunta(psm);
                                psm.getOpciones().add(opcion);
                            }
                        }
                        pregunta = psm;
                        break;
                }

                if (pregunta != null) {
                    preguntaService.guardar(pregunta);
                    count++;
                }
            }
        }
        return count;
    }
}
