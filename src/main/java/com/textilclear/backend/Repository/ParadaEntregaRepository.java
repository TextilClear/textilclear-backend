package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.ParadaEntregaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParadaEntregaRepository extends JpaRepository<ParadaEntregaEntity, Long> {
    List<ParadaEntregaEntity> findByRuta_IdOrderBySecuenciaParadaAsc(Long idRuta);
    List<ParadaEntregaEntity> findByPedido_Id(String idPedido);
}
