package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.ResenaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResenaRepository extends JpaRepository<ResenaEntity, Long> {
    List<ResenaEntity> findAllByOrderByFechaCreacionDesc();
    Page<ResenaEntity> findAllByOrderByFechaCreacionDesc(Pageable pageable);
    List<ResenaEntity> findByFabricante_IdUsuarioOrderByFechaCreacionDesc(String idFabricante);
    List<ResenaEntity> findByComprador_IdUsuarioOrderByFechaCreacionDesc(String idComprador);
    List<ResenaEntity> findByPedido_Id(String idPedido);
    boolean existsByPedido_Id(String idPedido);
    List<ResenaEntity> findByEstado(String estado);
}
