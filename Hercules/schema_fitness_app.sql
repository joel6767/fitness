-- =========================================================
-- Esquema de base de datos: App de Fitness Multideporte
-- Motor objetivo: PostgreSQL (corre en Docker)
-- =========================================================

-- -----------------------------------------------------
-- USUARIO
-- -----------------------------------------------------
CREATE TABLE usuario (
    id              SERIAL PRIMARY KEY,
    nombre          VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    fecha_registro  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------
-- PERFIL_FISICO  (historial: cada registro es una "foto" en el tiempo)
-- -----------------------------------------------------
CREATE TABLE perfil_fisico (
    id              SERIAL PRIMARY KEY,
    usuario_id      INT NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    peso_kg         NUMERIC(5,2) NOT NULL,
    altura_cm       NUMERIC(5,2) NOT NULL,
    edad            INT NOT NULL,
    sexo            CHAR(1) NOT NULL CHECK (sexo IN ('M','F')),
    imc             NUMERIC(4,2) NOT NULL,
    categoria_imc   VARCHAR(20) NOT NULL
        CHECK (categoria_imc IN ('bajo_peso','normal','sobrepeso','obesidad')),
    fecha_registro  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------
-- DEPORTE  (catálogo fijo: Fútbol, Gym, Boxeo, MMA, Kickboxing, Voleibol, Taekwondo)
-- -----------------------------------------------------
CREATE TABLE deporte (
    id          SERIAL PRIMARY KEY,
    nombre      VARCHAR(50) NOT NULL UNIQUE,
    descripcion TEXT
);

-- -----------------------------------------------------
-- OBJETIVO_DEPORTE  (objetivos específicos por deporte, ej. boxeo -> velocidad de manos)
-- -----------------------------------------------------
CREATE TABLE objetivo_deporte (
    id          SERIAL PRIMARY KEY,
    deporte_id  INT NOT NULL REFERENCES deporte(id) ON DELETE CASCADE,
    nombre      VARCHAR(100) NOT NULL,
    descripcion TEXT,
    UNIQUE (deporte_id, nombre)
);

-- -----------------------------------------------------
-- PREGUNTA_EVALUACION  (preguntas para medir el nivel actual del usuario)
-- -----------------------------------------------------
CREATE TABLE pregunta_evaluacion (
    id              SERIAL PRIMARY KEY,
    objetivo_id     INT NOT NULL REFERENCES objetivo_deporte(id) ON DELETE CASCADE,
    texto           TEXT NOT NULL,
    tipo_respuesta  VARCHAR(20) NOT NULL
        CHECK (tipo_respuesta IN ('numerico','opcion','tiempo'))
);

-- -----------------------------------------------------
-- EVALUACION  (una evaluación = usuario + deporte + objetivo elegido)
-- -----------------------------------------------------
CREATE TABLE evaluacion (
    id                  SERIAL PRIMARY KEY,
    usuario_id          INT NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    deporte_id          INT NOT NULL REFERENCES deporte(id),
    objetivo_id         INT NOT NULL REFERENCES objetivo_deporte(id),
    fecha               TIMESTAMP NOT NULL DEFAULT NOW(),
    nivel_resultante    VARCHAR(20) NOT NULL
        CHECK (nivel_resultante IN ('principiante','intermedio','avanzado'))
);

-- -----------------------------------------------------
-- RESPUESTA_EVALUACION
-- -----------------------------------------------------
CREATE TABLE respuesta_evaluacion (
    id              SERIAL PRIMARY KEY,
    evaluacion_id   INT NOT NULL REFERENCES evaluacion(id) ON DELETE CASCADE,
    pregunta_id     INT NOT NULL REFERENCES pregunta_evaluacion(id),
    valor           VARCHAR(255) NOT NULL
);

-- -----------------------------------------------------
-- EJERCICIO  (catálogo etiquetado por objetivo, nivel y bloque)
-- -----------------------------------------------------
CREATE TABLE ejercicio (
    id                  SERIAL PRIMARY KEY,
    objetivo_id         INT NOT NULL REFERENCES objetivo_deporte(id) ON DELETE CASCADE,
    nombre              VARCHAR(150) NOT NULL,
    descripcion         TEXT,
    nivel_dificultad    VARCHAR(20) NOT NULL
        CHECK (nivel_dificultad IN ('principiante','intermedio','avanzado')),
    tipo_bloque         VARCHAR(20) NOT NULL
        CHECK (tipo_bloque IN ('calentamiento','principal','enfriamiento'))
);

-- -----------------------------------------------------
-- RUTINA  (plan generado a partir de una evaluación)
-- -----------------------------------------------------
CREATE TABLE rutina (
    id              SERIAL PRIMARY KEY,
    evaluacion_id   INT NOT NULL REFERENCES evaluacion(id) ON DELETE CASCADE,
    fecha_creacion  TIMESTAMP NOT NULL DEFAULT NOW(),
    estado          VARCHAR(20) NOT NULL DEFAULT 'activa'
        CHECK (estado IN ('activa','completada','cancelada'))
);

-- -----------------------------------------------------
-- RUTINA_EJERCICIO  (tabla N:M con atributos propios)
-- -----------------------------------------------------
CREATE TABLE rutina_ejercicio (
    id                  SERIAL PRIMARY KEY,
    rutina_id           INT NOT NULL REFERENCES rutina(id) ON DELETE CASCADE,
    ejercicio_id        INT NOT NULL REFERENCES ejercicio(id),
    series              INT NOT NULL,
    repeticiones        INT,
    descanso_segundos   INT,
    orden               INT NOT NULL,
    UNIQUE (rutina_id, orden)
);

-- -----------------------------------------------------
-- PROGRESO  (seguimiento histórico del usuario)
-- -----------------------------------------------------
CREATE TABLE progreso (
    id                  SERIAL PRIMARY KEY,
    usuario_id          INT NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    rutina_id           INT REFERENCES rutina(id),  -- opcional: puede ser un registro libre de peso
    fecha               TIMESTAMP NOT NULL DEFAULT NOW(),
    peso_actual         NUMERIC(5,2),
    metrica_objetivo    VARCHAR(255),  -- ej. "12 flexiones/min", "tiempo de reacción 0.4s"
    notas               TEXT
);

-- =========================================================
-- Índices recomendados (columnas FK más consultadas)
-- =========================================================
CREATE INDEX idx_perfil_fisico_usuario ON perfil_fisico(usuario_id);
CREATE INDEX idx_evaluacion_usuario ON evaluacion(usuario_id);
CREATE INDEX idx_ejercicio_objetivo ON ejercicio(objetivo_id);
CREATE INDEX idx_rutina_ejercicio_rutina ON rutina_ejercicio(rutina_id);
CREATE INDEX idx_progreso_usuario ON progreso(usuario_id);

-- =========================================================
-- Catálogo inicial de deportes
-- =========================================================
INSERT INTO deporte (nombre, descripcion) VALUES
('Fútbol', 'Resistencia, velocidad y técnica de balón'),
('Gym', 'Fuerza, hipertrofia y acondicionamiento general'),
('Boxeo', 'Técnica de puños, velocidad de manos y juego de pies'),
('MMA', 'Entrenamiento híbrido de combate: golpes, derribos y suelo'),
('Kickboxing', 'Combinación de golpes de puño y pierna con movilidad'),
('Voleibol', 'Salto, potencia y reacción para juego de red'),
('Taekwondo', 'Técnica de patada, flexibilidad y velocidad');
