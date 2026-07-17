/* ============================================================
   FitTrainLife — Base de datos (SQL Server / T-SQL)
   Soporta el panel de entrenador: perfil, alumnos asignados,
   alta de alumno con especialidad y límite de 12 cupos.
   ============================================================ */

-- 1) Base de datos -------------------------------------------------
IF DB_ID('FitTrainLife') IS NULL
BEGIN
    CREATE DATABASE FitTrainLife;
END
GO

USE FitTrainLife;
GO

-- 2) Catálogo de especialidades (coincide con el <select> del front) ----
IF OBJECT_ID('dbo.Especialidades', 'U') IS NOT NULL DROP TABLE dbo.Especialidades;
GO
CREATE TABLE dbo.Especialidades (
    nombre NVARCHAR(60) NOT NULL PRIMARY KEY
);
GO
INSERT INTO dbo.Especialidades (nombre) VALUES
    (N'Calistenia'),
    (N'Fútbol'),
    (N'Atletismo'),
    (N'Gimnasio/Hipertrofia'),
    (N'Yoga & Flexibilidad');
GO

-- 3) Tabla Entrenadores ---------------------------------------------
IF OBJECT_ID('dbo.Entrenadores', 'U') IS NOT NULL DROP TABLE dbo.Entrenadores;
GO
CREATE TABLE dbo.Entrenadores (
    id              INT IDENTITY(1,1)   NOT NULL PRIMARY KEY,
    nombre          NVARCHAR(120)       NOT NULL,
    correo          NVARCHAR(160)       NOT NULL,
    especialidad    NVARCHAR(60)        NOT NULL,
    cupo_maximo     INT                 NOT NULL CONSTRAINT DF_Entrenadores_Cupo DEFAULT 12,
    fecha_creacion  DATETIME2           NOT NULL CONSTRAINT DF_Entrenadores_Fecha DEFAULT SYSDATETIME(),

    CONSTRAINT UQ_Entrenadores_Correo UNIQUE (correo),
    CONSTRAINT FK_Entrenadores_Especialidad FOREIGN KEY (especialidad)
        REFERENCES dbo.Especialidades(nombre)
);
GO

-- 4) Tabla Alumnos ----------------------------------------------------
IF OBJECT_ID('dbo.Alumnos', 'U') IS NOT NULL DROP TABLE dbo.Alumnos;
GO
CREATE TABLE dbo.Alumnos (
    id                  INT IDENTITY(1,1)  NOT NULL PRIMARY KEY,
    nombre              NVARCHAR(120)      NOT NULL,
    correo              NVARCHAR(160)      NOT NULL,
    especialidad        NVARCHAR(60)       NOT NULL,
    id_entrenador       INT                NULL,       -- NULL = alumno desvinculado
    fecha_asignacion    DATETIME2          NULL,
    fecha_creacion      DATETIME2          NOT NULL CONSTRAINT DF_Alumnos_Fecha DEFAULT SYSDATETIME(),

    CONSTRAINT UQ_Alumnos_Correo UNIQUE (correo),
    CONSTRAINT FK_Alumnos_Especialidad FOREIGN KEY (especialidad)
        REFERENCES dbo.Especialidades(nombre),
    CONSTRAINT FK_Alumnos_Entrenador FOREIGN KEY (id_entrenador)
        REFERENCES dbo.Entrenadores(id)
        ON DELETE SET NULL          -- si se borra el entrenador, el alumno queda "sin asignar"
);
GO

CREATE INDEX IX_Alumnos_Entrenador ON dbo.Alumnos (id_entrenador);
GO

-- 5) Trigger: máximo 12 alumnos activos por entrenador -----------------
-- (la barra de cupos del front confía en esto también del lado servidor)
IF OBJECT_ID('dbo.trg_LimiteCupoAlumnos', 'TR') IS NOT NULL DROP TRIGGER dbo.trg_LimiteCupoAlumnos;
GO
CREATE TRIGGER dbo.trg_LimiteCupoAlumnos
ON dbo.Alumnos
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;

    IF EXISTS (
        SELECT a.id_entrenador
        FROM dbo.Alumnos a
        INNER JOIN dbo.Entrenadores e ON e.id = a.id_entrenador
        WHERE a.id_entrenador IS NOT NULL
        GROUP BY a.id_entrenador, e.cupo_maximo
        HAVING COUNT(*) > MAX(e.cupo_maximo)
    )
    BEGIN
        RAISERROR(N'El entrenador ya alcanzó su límite de cupos (12).', 16, 1);
        ROLLBACK TRANSACTION;
    END
