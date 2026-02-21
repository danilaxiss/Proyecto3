package com.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.app.entity.Tema;

public interface TemaRepository extends JpaRepository<Tema, Long> {
    java.util.Optional<Tema> findByNombre(String nombre);
}
