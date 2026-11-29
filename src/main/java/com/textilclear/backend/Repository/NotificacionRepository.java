package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.NotificacionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificacionRepository extends JpaRepository<NotificacionEntity, Long> {
    List<NotificacionEntity> findByUsuario_IdOrderByFechaCreacionDesc(String idUsuario);
    Page<NotificacionEntity> findByUsuario_IdOrderByFechaCreacionDesc(String idUsuario, Pageable pageable);
    long countByUsuario_IdAndLeidaFalse(String idUsuario);
}
