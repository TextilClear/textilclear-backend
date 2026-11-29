package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.MensajeContactoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MensajeContactoRepository extends JpaRepository<MensajeContactoEntity, Long> {
    List<MensajeContactoEntity> findAllByOrderByFechaCreacionDesc();
}
