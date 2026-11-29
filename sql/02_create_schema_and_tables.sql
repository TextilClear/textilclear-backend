-- ============================================================================
-- TEXTILCLEAR - SCRIPT 02: CREACION DE ESQUEMA, TABLAS Y RESTRICCIONES (FK/CHECK)
-- Motor: PostgreSQL 18+
-- Base de datos destino: textilclear_db
-- Esquema: tx
-- ============================================================================
-- Todas las relaciones referenciales (FOREIGN KEY), claves unicas y reglas
-- de dominio (CHECK) estan definidas y garantizadas directamente en PostgreSQL.
-- Spring Boot valida contra este esquema mediante hibernate.ddl-auto=validate.
-- ============================================================================

CREATE SCHEMA IF NOT EXISTS tx;
SET search_path TO tx, public;

-- Limpieza controlada en orden inverso de dependencias (solo si se reinstala)
DROP VIEW IF EXISTS tx.vw_ranking_fabricantes CASCADE;
DROP VIEW IF EXISTS tx.vw_reporte_custodia_escrow CASCADE;
DROP VIEW IF EXISTS tx.vw_reporte_sobrestock_categoria CASCADE;
DROP VIEW IF EXISTS tx.vw_reporte_ventas_fabricante CASCADE;

DROP TABLE IF EXISTS tx.tm_mensajes_contacto CASCADE;
DROP TABLE IF EXISTS tx.tm_notificaciones CASCADE;
DROP TABLE IF EXISTS tx.tm_preferencias_notificacion CASCADE;
DROP TABLE IF EXISTS tx.tm_auditoria CASCADE;
DROP TABLE IF EXISTS tx.tm_resenas CASCADE;
DROP TABLE IF EXISTS tx.tm_paradas_entrega CASCADE;
DROP TABLE IF EXISTS tx.tm_rutas_despacho CASCADE;
DROP TABLE IF EXISTS tx.tm_transacciones_custodia CASCADE;
DROP TABLE IF EXISTS tx.tm_pedidos CASCADE;
DROP TABLE IF EXISTS tx.tm_ofertas_relampago CASCADE;
DROP TABLE IF EXISTS tx.tm_imagenes_lote CASCADE;
DROP TABLE IF EXISTS tx.tm_lotes CASCADE;
DROP TABLE IF EXISTS tx.tm_compradores CASCADE;
DROP TABLE IF EXISTS tx.tm_fabricantes CASCADE;
DROP TABLE IF EXISTS tx.tm_usuarios CASCADE;

-- ============================================================================
-- 1. TM_USUARIOS (Entidad base de autenticacion y roles)
-- ============================================================================
CREATE TABLE tx.tm_usuarios (
    id              VARCHAR(36)  NOT NULL,
    correo          VARCHAR(100) NOT NULL,
    contrasena_hash VARCHAR(255) NOT NULL,
    telefono        VARCHAR(9)   NOT NULL,
    rol             VARCHAR(20)  NOT NULL,
    estado          VARCHAR(15)  NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_tm_usuarios PRIMARY KEY (id),
    CONSTRAINT uq_tm_usuarios_correo UNIQUE (correo),
    CONSTRAINT ck_tm_usuarios_rol CHECK (rol IN ('FABRICANTE', 'COMPRADOR', 'CONDUCTOR', 'ADMIN')),
    CONSTRAINT ck_tm_usuarios_estado CHECK (estado IN ('ACTIVO', 'INACTIVO', 'SUSPENDIDO')),
    CONSTRAINT ck_tm_usuarios_telefono CHECK (telefono ~ '^[0-9]{9}$')
);

