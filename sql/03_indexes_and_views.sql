-- ============================================================================
-- TEXTILCLEAR - SCRIPT 03: INDICES DE RENDIMIENTO Y VISTAS DE REPORTES
-- Motor: PostgreSQL 18+
-- Base de datos destino: textilclear_db
-- Esquema: tx
-- ============================================================================

SET search_path TO tx, public;

-- ============================================================================
-- INDICES PARA CONSULTAS FRECUENTES Y FILTROS (US06, US07, US10, US12)
-- ============================================================================
CREATE INDEX IF NOT EXISTS idx_lotes_fabricante        ON tx.tm_lotes (id_fabricante);
CREATE INDEX IF NOT EXISTS idx_lotes_estado            ON tx.tm_lotes (estado);
CREATE INDEX IF NOT EXISTS idx_lotes_tipo_material     ON tx.tm_lotes (tipo_producto, material);
CREATE INDEX IF NOT EXISTS idx_lotes_fecha             ON tx.tm_lotes (fecha_creacion DESC);

CREATE INDEX IF NOT EXISTS idx_fabricantes_distrito    ON tx.tm_fabricantes (distrito);
CREATE INDEX IF NOT EXISTS idx_fabricantes_verif       ON tx.tm_fabricantes (estado_verificacion);

CREATE INDEX IF NOT EXISTS idx_ofertas_estado_exp      ON tx.tm_ofertas_relampago (estado, fecha_expiracion);

CREATE INDEX IF NOT EXISTS idx_pedidos_comprador       ON tx.tm_pedidos (id_comprador);
CREATE INDEX IF NOT EXISTS idx_pedidos_lote            ON tx.tm_pedidos (id_lote);
CREATE INDEX IF NOT EXISTS idx_pedidos_estado_fecha    ON tx.tm_pedidos (estado, fecha_creacion DESC);

CREATE INDEX IF NOT EXISTS idx_custodia_estado         ON tx.tm_transacciones_custodia (estado);
CREATE INDEX IF NOT EXISTS idx_rutas_conductor_fecha   ON tx.tm_rutas_despacho (id_conductor, fecha_asignada);
CREATE INDEX IF NOT EXISTS idx_paradas_ruta_seq        ON tx.tm_paradas_entrega (id_ruta, secuencia_parada);
CREATE INDEX IF NOT EXISTS idx_resenas_fabricante      ON tx.tm_resenas (id_fabricante);
CREATE INDEX IF NOT EXISTS idx_auditoria_tabla_fecha   ON tx.tm_auditoria (nombre_tabla, fecha_hora DESC);
CREATE INDEX IF NOT EXISTS idx_auditoria_usuario       ON tx.tm_auditoria (id_usuario);
CREATE INDEX IF NOT EXISTS idx_notificaciones_usuario  ON tx.tm_notificaciones (id_usuario, leida, fecha_creacion DESC);

-- ============================================================================
-- VISTAS ANALITICAS PARA REPORTES Y TOMA DE DECISIONES (US12 / RUBRICA TF)
-- ============================================================================

-- Vista 1: Reporte consolidado de ventas y liquidez por fabricante
CREATE OR REPLACE VIEW tx.vw_reporte_ventas_fabricante AS
SELECT
    f.id_usuario                                         AS id_fabricante,
    f.ruc,
    f.razon_social,
    f.distrito,
    f.estado_verificacion,
    COUNT(DISTINCT l.id)                                 AS total_lotes_publicados,
    COUNT(DISTINCT l.id) FILTER (WHERE l.estado = 'DISPONIBLE') AS lotes_disponibles,
    COUNT(DISTINCT l.id) FILTER (WHERE l.estado = 'VENDIDO')    AS lotes_vendidos,
    COUNT(DISTINCT p.id)                                 AS total_pedidos,
    COALESCE(SUM(p.monto_total) FILTER (WHERE p.estado = 'ENTREGADO'), 0.00) AS ingresos_liberados,
    COALESCE(SUM(tc.monto_retenido) FILTER (WHERE tc.estado = 'RETENIDO'), 0.00) AS fondos_en_custodia,
    COALESCE(SUM(l.cantidad) FILTER (WHERE l.estado = 'VENDIDO'), 0) AS unidades_liquidadas
FROM tx.tm_fabricantes f
LEFT JOIN tx.tm_lotes l ON l.id_fabricante = f.id_usuario
LEFT JOIN tx.tm_pedidos p ON p.id_lote = l.id
LEFT JOIN tx.tm_transacciones_custodia tc ON tc.id_pedido = p.id
GROUP BY f.id_usuario, f.ruc, f.razon_social, f.distrito, f.estado_verificacion;

-- Vista 2: Distribucion de sobrestock por tipo de producto y material
CREATE OR REPLACE VIEW tx.vw_reporte_sobrestock_categoria AS
SELECT
    l.tipo_producto,
    l.material,
    COUNT(l.id)                                          AS cantidad_lotes,
    SUM(l.cantidad)                                      AS unidades_totales,
    ROUND(AVG(l.precio_unitario), 2)                     AS precio_unitario_promedio,
    ROUND(AVG(l.precio_sugerido_ia), 2)                  AS precio_ia_promedio,
    SUM(l.precio_total)                                  AS valor_total_inventario,
    COUNT(l.id) FILTER (WHERE l.estado = 'DISPONIBLE')   AS lotes_activos,
    COUNT(l.id) FILTER (WHERE l.estado = 'VENDIDO')      AS lotes_liquidados
FROM tx.tm_lotes l
GROUP BY l.tipo_producto, l.material;

-- Vista 3: Salud financiera del modulo de custodia (Escrow)
CREATE OR REPLACE VIEW tx.vw_reporte_custodia_escrow AS
SELECT
    tc.estado                                            AS estado_custodia,
    COUNT(tc.id)                                         AS total_transacciones,
    COALESCE(SUM(tc.monto_retenido), 0.00)               AS monto_acumulado
FROM tx.tm_transacciones_custodia tc
GROUP BY tc.estado;

-- Vista 4: Ranking de reputacion de talleres textiles
CREATE OR REPLACE VIEW tx.vw_ranking_fabricantes AS
SELECT
    f.id_usuario                                         AS id_fabricante,
    f.razon_social,
    f.distrito,
    f.estado_verificacion,
    COUNT(r.id)                                          AS total_resenas,
    COALESCE(ROUND(AVG(r.calificacion)::NUMERIC, 2), 0.00) AS promedio_calificacion
FROM tx.tm_fabricantes f
LEFT JOIN tx.tm_resenas r ON r.id_fabricante = f.id_usuario AND r.estado = 'PUBLICADA'
GROUP BY f.id_usuario, f.razon_social, f.distrito, f.estado_verificacion
ORDER BY promedio_calificacion DESC, total_resenas DESC;
