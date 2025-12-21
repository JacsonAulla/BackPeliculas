package com.MediaWeseco.Back.repository;

import com.MediaWeseco.Back.models.Serie;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SerieRepository extends JpaRepository<Serie, Long> {
    Optional<Serie> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Serie> findByEstaActivoTrue();
}