-- ============================================================================
-- 2. TM_FABRICANTES (Talleres de confeccion y PYMEs textiles - Hereda de Usuario)
-- ============================================================================
CREATE TABLE tx.tm_fabricantes (
    id_usuario          VARCHAR(36)  NOT NULL,
    ruc                 VARCHAR(11)  NOT NULL,
    razon_social        VARCHAR(150) NOT NULL,
    direccion_taller    VARCHAR(200) NOT NULL,
    distrito            VARCHAR(50)  NOT NULL,
    estado_verificacion VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE',
    documento_url       VARCHAR(255),
    estado              VARCHAR(15)  NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT pk_tm_fabricantes PRIMARY KEY (id_usuario),
    CONSTRAINT uq_tm_fabricantes_ruc UNIQUE (ruc),
    CONSTRAINT fk_fabricante_usuario FOREIGN KEY (id_usuario)
        REFERENCES tx.tm_usuarios (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_tm_fabricantes_ruc CHECK (ruc ~ '^[0-9]{11}$'),
    CONSTRAINT ck_tm_fabricantes_verif CHECK (estado_verificacion IN ('PENDIENTE', 'VERIFICADO', 'RECHAZADO')),
    CONSTRAINT ck_tm_fabricantes_estado CHECK (estado IN ('ACTIVO', 'INACTIVO'))
);

-- ============================================================================
-- 3. TM_COMPRADORES (Revendedores y comerciantes - Hereda de Usuario)
-- ============================================================================
CREATE TABLE tx.tm_compradores (
    id_usuario        VARCHAR(36)  NOT NULL,
    nombre_completo   VARCHAR(120) NOT NULL,
    dni_o_ruc         VARCHAR(11)  NOT NULL,
    direccion_entrega VARCHAR(200) NOT NULL,
    estado            VARCHAR(15)  NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT pk_tm_compradores PRIMARY KEY (id_usuario),
    CONSTRAINT fk_comprador_usuario FOREIGN KEY (id_usuario)
        REFERENCES tx.tm_usuarios (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_tm_compradores_doc CHECK (dni_o_ruc ~ '^[0-9]{8,11}$'),
    CONSTRAINT ck_tm_compradores_estado CHECK (estado IN ('ACTIVO', 'BLOQUEADO'))
);

-- ============================================================================
-- 4. TM_LOTES (Catalogo de sobrestock textil)
-- ============================================================================
CREATE TABLE tx.tm_lotes (
    id                 VARCHAR(36)    NOT NULL,
    id_fabricante      VARCHAR(36)    NOT NULL,
    titulo             VARCHAR(120)   NOT NULL,
    tipo_producto      VARCHAR(30)    NOT NULL,
    material           VARCHAR(50)    NOT NULL,
    cantidad           INTEGER        NOT NULL,
    precio_unitario    NUMERIC(10, 2) NOT NULL,
    precio_total       NUMERIC(10, 2) NOT NULL,
    precio_sugerido_ia NUMERIC(10, 2),
    estado             VARCHAR(20)    NOT NULL DEFAULT 'DISPONIBLE',
    fecha_creacion     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_tm_lotes PRIMARY KEY (id),
    CONSTRAINT fk_lote_fabricante FOREIGN KEY (id_fabricante)
        REFERENCES tx.tm_fabricantes (id_usuario) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_tm_lotes_tipo CHECK (tipo_producto IN ('PRENDA_CONFECCIONADA', 'ROLLO_DE_TELA', 'INSUMO_TEXTIL')),
    CONSTRAINT ck_tm_lotes_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_tm_lotes_precio_unit CHECK (precio_unitario > 0),
    CONSTRAINT ck_tm_lotes_precio_tot CHECK (precio_total > 0),
    CONSTRAINT ck_tm_lotes_estado CHECK (estado IN ('DISPONIBLE', 'RESERVADO', 'VENDIDO', 'PAUSADO'))
);

-- ============================================================================
-- 5. TM_IMAGENES_LOTE (Galeria de 1 a 5 fotos por lote)
-- ============================================================================
CREATE TABLE tx.tm_imagenes_lote (
    id         BIGSERIAL    NOT NULL,
    id_lote    VARCHAR(36)  NOT NULL,
    url_imagen VARCHAR(255) NOT NULL,
    orden      INTEGER      NOT NULL DEFAULT 1,
    estado     VARCHAR(15)  NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT pk_tm_imagenes_lote PRIMARY KEY (id),
    CONSTRAINT fk_imagen_lote FOREIGN KEY (id_lote)
        REFERENCES tx.tm_lotes (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_tm_imagenes_orden CHECK (orden BETWEEN 1 AND 5),
    CONSTRAINT ck_tm_imagenes_estado CHECK (estado IN ('ACTIVO', 'ELIMINADO'))
);

-- ============================================================================
-- 6. TM_OFERTAS_RELAMPAGO (Liquidaciones temporales hasta 72 horas)
-- ============================================================================
CREATE TABLE tx.tm_ofertas_relampago (
    id                   BIGSERIAL     NOT NULL,
    id_lote              VARCHAR(36)   NOT NULL,
    porcentaje_descuento NUMERIC(5, 2) NOT NULL,
    fecha_expiracion     TIMESTAMP     NOT NULL,
    estado               VARCHAR(15)   NOT NULL DEFAULT 'ACTIVA',
    CONSTRAINT pk_tm_ofertas_relampago PRIMARY KEY (id),
    CONSTRAINT fk_oferta_lote FOREIGN KEY (id_lote)
        REFERENCES tx.tm_lotes (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_tm_ofertas_desc CHECK (porcentaje_descuento > 0 AND porcentaje_descuento <= 80),
    CONSTRAINT ck_tm_ofertas_estado CHECK (estado IN ('ACTIVA', 'FINALIZADA', 'CANCELADA'))
);

-- Solo una oferta relampago ACTIVA por lote a la vez
CREATE UNIQUE INDEX uq_oferta_activa_por_lote
    ON tx.tm_ofertas_relampago (id_lote)
    WHERE estado = 'ACTIVA';

-- ============================================================================
-- 7. TM_PEDIDOS (Ordenes de compra de lotes)
-- ============================================================================
CREATE TABLE tx.tm_pedidos (
    id              VARCHAR(36)    NOT NULL,
    id_comprador    VARCHAR(36)    NOT NULL,
    id_lote         VARCHAR(36)    NOT NULL,
    direccion_envio VARCHAR(200)   NOT NULL,
    costo_envio     NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    monto_total     NUMERIC(10, 2) NOT NULL,
    estado          VARCHAR(25)    NOT NULL DEFAULT 'EN_CUSTODIA',
    fecha_creacion  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_tm_pedidos PRIMARY KEY (id),
    CONSTRAINT fk_pedido_comprador FOREIGN KEY (id_comprador)
        REFERENCES tx.tm_compradores (id_usuario) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_pedido_lote FOREIGN KEY (id_lote)
        REFERENCES tx.tm_lotes (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_tm_pedidos_envio CHECK (costo_envio >= 0),
    CONSTRAINT ck_tm_pedidos_monto CHECK (monto_total >= 0),
    CONSTRAINT ck_tm_pedidos_estado CHECK (estado IN ('EN_ESPERA_PAGO', 'EN_CUSTODIA', 'EN_CAMINO', 'ENTREGADO', 'DISPUTADO', 'CANCELADO'))
);

-- ============================================================================
-- 8. TM_TRANSACCIONES_CUSTODIA (Pago protegido Escrow 1:1 con Pedido)
-- ============================================================================
CREATE TABLE tx.tm_transacciones_custodia (
    id                  VARCHAR(36)    NOT NULL,
    id_pedido           VARCHAR(36)    NOT NULL,
    monto_retenido      NUMERIC(10, 2) NOT NULL,
    estado              VARCHAR(20)    NOT NULL DEFAULT 'RETENIDO',
    referencia_pasarela VARCHAR(100)   NOT NULL,
    fecha_liberacion    TIMESTAMP,
    CONSTRAINT pk_tm_transacciones_custodia PRIMARY KEY (id),
    CONSTRAINT uq_custodia_pedido UNIQUE (id_pedido),
    CONSTRAINT uq_custodia_referencia UNIQUE (referencia_pasarela),
    CONSTRAINT fk_custodia_pedido FOREIGN KEY (id_pedido)
        REFERENCES tx.tm_pedidos (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_custodia_monto CHECK (monto_retenido >= 0),
    CONSTRAINT ck_custodia_estado CHECK (estado IN ('RETENIDO', 'LIBERADO', 'REEMBOLSADO'))
);

-- ============================================================================
-- 9. TM_RUTAS_DESPACHO (Hojas de ruta logisticas en Lima Metropolitana)
-- ============================================================================
CREATE TABLE tx.tm_rutas_despacho (
    id             BIGSERIAL   NOT NULL,
    id_conductor   VARCHAR(36) NOT NULL,
    fecha_asignada DATE        NOT NULL DEFAULT CURRENT_DATE,
    estado         VARCHAR(20) NOT NULL DEFAULT 'PLANIFICADA',
    CONSTRAINT pk_tm_rutas_despacho PRIMARY KEY (id),
    CONSTRAINT fk_ruta_conductor FOREIGN KEY (id_conductor)
        REFERENCES tx.tm_usuarios (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_ruta_estado CHECK (estado IN ('PLANIFICADA', 'EN_PROCESO', 'COMPLETADA', 'CANCELADA'))
);

-- ============================================================================
-- 10. TM_PARADAS_ENTREGA (Puntos ordenados dentro de una ruta)
-- ============================================================================
CREATE TABLE tx.tm_paradas_entrega (
    id               BIGSERIAL   NOT NULL,
    id_ruta          BIGINT      NOT NULL,
    id_pedido        VARCHAR(36) NOT NULL,
    secuencia_parada INTEGER     NOT NULL,
    estado           VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    CONSTRAINT pk_tm_paradas_entrega PRIMARY KEY (id),
    CONSTRAINT fk_parada_ruta FOREIGN KEY (id_ruta)
        REFERENCES tx.tm_rutas_despacho (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_parada_pedido FOREIGN KEY (id_pedido)
        REFERENCES tx.tm_pedidos (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_parada_secuencia CHECK (secuencia_parada > 0),
    CONSTRAINT ck_parada_estado CHECK (estado IN ('PENDIENTE', 'ENTREGADO', 'REPROGRAMADO', 'FALLIDO'))
);

-- ============================================================================
-- 11. TM_RESENAS (Valoraciones 1 a 5 estrellas de compradores a fabricantes)
-- ============================================================================
CREATE TABLE tx.tm_resenas (
    id             BIGSERIAL   NOT NULL,
    id_pedido      VARCHAR(36) NOT NULL,
    id_fabricante  VARCHAR(36) NOT NULL,
    id_comprador   VARCHAR(36) NOT NULL,
    calificacion   INTEGER     NOT NULL,
    comentario     TEXT,
    estado         VARCHAR(15) NOT NULL DEFAULT 'PUBLICADA',
    fecha_creacion TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_tm_resenas PRIMARY KEY (id),
    CONSTRAINT uq_resena_pedido UNIQUE (id_pedido),
    CONSTRAINT fk_resena_pedido FOREIGN KEY (id_pedido)
        REFERENCES tx.tm_pedidos (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_resena_fabricante FOREIGN KEY (id_fabricante)
        REFERENCES tx.tm_fabricantes (id_usuario) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_resena_comprador FOREIGN KEY (id_comprador)
        REFERENCES tx.tm_compradores (id_usuario) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_resena_calificacion CHECK (calificacion BETWEEN 1 AND 5),
    CONSTRAINT ck_resena_estado CHECK (estado IN ('PUBLICADA', 'MODERADA', 'OCULTA'))
);

-- ============================================================================
-- 12. TM_AUDITORIA (Registro inmutable de trazabilidad y logs via Repository)
-- ============================================================================
CREATE TABLE tx.tm_auditoria (
    id                   BIGSERIAL   NOT NULL,
    id_usuario           VARCHAR(36),
    nombre_tabla         VARCHAR(40) NOT NULL,
    id_registro_afectado VARCHAR(36) NOT NULL,
    tipo_operacion       VARCHAR(10) NOT NULL,
    datos_anteriores     TEXT,
    datos_nuevos         TEXT,
    direccion_ip         VARCHAR(45) NOT NULL DEFAULT '127.0.0.1',
    estado               VARCHAR(15) NOT NULL DEFAULT 'EXITOSO',
    fecha_hora           TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_tm_auditoria PRIMARY KEY (id),
    CONSTRAINT fk_auditoria_usuario FOREIGN KEY (id_usuario)
        REFERENCES tx.tm_usuarios (id) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_auditoria_operacion CHECK (tipo_operacion IN ('INSERT', 'UPDATE', 'DELETE', 'LOGIN', 'EXPORT'))
);

-- ============================================================================
-- 13. TM_PREFERENCIAS_NOTIFICACION (US08: Configuracion de alertas por usuario)
-- ============================================================================
CREATE TABLE tx.tm_preferencias_notificacion (
    id_usuario                VARCHAR(36)  NOT NULL,
    ofertas_relampago_activas BOOLEAN      NOT NULL DEFAULT TRUE,
    alertas_envio_activas     BOOLEAN      NOT NULL DEFAULT TRUE,
    alertas_custodia_activas  BOOLEAN      NOT NULL DEFAULT TRUE,
    materiales_interes        VARCHAR(255) NOT NULL DEFAULT 'Algodon Pima,Denim,Drill',
    fecha_actualizacion       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_tm_pref_notificacion PRIMARY KEY (id_usuario),
    CONSTRAINT fk_pref_notificacion_usuario FOREIGN KEY (id_usuario)
        REFERENCES tx.tm_usuarios (id) ON UPDATE CASCADE ON DELETE CASCADE
);

-- ============================================================================
-- 14. TM_NOTIFICACIONES (US08 / US11: Bandeja de alertas de remates y envios)
-- ============================================================================
CREATE TABLE tx.tm_notificaciones (
    id             BIGSERIAL    NOT NULL,
    id_usuario     VARCHAR(36)  NOT NULL,
    titulo         VARCHAR(140) NOT NULL,
    mensaje        TEXT         NOT NULL,
    tipo           VARCHAR(30)  NOT NULL,
    id_referencia  VARCHAR(36),
    leida          BOOLEAN      NOT NULL DEFAULT FALSE,
    fecha_creacion TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_tm_notificaciones PRIMARY KEY (id),
    CONSTRAINT fk_notificacion_usuario FOREIGN KEY (id_usuario)
        REFERENCES tx.tm_usuarios (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_notificacion_tipo CHECK (tipo IN ('OFERTA_RELAMPAGO', 'PEDIDO', 'CUSTODIA', 'ENVIO', 'VERIFICACION', 'SISTEMA'))
);

-- ============================================================================
-- 15. TM_MENSAJES_CONTACTO (Mensajes enviados desde la Landing Page)
-- ============================================================================
CREATE TABLE tx.tm_mensajes_contacto (
    id             BIGSERIAL    NOT NULL,
    nombre         VARCHAR(120) NOT NULL,
    correo         VARCHAR(120) NOT NULL,
    asunto         VARCHAR(160) NOT NULL,
    mensaje        TEXT         NOT NULL,
    estado         VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE',
    fecha_creacion TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_tm_mensajes_contacto PRIMARY KEY (id),
    CONSTRAINT ck_contacto_estado CHECK (estado IN ('PENDIENTE', 'ATENDIDO'))
);
