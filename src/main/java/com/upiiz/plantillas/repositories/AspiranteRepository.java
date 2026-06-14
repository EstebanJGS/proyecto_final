package com.upiiz.plantillas.repositories;

import com.upiiz.plantillas.entities.Aspirante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AspiranteRepository extends JpaRepository<Aspirante, Long> {

    boolean existsByEmailIgnoreCase(String email);

    long countByCarreraId(Long carreraId);
}
