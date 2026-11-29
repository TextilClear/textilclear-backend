package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.TransaccionCustodiaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransaccionCustodiaRepository extends JpaRepository<TransaccionCustodiaEntity, String> {
    Optional<TransaccionCustodiaEntity> findByPedido_Id(String idPedido);
    List<TransaccionCustodiaEntity> findByEstado(String estado);
}
