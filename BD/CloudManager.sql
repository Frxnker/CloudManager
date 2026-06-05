-- DROP DATABASE IF EXISTS programacion;
-- CREATE DATABASE programacion;
USE programacion;

/*
CREATE TABLE Usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE Carpetas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    fecha_creacion DATETIME NOT NULL,
    usuario_id INT,
    padre_id INT DEFAULT NULL,
    favorito TINYINT(1) NOT NULL DEFAULT 0,
    eliminado TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (usuario_id) REFERENCES Usuarios(id),
    FOREIGN KEY (padre_id) REFERENCES Carpetas(id) ON DELETE CASCADE
);

CREATE TABLE Archivos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    tamano BIGINT NOT NULL,
    fecha_subida DATETIME NOT NULL,
    usuario_id INT,
    carpeta_id INT DEFAULT NULL,
    favorito TINYINT(1) NOT NULL DEFAULT 0,
    eliminado TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (usuario_id) REFERENCES Usuarios(id),
    FOREIGN KEY (carpeta_id) REFERENCES Carpetas(id) ON DELETE CASCADE
);

CREATE TABLE Compartidos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    archivo_id INT,
    carpeta_id INT,
    usuario_id INT,
    fecha_compartido DATETIME NOT NULL,
    FOREIGN KEY (archivo_id) REFERENCES Archivos(id),
    FOREIGN KEY (carpeta_id) REFERENCES Carpetas(id),
    FOREIGN KEY (usuario_id) REFERENCES Usuarios(id)
);
*/

-- Consultas de verificación
SELECT * FROM Usuarios;
SELECT * FROM Archivos;
SELECT * FROM Carpetas;

