package com.MediaWeseco.Back.repository;

import com.MediaWeseco.Back.models.Contenido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContenidoRepository extends JpaRepository<Contenido, Long> {
    // JpaRepository ya trae findById, save, delete, etc.
    // No necesitamos nada especial por ahora.
}