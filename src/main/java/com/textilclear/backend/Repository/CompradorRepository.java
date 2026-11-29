package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.CompradorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompradorRepository extends JpaRepository<CompradorEntity, String> {
    Optional<CompradorEntity> findByDniORuc(String dniORuc);
    List<CompradorEntity> findByEstado(String estado);
}
