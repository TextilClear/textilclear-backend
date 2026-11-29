package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.OfertaRelampagoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OfertaRelampagoRepository extends JpaRepository<OfertaRelampagoEntity, Long> {
    Optional<OfertaRelampagoEntity> findFirstByLote_IdAndEstadoOrderByIdDesc(String idLote, String estado);
    List<OfertaRelampagoEntity> findByLote_IdAndEstado(String idLote, String estado);
    List<OfertaRelampagoEntity> findByEstado(String estado);
    List<OfertaRelampagoEntity> findByEstadoAndFechaExpiracionAfterOrderByFechaExpiracionAsc(String estado, LocalDateTime now);
    Page<OfertaRelampagoEntity> findByEstadoAndFechaExpiracionAfterAndLote_EstadoOrderByFechaExpiracionAsc(
            String estado, LocalDateTime now, String estadoLote, Pageable pageable);
}
