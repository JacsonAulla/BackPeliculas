package com.MediaWeseco.Back.repository;

import com.MediaWeseco.Back.models.Pelicula;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PeliculaRepository extends JpaRepository<Pelicula, Long> {

    Optional<Pelicula> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Pelicula> findByEstaActivoTrue();
}