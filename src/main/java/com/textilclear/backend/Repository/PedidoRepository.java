package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.PedidoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<PedidoEntity, String> {
    List<PedidoEntity> findAllByOrderByFechaCreacionDesc();
    List<PedidoEntity> findByComprador_IdUsuarioOrderByFechaCreacionDesc(String idComprador);
    List<PedidoEntity> findByLote_Id(String idLote);
    List<PedidoEntity> findByEstado(String estado);
    List<PedidoEntity> findByLote_Fabricante_IdUsuarioOrderByFechaCreacionDesc(String idFabricante);
    List<PedidoEntity> findByFechaCreacionBetweenOrderByFechaCreacionDesc(LocalDateTime inicio, LocalDateTime fin);
    List<PedidoEntity> findByLote_Fabricante_IdUsuarioAndFechaCreacionBetweenOrderByFechaCreacionDesc(
            String idFabricante, LocalDateTime inicio, LocalDateTime fin);

    Page<PedidoEntity> findAllByOrderByFechaCreacionDesc(Pageable pageable);
    Page<PedidoEntity> findByComprador_IdUsuarioOrderByFechaCreacionDesc(String idComprador, Pageable pageable);
    Page<PedidoEntity> findByLote_Fabricante_IdUsuarioOrderByFechaCreacionDesc(String idFabricante, Pageable pageable);
    Page<PedidoEntity> findByFechaCreacionBetweenOrderByFechaCreacionDesc(LocalDateTime inicio, LocalDateTime fin, Pageable pageable);
    Page<PedidoEntity> findByLote_Fabricante_IdUsuarioAndFechaCreacionBetweenOrderByFechaCreacionDesc(
            String idFabricante, LocalDateTime inicio, LocalDateTime fin, Pageable pageable);
}
