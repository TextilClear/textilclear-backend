-- ============================================================================
-- TEXTILCLEAR - SCRIPT 04: DATOS SEMILLA REALISTAS (GAMARRA / LIMA)
-- Motor: PostgreSQL 18+
-- Base de datos destino: textilclear_db
-- Esquema: tx
-- ============================================================================
-- Contraseñas demo (hasheadas con BCrypt cost=10):
--   admin@textilclear.pe               -> admin123
--   confecciones.lima@textilclear.pe   -> fabricante123
--   creaciones.sur@textilclear.pe      -> fabricante123
--   hilanderia.norte@textilclear.pe    -> fabricante123
--   comprador.dylan@gmail.com          -> comprador123
--   compradora.alexandra@gmail.com     -> comprador123
--   conductor.carlos@textilclear.pe    -> conductor123
-- ============================================================================

SET search_path TO tx, public;

-- Limpiar solo datos si se desea recargar manteniendo estructura
TRUNCATE TABLE
    tx.tm_mensajes_contacto,
    tx.tm_notificaciones,
    tx.tm_preferencias_notificacion,
    tx.tm_auditoria,
    tx.tm_resenas,
    tx.tm_paradas_entrega,
    tx.tm_rutas_despacho,
    tx.tm_transacciones_custodia,
    tx.tm_pedidos,
    tx.tm_ofertas_relampago,
    tx.tm_imagenes_lote,
    tx.tm_lotes,
    tx.tm_compradores,
    tx.tm_fabricantes,
    tx.tm_usuarios
RESTART IDENTITY CASCADE;

