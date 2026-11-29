package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.ImagenLoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImagenLoteRepository extends JpaRepository<ImagenLoteEntity, Long> {
    List<ImagenLoteEntity> findByLote_IdOrderByOrdenAsc(String idLote);
}
