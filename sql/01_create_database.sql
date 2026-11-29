-- ============================================================================
-- TEXTILCLEAR - SCRIPT 01: CREACION DE BASE DE DATOS Y ESQUEMA
-- Proyecto: Trabajo Final - Arquitectura de Aplicaciones Web (1ASI0705)
-- Grupo 04 - UPC (2026)
-- Motor: PostgreSQL 18+
-- ============================================================================
-- Nota: Ejecutar conectado a la base de datos 'postgres' como superusuario.
-- ============================================================================

-- Crear base de datos textilclear_db si no existe (ejecutar desde psql con \gexec)
SELECT 'CREATE DATABASE textilclear_db WITH ENCODING ''UTF8'' TEMPLATE template0'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'textilclear_db')\gexec
