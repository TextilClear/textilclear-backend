package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.AuditoriaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditoriaRepository extends JpaRepository<AuditoriaEntity, Long> {
    List<AuditoriaEntity> findAllByOrderByFechaHoraDesc();
    List<AuditoriaEntity> findByNombreTablaOrderByFechaHoraDesc(String nombreTabla);
    List<AuditoriaEntity> findByNombreTablaAndIdRegistroAfectadoOrderByFechaHoraDesc(String nombreTabla, String idRegistroAfectado);
    List<AuditoriaEntity> findByUsuario_IdOrderByFechaHoraDesc(String idUsuario);
    List<AuditoriaEntity> findByTipoOperacionOrderByFechaHoraDesc(String tipoOperacion);

    Page<AuditoriaEntity> findAllByOrderByFechaHoraDesc(Pageable pageable);
    Page<AuditoriaEntity> findByNombreTablaOrderByFechaHoraDesc(String nombreTabla, Pageable pageable);
    Page<AuditoriaEntity> findByTipoOperacionOrderByFechaHoraDesc(String tipoOperacion, Pageable pageable);
    Page<AuditoriaEntity> findByNombreTablaAndTipoOperacionOrderByFechaHoraDesc(String nombreTabla, String tipoOperacion, Pageable pageable);
}