END;
GO

-- 6) Datos de ejemplo (coincide con ENTRENADOR_ID = 1 del front) -------
INSERT INTO dbo.Entrenadores (nombre, correo, especialidad) VALUES
    (N'Carlos Medina', N'carlos.medina@fittrainlife.com', N'Gimnasio/Hipertrofia');
GO

INSERT INTO dbo.Alumnos (nombre, correo, especialidad, id_entrenador, fecha_asignacion) VALUES
    (N'Roberto Gómez', N'roberto@gmail.com', N'Gimnasio/Hipertrofia', 1, SYSDATETIME()),
    (N'Ana Torres',    N'ana.torres@gmail.com', N'Yoga & Flexibilidad', 1, SYSDATETIME());
GO

/* ============================================================
   7) Procedimientos — uno por cada llamada que hace el frontend
   ============================================================ */

-- GET /api/entrenador/:id  -> perfil del entrenador
IF OBJECT_ID('dbo.sp_ObtenerPerfilEntrenador', 'P') IS NOT NULL DROP PROCEDURE dbo.sp_ObtenerPerfilEntrenador;
GO
CREATE PROCEDURE dbo.sp_ObtenerPerfilEntrenador
    @id_entrenador INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT id, nombre, correo, especialidad
    FROM dbo.Entrenadores
    WHERE id = @id_entrenador;
END;
GO

-- GET /api/entrenador/:id/alumnos -> lista de alumnos + cupos ocupados
IF OBJECT_ID('dbo.sp_ObtenerAlumnosDeEntrenador', 'P') IS NOT NULL DROP PROCEDURE dbo.sp_ObtenerAlumnosDeEntrenador;
GO
CREATE PROCEDURE dbo.sp_ObtenerAlumnosDeEntrenador
    @id_entrenador INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT id, nombre, correo, especialidad
    FROM dbo.Alumnos
    WHERE id_entrenador = @id_entrenador
    ORDER BY fecha_asignacion ASC;
END;
GO

-- POST /api/entrenador/:id/alumnos -> agregar alumno (respeta el cupo de 12)
IF OBJECT_ID('dbo.sp_AgregarAlumno', 'P') IS NOT NULL DROP PROCEDURE dbo.sp_AgregarAlumno;
GO
CREATE PROCEDURE dbo.sp_AgregarAlumno
    @id_entrenador  INT,
    @nombre         NVARCHAR(120),
    @correo         NVARCHAR(160),
    @especialidad   NVARCHAR(60)
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @cupoActual INT, @cupoMaximo INT;

    SELECT @cupoMaximo = cupo_maximo FROM dbo.Entrenadores WHERE id = @id_entrenador;
    IF @cupoMaximo IS NULL
    BEGIN
        RAISERROR(N'El entrenador no existe.', 16, 1);
        RETURN;
    END

    SELECT @cupoActual = COUNT(*) FROM dbo.Alumnos WHERE id_entrenador = @id_entrenador;
    IF @cupoActual >= @cupoMaximo
    BEGIN
        RAISERROR(N'Cupos llenos (máximo %d).', 16, 1, @cupoMaximo);
        RETURN;
    END

    INSERT INTO dbo.Alumnos (nombre, correo, especialidad, id_entrenador, fecha_asignacion)
    VALUES (@nombre, @correo, @especialidad, @id_entrenador, SYSDATETIME());

    SELECT SCOPE_IDENTITY() AS id_nuevo_alumno;
END;
GO

-- DELETE /api/entrenador/:id/alumnos/:alumnoId -> desvincular (NO borra al alumno)
IF OBJECT_ID('dbo.sp_DesvincularAlumno', 'P') IS NOT NULL DROP PROCEDURE dbo.sp_DesvincularAlumno;
GO
CREATE PROCEDURE dbo.sp_DesvincularAlumno
    @id_alumno INT
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE dbo.Alumnos
    SET id_entrenador = NULL,
        fecha_asignacion = NULL
    WHERE id = @id_alumno;
END;
GO