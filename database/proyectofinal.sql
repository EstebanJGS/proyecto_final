-- ============================================================================
--  Proyecto Final - SiReSe (Sistema de Registro de Aspirantes)
--  Diseno de la base de datos en MySQL
--  Tecnologias para el Desarrollo de Aplicaciones Web - UPIIZ IPN
-- ----------------------------------------------------------------------------
--  Nota: La aplicacion Spring Boot crea/actualiza estas tablas automaticamente
--  (spring.jpa.hibernate.ddl-auto=update). Este script documenta el diseno y
--  permite crear la base manualmente si se desea.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS sirese
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE sirese;

-- ----------------------------------------------------------------------------
-- Tabla: administradores  (usuario del sistema - login)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS administradores (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    usuario   VARCHAR(60)  NOT NULL,
    password  VARCHAR(120) NOT NULL,
    nombre    VARCHAR(120) DEFAULT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_admin_usuario UNIQUE (usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Tabla: carreras
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS carreras (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    nombre        VARCHAR(120) NOT NULL,
    semestres     INT          NOT NULL,
    observaciones VARCHAR(500) DEFAULT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Tabla: aspirantes  (relacion N:1 con carreras)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS aspirantes (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(150) NOT NULL,
    telefono       VARCHAR(10)  NOT NULL,
    email          VARCHAR(150) NOT NULL,
    matricula      VARCHAR(30)  DEFAULT NULL,
    carrera_id     BIGINT       DEFAULT NULL,
    fecha_registro DATETIME     DEFAULT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_aspirante_email UNIQUE (email),
    CONSTRAINT fk_aspirante_carrera FOREIGN KEY (carrera_id)
        REFERENCES carreras (id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Datos iniciales de ejemplo
-- ============================================================================

INSERT INTO administradores (usuario, password, nombre) VALUES
    ('admin', 'admin123', 'Administrador SiReSe');

INSERT INTO carreras (nombre, semestres, observaciones) VALUES
    ('Sistemas Computacionales', 10, 'La titulacion puede ser por Proyecto.'),
    ('Mecatronica', 10, 'Carrera con enfoque en automatizacion.'),
    ('Inteligencia Artificial', 8, 'Programa de reciente creacion.'),
    ('Ingenieria en Alimentos', 8, 'Incluye practicas de laboratorio.');

INSERT INTO aspirantes (nombre, telefono, email, matricula, carrera_id, fecha_registro) VALUES
    ('Maria Garcia Lopez',     '4921112233', 'maria.garcia@example.com',   'UEC20260001', 1, NOW()),
    ('Juan Martinez Perez',    '4922223344', 'juan.martinez@example.com',  'UEC20260002', 2, NOW()),
    ('Ana Gonzalez Fernandez', '4923334455', 'ana.gonzalez@example.com',   'UEC20260003', 1, NOW()),
    ('Luis Rodriguez Gomez',   '4924445566', 'luis.rodriguez@example.com', 'UEC20260004', 3, NOW()),
    ('Carmen Sanchez Ruiz',    '4925556677', 'carmen.sanchez@example.com', 'UEC20260005', 4, NOW());
