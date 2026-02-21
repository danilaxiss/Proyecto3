package com.app.service;

import com.app.entity.Tema;
import com.app.repository.TemaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TemaService {

    private final TemaRepository temaRepository;

    public TemaService(TemaRepository temaRepository) {
        this.temaRepository = temaRepository;
    }

    public List<Tema> listar() {
        return temaRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }

    public Optional<Tema> buscarPorId(Long id) {
        return temaRepository.findById(id);
    }

    public Tema guardar(Tema tema) {
        return temaRepository.save(tema);
    }

    public void eliminar(Long id) {
        temaRepository.deleteById(id);
    }
}
