# Fitness Backend (Spring Boot)

API REST para la app de fitness multideporte. Se conecta a la base de datos
PostgreSQL que ya levantaste con Docker (`fitness_db`).

## Requisitos

- Java 17 o superior instalado
- Maven (o usar el `mvnw` incluido si lo agregas desde tu IDE)
- El contenedor `fitness_db` de Docker corriendo (`docker compose up -d`
  en la carpeta donde tienes `docker-compose.yml`)

## Cómo correrlo

### Opción A: desde NetBeans / IntelliJ / VSCode con extensión de Java
1. Abre esta carpeta (`fitness-backend`) como proyecto Maven.
2. Deja que el IDE descargue las dependencias (puede tardar la primera vez).
3. Corre la clase `FitnessBackendApplication.java` (botón ▶ del IDE).

### Opción B: desde terminal
```
cd fitness-backend
mvn spring-boot:run
```

Si todo sale bien, vas a ver en la consola algo como:
```
Tomcat started on port 8080
```

## Endpoints disponibles (primera versión)

| Método | Ruta                                      | Qué hace                                              |
|--------|-------------------------------------------|--------------------------------------------------------|
| POST   | `/api/usuarios/registro`                  | Crea un usuario nuevo                                  |
| POST   | `/api/perfil-fisico`                      | Registra peso/altura/edad/sexo y calcula el IMC        |
| GET    | `/api/catalogo/deportes`                  | Lista los 7 deportes                                    |
| GET    | `/api/catalogo/deportes/{id}/objetivos`   | Lista los objetivos disponibles para ese deporte        |
| POST   | `/api/evaluacion`                         | Evalúa al usuario y genera la rutina personalizada      |

## Ejemplo de uso (con Postman o curl)

**1. Registrar usuario**
```json
POST /api/usuarios/registro
{
  "nombre": "Elvis",
  "email": "elvis@example.com",
  "password": "123456"
}
```

**2. Registrar perfil físico**
```json
POST /api/perfil-fisico
{
  "usuarioId": 1,
  "pesoKg": 70,
  "alturaCm": 175,
  "edad": 22,
  "sexo": "M"
}
```

**3. Generar rutina (ejemplo: boxeo, velocidad de manos)**
```json
POST /api/evaluacion
{
  "usuarioId": 1,
  "deporteId": 3,
  "objetivoId": 5,
  "respuestas": [
    { "preguntaId": 1, "valor": "8" },
    { "preguntaId": 2, "valor": "si" }
  ]
}
```

> ⚠️ IMPORTANTE: el endpoint `/api/evaluacion` necesita que ya existan
> objetivos, preguntas y ejercicios cargados en la base de datos para el
> deporte que pruebes. Si la tabla `ejercicio` está vacía, vas a recibir
> un error indicándote que falta cargar el catálogo — eso es esperado
> hasta que llenemos los datos de cada deporte.

## Siguiente paso pendiente

Cargar el catálogo real: objetivos por deporte, preguntas de evaluación
y ejercicios etiquetados por objetivo/nivel/bloque. Sin esos datos el
motor de recomendación no tiene de dónde elegir ejercicios.
