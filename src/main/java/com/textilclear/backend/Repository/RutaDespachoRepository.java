package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.RutaDespachoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RutaDespachoRepository extends JpaRepository<RutaDespachoEntity, Long> {
    List<RutaDespachoEntity> findByConductor_Id(String idConductor);
    List<RutaDespachoEntity> findByFechaAsignada(LocalDate fechaAsignada);
    List<RutaDespachoEntity> findByEstado(String estado);
}
