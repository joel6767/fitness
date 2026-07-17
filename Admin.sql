CREATE DATABASE FitTrainLife;
GO

USE FitTrainLife;
GO

-- Tabla de Entrenadores
CREATE TABLE entrenador (
    id INT IDENTITY(1,1) PRIMARY KEY,
    nombre NVARCHAR(100) NOT NULL,
    especialidad NVARCHAR(100) NOT NULL,
    correo NVARCHAR(150) UNIQUE NOT NULL,
    fecha_registro DATETIME DEFAULT GETDATE()
);

-- Tabla de Usuarios
CREATE TABLE usuario (
    id INT IDENTITY(1,1) PRIMARY KEY,
    nombre NVARCHAR(100) NOT NULL,
    correo NVARCHAR(150) UNIQUE,
    id_entrenador INT NULL,
    fecha_registro DATETIME DEFAULT GETDATE(),

    CONSTRAINT FK_Usuario_Entrenador
    FOREIGN KEY(id_entrenador)
    REFERENCES entrenador(id)
);
GO

-- Datos de prueba
INSERT INTO entrenador(nombre, especialidad, correo)
VALUES
('Carlos Slim','Calistenia','carlos@fittrainlife.com'),
('Ana López','Yoga & Flexibilidad','ana@fittrainlife.com'),
('Luis Pérez','Gimnasio/Hipertrofia','luis@fittrainlife.com');

INSERT INTO usuario(nombre,correo,id_entrenador)
VALUES
('Joel','joel@gmail.com',1),
('Pedro','pedro@gmail.com',1),
('María','maria@gmail.com',2),
('Luis','luis@gmail.com',3);
GO
SELECT COUNT(*) AS total
FROM usuario;