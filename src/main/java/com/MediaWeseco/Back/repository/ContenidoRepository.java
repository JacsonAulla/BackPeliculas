package com.MediaWeseco.Back.repository;

import com.MediaWeseco.Back.models.Contenido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContenidoRepository extends JpaRepository<Contenido, Long> {
    boolean existsBySlug(String slug);
}