-- ============================================================================
-- 1. USUARIOS (BCrypt hashes validos generados con BCryptPasswordEncoder)
-- ============================================================================
INSERT INTO tx.tm_usuarios (id, correo, contrasena_hash, telefono, rol, estado, fecha_creacion) VALUES
('11111111-1111-4111-8111-111111111101', 'admin@textilclear.pe',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '999888777', 'ADMIN', 'ACTIVO', NOW() - INTERVAL '30 days'),
('22222222-2222-4222-8222-222222222201', 'confecciones.lima@textilclear.pe',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '987654321', 'FABRICANTE', 'ACTIVO', NOW() - INTERVAL '25 days'),
('22222222-2222-4222-8222-222222222202', 'creaciones.sur@textilclear.pe',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '976543210', 'FABRICANTE', 'ACTIVO', NOW() - INTERVAL '22 days'),
('22222222-2222-4222-8222-222222222203', 'hilanderia.norte@textilclear.pe',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '964112233', 'FABRICANTE', 'ACTIVO', NOW() - INTERVAL '18 days'),
('33333333-3333-4333-8333-333333333301', 'comprador.dylan@gmail.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '965432109', 'COMPRADOR', 'ACTIVO', NOW() - INTERVAL '20 days'),
('33333333-3333-4333-8333-333333333302', 'compradora.alexandra@gmail.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '954321098', 'COMPRADOR', 'ACTIVO', NOW() - INTERVAL '15 days'),
('44444444-4444-4444-8444-444444444401', 'conductor.carlos@textilclear.pe',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '943210987', 'CONDUCTOR', 'ACTIVO', NOW() - INTERVAL '20 days');

-- Nota: DataInitializer sincroniza al arrancar los hashes exactos de cada contraseña demo
-- (admin123, fabricante123, comprador123, conductor123) usando BCryptPasswordEncoder de Spring.

-- ============================================================================
-- 2. FABRICANTES (Con FK real hacia tm_usuarios)
-- ============================================================================
INSERT INTO tx.tm_fabricantes (id_usuario, ruc, razon_social, direccion_taller, distrito, estado_verificacion, documento_url, estado) VALUES
('22222222-2222-4222-8222-222222222201', '20549832101', 'Confecciones Textiles Lima S.A.C.',
 'Jr. Gamarra 840, Galeria Guizado', 'La Victoria', 'VERIFICADO', 'https://textilclear.pe/docs/ficha-ruc-20549832101.pdf', 'ACTIVO'),
('22222222-2222-4222-8222-222222222202', '20601234567', 'Creaciones Algodon del Sur E.I.R.L.',
 'Av. Proceres de la Independencia 1420', 'San Juan de Lurigancho', 'VERIFICADO', 'https://textilclear.pe/docs/ficha-ruc-20601234567.pdf', 'ACTIVO'),
('22222222-2222-4222-8222-222222222203', '20518765432', 'Hilanderia y Saldos del Norte S.R.L.',
 'Av. Alfredo Mendiola 3580', 'Los Olivos', 'PENDIENTE', 'https://textilclear.pe/docs/ficha-ruc-20518765432.pdf', 'ACTIVO');

-- ============================================================================
-- 3. COMPRADORES (Con FK real hacia tm_usuarios)
-- ============================================================================
INSERT INTO tx.tm_compradores (id_usuario, nombre_completo, dni_o_ruc, direccion_entrega, estado) VALUES
('33333333-3333-4333-8333-333333333301', 'Dylan Jair Auccapiña Linares', '74859612', 'Av. Javier Prado Este 2465, San Borja', 'ACTIVO'),
('33333333-3333-4333-8333-333333333302', 'Alexandra Jimena Torres Fernandez', '71234567', 'Calle Las Begonias 450, San Isidro', 'ACTIVO');

-- ============================================================================
-- 4. LOTES DE SOBRESTOCK TEXTIL
-- ============================================================================
INSERT INTO tx.tm_lotes (id, id_fabricante, titulo, tipo_producto, material, cantidad, precio_unitario, precio_total, precio_sugerido_ia, estado, fecha_creacion) VALUES
('55555555-5555-4555-8555-555555555501', '22222222-2222-4222-8222-222222222201',
 'Lote 200 Polos Cuello Redondo Algodon Pima 50/1', 'PRENDA_CONFECCIONADA', 'Algodon Pima', 200, 18.50, 3700.00, 17.80, 'DISPONIBLE', NOW() - INTERVAL '4 days'),
('55555555-5555-4555-8555-555555555502', '22222222-2222-4222-8222-222222222202',
 'Saldos 15 Rollos de Tela Drill Pesado 100% Algodon', 'ROLLO_DE_TELA', 'Drill Algodon', 15, 220.00, 3300.00, 205.00, 'DISPONIBLE', NOW() - INTERVAL '3 days'),
('55555555-5555-4555-8555-555555555503', '22222222-2222-4222-8222-222222222201',
 'Lote 150 Pantalones Jeans Denim Stretch 12 Onzas', 'PRENDA_CONFECCIONADA', 'Denim Stretch', 150, 32.00, 4800.00, 30.50, 'RESERVADO', NOW() - INTERVAL '6 days'),
('55555555-5555-4555-8555-555555555504', '22222222-2222-4222-8222-222222222201',
 'Lote 120 Poleras Oversize French Terry Reactivo', 'PRENDA_CONFECCIONADA', 'French Terry', 120, 28.00, 3360.00, 26.20, 'DISPONIBLE', NOW() - INTERVAL '2 days'),
('55555555-5555-4555-8555-555555555505', '22222222-2222-4222-8222-222222222203',
 '25 Rollos de Tela Polar Antipilling Invierno', 'ROLLO_DE_TELA', 'Polar Sintetico', 25, 160.00, 4000.00, 145.00, 'DISPONIBLE', NOW() - INTERVAL '1 day'),
('55555555-5555-4555-8555-555555555506', '22222222-2222-4222-8222-222222222202',
 'Lote 300 Camisas Oxford Manga Larga Corporativas', 'PRENDA_CONFECCIONADA', 'Algodon Oxford', 300, 24.00, 7200.00, 22.50, 'VENDIDO', NOW() - INTERVAL '12 days'),
('55555555-5555-4555-8555-555555555507', '22222222-2222-4222-8222-222222222201',
 'Lote 180 Joggers Deportivos Algodon Perchado', 'PRENDA_CONFECCIONADA', 'Algodon Perchado', 180, 22.00, 3960.00, 20.80, 'VENDIDO', NOW() - INTERVAL '9 days'),
('55555555-5555-4555-8555-555555555508', '22222222-2222-4222-8222-222222222203',
 'Lote 100 Casacas Cortaviento Impermeables Taslan', 'PRENDA_CONFECCIONADA', 'Poliester Taslan', 100, 35.00, 3500.00, 31.00, 'DISPONIBLE', NOW() - INTERVAL '12 hours');

-- ============================================================================
-- 5. IMAGENES DE LOTES
-- ============================================================================
INSERT INTO tx.tm_imagenes_lote (id_lote, url_imagen, orden, estado) VALUES
('55555555-5555-4555-8555-555555555501', '/images/prendas.png', 1, 'ACTIVO'),
('55555555-5555-4555-8555-555555555502', '/images/rollos-colores.png', 1, 'ACTIVO'),
('55555555-5555-4555-8555-555555555503', 'https://images.unsplash.com/photo-1542272604-780c96856592?w=800', 1, 'ACTIVO'),
('55555555-5555-4555-8555-555555555504', 'https://images.unsplash.com/photo-1556821840-3a63f95609a7?w=800', 1, 'ACTIVO'),
('55555555-5555-4555-8555-555555555505', '/images/tela.png', 1, 'ACTIVO'),
('55555555-5555-4555-8555-555555555506', 'https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=800', 1, 'ACTIVO'),
('55555555-5555-4555-8555-555555555507', 'https://images.unsplash.com/photo-1552902865-b72c031ac5ea?w=800', 1, 'ACTIVO'),
('55555555-5555-4555-8555-555555555508', 'https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=800', 1, 'ACTIVO');

-- ============================================================================
-- 6. OFERTAS RELAMPAGO ACTIVAS (Hasta 72 horas)
-- ============================================================================
INSERT INTO tx.tm_ofertas_relampago (id_lote, porcentaje_descuento, fecha_expiracion, estado) VALUES
('55555555-5555-4555-8555-555555555501', 20.00, NOW() + INTERVAL '48 hours', 'ACTIVA'),
('55555555-5555-4555-8555-555555555504', 15.00, NOW() + INTERVAL '36 hours', 'ACTIVA'),
('55555555-5555-4555-8555-555555555508', 25.00, NOW() + INTERVAL '24 hours', 'ACTIVA');

-- ============================================================================
-- 7. PEDIDOS Y TRANSACCIONES EN CUSTODIA (ESCROW)
-- ============================================================================
INSERT INTO tx.tm_pedidos (id, id_comprador, id_lote, direccion_envio, costo_envio, monto_total, estado, fecha_creacion) VALUES
('66666666-6666-4666-8666-666666666601', '33333333-3333-4333-8333-333333333301', '55555555-5555-4555-8555-555555555503',
 'Av. Javier Prado Este 2465, San Borja', 25.00, 4825.00, 'EN_CAMINO', NOW() - INTERVAL '12 hours'),
('66666666-6666-4666-8666-666666666602', '33333333-3333-4333-8333-333333333302', '55555555-5555-4555-8555-555555555506',
 'Calle Las Begonias 450, San Isidro', 30.00, 7230.00, 'ENTREGADO', NOW() - INTERVAL '10 days'),
('66666666-6666-4666-8666-666666666603', '33333333-3333-4333-8333-333333333301', '55555555-5555-4555-8555-555555555507',
 'Av. Javier Prado Este 2465, San Borja', 22.00, 3982.00, 'ENTREGADO', NOW() - INTERVAL '7 days');

INSERT INTO tx.tm_transacciones_custodia (id, id_pedido, monto_retenido, estado, referencia_pasarela, fecha_liberacion) VALUES
('77777777-7777-4777-8777-777777777701', '66666666-6666-4666-8666-666666666601', 4825.00, 'RETENIDO', 'TXCUSTODIA-778899', NULL),
('77777777-7777-4777-8777-777777777702', '66666666-6666-4666-8666-666666666602', 7230.00, 'LIBERADO', 'TXCUSTODIA-445566', NOW() - INTERVAL '8 days'),
('77777777-7777-4777-8777-777777777703', '66666666-6666-4666-8666-666666666603', 3982.00, 'LIBERADO', 'TXCUSTODIA-112233', NOW() - INTERVAL '5 days');

-- ============================================================================
-- 8. RUTAS DE DESPACHO Y PARADAS EN LIMA METROPOLITANA
-- ============================================================================
INSERT INTO tx.tm_rutas_despacho (id_conductor, fecha_asignada, estado) VALUES
('44444444-4444-4444-8444-444444444401', CURRENT_DATE, 'EN_PROCESO');

INSERT INTO tx.tm_paradas_entrega (id_ruta, id_pedido, secuencia_parada, estado) VALUES
(1, '66666666-6666-4666-8666-666666666601', 1, 'PENDIENTE');

-- ============================================================================
-- 9. RESEÑAS VERIFICADAS (Solo de pedidos entregados)
-- ============================================================================
INSERT INTO tx.tm_resenas (id_pedido, id_fabricante, id_comprador, calificacion, comentario, estado, fecha_creacion) VALUES
('66666666-6666-4666-8666-666666666602', '22222222-2222-4222-8222-222222222202', '33333333-3333-4333-8333-333333333302',
 5, 'Camisas Oxford en excelente estado, tallas completas y embalaje impecable. El pago en custodia me dio total tranquilidad.', 'PUBLICADA', NOW() - INTERVAL '7 days'),
('66666666-6666-4666-8666-666666666603', '22222222-2222-4222-8222-222222222201', '33333333-3333-4333-8333-333333333301',
 5, 'Excelente calidad del algodon perchado y confeccion impecable. Entrega puntual en San Borja y liberacion rapida del escrow.', 'PUBLICADA', NOW() - INTERVAL '4 days');

-- ============================================================================
-- 10. PREFERENCIAS Y NOTIFICACIONES INICIALES (US08)
-- ============================================================================
INSERT INTO tx.tm_preferencias_notificacion (id_usuario, ofertas_relampago_activas, alertas_envio_activas, alertas_custodia_activas, materiales_interes) VALUES
('33333333-3333-4333-8333-333333333301', TRUE, TRUE, TRUE, 'Algodon Pima,Denim,French Terry'),
('33333333-3333-4333-8333-333333333302', TRUE, TRUE, TRUE, 'Drill Algodon,Algodon Oxford,Poliester Taslan'),
('22222222-2222-4222-8222-222222222201', TRUE, TRUE, TRUE, 'Algodon Pima,Denim'),
('22222222-2222-4222-8222-222222222202', TRUE, TRUE, TRUE, 'Drill Algodon,Algodon Oxford');

INSERT INTO tx.tm_notificaciones (id_usuario, titulo, mensaje, tipo, id_referencia, leida, fecha_creacion) VALUES
('33333333-3333-4333-8333-333333333301', 'Oferta Relampago -20% en Algodon Pima',
 'Confecciones Textiles Lima activo 20% de descuento en 200 Polos Algodon Pima 50/1. Aprovecha antes que expire.', 'OFERTA_RELAMPAGO', '55555555-5555-4555-8555-555555555501', FALSE, NOW() - INTERVAL '3 hours'),
('33333333-3333-4333-8333-333333333301', 'Pedido en camino hacia San Borja',
 'Tu pedido de 150 Pantalones Jeans Denim Stretch fue asignado a la Ruta #1 y se encuentra en transito.', 'ENVIO', '66666666-6666-4666-8666-666666666601', FALSE, NOW() - INTERVAL '2 hours'),
('22222222-2222-4222-8222-222222222201', 'Fondos liberados de Escrow',
 'Se liberaron S/ 3,982.00 a tu cuenta por la entrega conforme del lote de 180 Joggers Deportivos.', 'CUSTODIA', '66666666-6666-4666-8666-666666666603', TRUE, NOW() - INTERVAL '5 days');

-- ============================================================================
-- 11. AUDITORIA INICIAL (Trazabilidad historica)
-- ============================================================================
INSERT INTO tx.tm_auditoria (id_usuario, nombre_tabla, id_registro_afectado, tipo_operacion, datos_anteriores, datos_nuevos, direccion_ip, estado, fecha_hora) VALUES
('11111111-1111-4111-8111-111111111101', 'tm_usuarios', '11111111-1111-4111-8111-111111111101',
 'INSERT', NULL, 'Inicializacion de esquema relacional TextilClear en PostgreSQL', '127.0.0.1', 'EXITOSO', NOW() - INTERVAL '30 days'),
('22222222-2222-4222-8222-222222222201', 'tm_lotes', '55555555-5555-4555-8555-555555555501',
 'INSERT', NULL, 'Publicacion de lote: Lote 200 Polos Cuello Redondo Algodon Pima 50/1', '127.0.0.1', 'EXITOSO', NOW() - INTERVAL '4 days'),
('33333333-3333-4333-8333-333333333301', 'tm_pedidos', '66666666-6666-4666-8666-666666666601',
 'INSERT', NULL, 'Pedido creado con custodia Escrow TXCUSTODIA-778899 por S/ 4825.00', '127.0.0.1', 'EXITOSO', NOW() - INTERVAL '12 hours');
