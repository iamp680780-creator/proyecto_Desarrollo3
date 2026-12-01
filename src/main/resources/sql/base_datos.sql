CREATE DATABASE IF NOT EXISTS `proyecto_Desarrollo3`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `proyecto_Desarrollo3`;

-- Usuarios para registro e inicio de sesión
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(255) NOT NULL,
    fecha_registro DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Perfil del usuario
CREATE TABLE IF NOT EXISTS perfiles (
    id_perfil INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL UNIQUE,
    biografia VARCHAR(300) DEFAULT '',
    carrera VARCHAR(100) DEFAULT '',
    semestre INT DEFAULT 1,
    foto_perfil LONGBLOB NULL,
    foto_tipo VARCHAR(30) NULL,
    CONSTRAINT fk_perfil_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
        ON DELETE CASCADE
);