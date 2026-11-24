CREATE DATABASE IF NOT EXISTS `proyecto_Desarrollo3`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `proyecto_Desarrollo3`;

-- Usuarios y código único de contacto
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(255) NOT NULL,
    codigo_contacto VARCHAR(20) NOT NULL UNIQUE,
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

-- Foros
CREATE TABLE IF NOT EXISTS foros (
    id_foro INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255) NOT NULL
);

-- Publicaciones dentro de los foros
CREATE TABLE IF NOT EXISTS publicaciones (
    id_publicacion INT AUTO_INCREMENT PRIMARY KEY,
    id_foro INT NOT NULL,
    id_usuario INT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    contenido TEXT NOT NULL,
    fecha_creacion DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pub_foro
        FOREIGN KEY (id_foro) REFERENCES foros(id_foro)
        ON DELETE CASCADE,
    CONSTRAINT fk_pub_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
        ON DELETE CASCADE
);

-- Contactos vinculados mediante código
CREATE TABLE IF NOT EXISTS contactos_vinculados (
    id_usuario INT NOT NULL,
    id_contacto INT NOT NULL,
    fecha_vinculo DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_usuario, id_contacto),
    CONSTRAINT fk_cv_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
        ON DELETE CASCADE,
    CONSTRAINT fk_cv_contacto
        FOREIGN KEY (id_contacto) REFERENCES usuarios(id_usuario)
        ON DELETE CASCADE
);

-- Datos iniciales: 2 foros precargados
INSERT IGNORE INTO foros (titulo, descripcion) VALUES
    ('General y Campus', 'Avisos, dudas de materias y conversación general de la comunidad.'),
    ('Proyectos y Tecnología', 'Programación, redes, bases de datos, hardware y ideas de equipo.');