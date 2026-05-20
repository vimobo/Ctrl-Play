# FloraTrack - Gestión de Plantas de Interior

Aplicación full-stack para gestión y consulta de plantas de interior con integración de inteligencia artificial para resolver dudas sobre cuidado de plantas.

## Características

- Listado de plantas con información completa
- Detalle de plantas con consejos de cuidado
- Crear nuevas plantas y consejos de cuidado
- Asistente botánico IA para responder preguntas
- Base de datos en memoria (H2)
- API REST completa
- Validaciones robustas
- Diseño responsive

## Tecnologías

### Backend
- Java 21
- Spring Boot 3
- Spring Data JPA
- H2 Database
- Maven
- OpenAI API (opcional)

### Frontend
- Angular 18
- TypeScript
- Reactive Forms
- Angular Router
- HttpClient
- CSS3

## Instalación y Ejecución

Para ejecutar esta app, tienes que tener instalados:
-Java 17
-Maven 3.9.15
-Node.js 24

Para ejecutarlo, dirijete a la cmd, donde vas a posicionarte
en la carpeta donde esté el start.bat.

Posteriormente ejecutaremos start.bat, y esperaremos a que este
inicie solo el backend y frontend

## API REST

### Plantas
- GET /api/plants - Obtener todas las plantas
- GET /api/plants/{id} - Obtener una planta específica
- POST /api/plants - Crear una nueva planta
- GET /api/plants/search?name=X - Buscar plantas
- GET /api/plants/{id}/caretips - Obtener consejos de una planta

### Consejos de Cuidado
- GET /api/caretips - Obtener todos los consejos
- POST /api/caretips - Crear un nuevo consejo

### IA
- POST /api/ai/ask - Hacer pregunta al asistente

Ejemplo:
POST /api/ai/ask
{
  "question": "¿Cada cuánto debo regar una Monstera?"
}

## Módulo de IA

El asistente botánico responde preguntas sobre:
- Riego y frecuencia
- Iluminación
- Humedad
- Plagas y enfermedades
- Toxicidad
- Temperatura
- Cuidados generales
- Fertilizantes
- Trasplantes


## Base de Datos

### Modelos

Plant (Planta)
- id (Long)
- name (String) - obligatorio
- scientificName (String) - obligatorio
- category (String)
- lightRequirement (String)
- wateringFrequency (String)
- humidityRequirement (String)
- description (String) - obligatorio
- toxicityLevel (String)
- imageUrl (String)

CareTip (Consejo)
- id (Long)
- title (String) - obligatorio
- description (String) - obligatorio
- season (String)
- plant_id (Long) - FK

Relación: Plant (1) --- (N) CareTip

## Datos Iniciales

La BD se carga con 6 plantas:
1. Monstera Deliciosa
2. Pothos
3. Sansevieria
4. Ficus Elastica
5. Calathea
6. Aloe Vera

Cada planta incluye mínimo 3 consejos de cuidado.

## Validaciones

Plant:
- Nombre obligatorio (mínimo 3 caracteres)
- Nombre científico obligatorio
- Descripción obligatoria

CareTip:
- Título obligatorio
- Descripción obligatoria

Manejo de errores con respuestas JSON estructuradas.

## Arquitectura

```
Frontend (Angular)
     |
     |
     |
Backend (Spring Boot)
     |
     |
     |
Database (H2)

----

FloraTrack - Porque cada planta merece cuidado
