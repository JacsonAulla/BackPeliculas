package com.MediaWeseco.Back.repository;

import com.MediaWeseco.Back.models.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Integer> {
    // Útil si quieres buscar el plan por nombre desde el frontend en lugar de ID
    Optional<Plan> findByNombre(String nombre);
}