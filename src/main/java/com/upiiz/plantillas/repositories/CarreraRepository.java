package com.upiiz.plantillas.repositories;

import com.upiiz.plantillas.entities.Carrera;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarreraRepository extends JpaRepository<Carrera, Long> {

    boolean existsByNombreIgnoreCase(String nombre);
}
