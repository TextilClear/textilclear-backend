package com.textilclear.backend.Repository;

import com.textilclear.backend.Entity.LoteEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LoteRepository extends JpaRepository<LoteEntity, String> {

    List<LoteEntity> findAllByOrderByFechaCreacionDesc();

    List<LoteEntity> findByEstadoOrderByFechaCreacionDesc(String estado);

    List<LoteEntity> findByFabricante_IdUsuarioOrderByFechaCreacionDesc(String idFabricante);

    List<LoteEntity> findByTipoProducto(String tipoProducto);

    List<LoteEntity> findByMaterial(String material);

    @Query("SELECT l FROM LoteEntity l JOIN l.fabricante f WHERE " +
            "(:search = '' OR LOWER(l.titulo) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "   OR LOWER(l.material) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "   OR LOWER(f.razonSocial) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "   OR LOWER(f.distrito) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
            "(:tipoProducto = '' OR l.tipoProducto = :tipoProducto) AND " +
            "(:material = '' OR LOWER(l.material) LIKE LOWER(CONCAT('%', :material, '%'))) AND " +
            "(:distrito = '' OR LOWER(f.distrito) LIKE LOWER(CONCAT('%', :distrito, '%'))) AND " +
            "(:minCantidad IS NULL OR l.cantidad >= :minCantidad) AND " +
            "(:minPrecio IS NULL OR l.precioUnitario >= :minPrecio) AND " +
            "(:maxPrecio IS NULL OR l.precioUnitario <= :maxPrecio) AND " +
            "(:estado = '' OR l.estado = :estado) " +
            "ORDER BY l.fechaCreacion DESC")
    List<LoteEntity> filtrarLotesAvanzado(
            @Param("search") String search,
            @Param("tipoProducto") String tipoProducto,
            @Param("material") String material,
            @Param("distrito") String distrito,
            @Param("minCantidad") Integer minCantidad,
            @Param("minPrecio") BigDecimal minPrecio,
            @Param("maxPrecio") BigDecimal maxPrecio,
            @Param("estado") String estado
    );

    @Query("SELECT l FROM LoteEntity l JOIN l.fabricante f WHERE " +
            "(:search = '' OR LOWER(l.titulo) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "   OR LOWER(l.material) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "   OR LOWER(f.razonSocial) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "   OR LOWER(f.distrito) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
            "(:tipoProducto = '' OR l.tipoProducto = :tipoProducto) AND " +
            "(:material = '' OR LOWER(l.material) LIKE LOWER(CONCAT('%', :material, '%'))) AND " +
            "(:distrito = '' OR LOWER(f.distrito) LIKE LOWER(CONCAT('%', :distrito, '%'))) AND " +
            "(:minCantidad IS NULL OR l.cantidad >= :minCantidad) AND " +
            "(:minPrecio IS NULL OR l.precioUnitario >= :minPrecio) AND " +
            "(:maxPrecio IS NULL OR l.precioUnitario <= :maxPrecio) AND " +
            "(:estado = '' OR l.estado = :estado) AND " +
            "(:soloOfertas = false OR EXISTS (" +
            "   SELECT o.id FROM OfertaRelampagoEntity o WHERE o.lote = l AND o.estado = 'ACTIVA' AND o.fechaExpiracion > :ahora" +
            ")) " +
            "ORDER BY l.fechaCreacion DESC")
    Page<LoteEntity> filtrarLotesAvanzadoPaginado(
            @Param("search") String search,
            @Param("tipoProducto") String tipoProducto,
            @Param("material") String material,
            @Param("distrito") String distrito,
            @Param("minCantidad") Integer minCantidad,
            @Param("minPrecio") BigDecimal minPrecio,
            @Param("maxPrecio") BigDecimal maxPrecio,
            @Param("estado") String estado,
            @Param("soloOfertas") boolean soloOfertas,
            @Param("ahora") LocalDateTime ahora,
            Pageable pageable
    );
}
