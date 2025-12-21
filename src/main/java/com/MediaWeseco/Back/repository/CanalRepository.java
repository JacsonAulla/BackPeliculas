package com.MediaWeseco.Back.repository;

import com.MediaWeseco.Back.models.Canal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CanalRepository extends JpaRepository<Canal, Long> {
    Optional<Canal> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Canal> findByEstaActivoTrue();
}