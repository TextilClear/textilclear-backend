package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.PreferenciaNotificacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PreferenciaNotificacionRepository extends JpaRepository<PreferenciaNotificacionEntity, String> {
    List<PreferenciaNotificacionEntity> findByOfertasRelampagoActivasTrue();
}
