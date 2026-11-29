package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.FabricanteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FabricanteRepository extends JpaRepository<FabricanteEntity, String> {
    Optional<FabricanteEntity> findByRuc(String ruc);
    List<FabricanteEntity> findByDistrito(String distrito);
    List<FabricanteEntity> findByEstadoVerificacion(String estadoVerificacion);
    List<FabricanteEntity> findByEstado(String estado);
}
