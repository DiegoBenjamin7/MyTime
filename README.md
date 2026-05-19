# MyTime

Aplicacion full stack para gestionar tiempo, bienestar y nutricion personal. Permite organizar horarios de clases, estudio, gym y descanso, registrar comidas con calorias y macros, y seguir el progreso fisico y de habitos desde un dashboard.

## Que incluye

- Dashboard con metricas de calorias, proteina, estudio, entrenamiento y sugerencias
- Perfil editable con hora de despertar, hora de dormir y metas semanales
- CRUD de bloques de tiempo
- CRUD de comidas con calorias, proteina, carbohidratos y grasas
- CRUD de registros de progreso
- API REST con validaciones, manejo de errores y endpoint de salud
- PostgreSQL para persistencia real
- Docker para levantar base de datos, backend y frontend

## Stack

- `backend/`: Java 21, Spring Boot, Spring Data JPA, PostgreSQL
- `frontend/`: React, Vite
- `docker-compose.yml`: despliegue local completo

## Opcion recomendada: levantar todo con Docker

1. Copia las variables base:

```bash
cp .env.example .env
```

2. Levanta la aplicacion completa:

```bash
docker compose up --build
```

3. Abre la app en:

- Frontend: `http://localhost:3000`
- Backend: `http://localhost:8081/api`
- Healthcheck: `http://localhost:8081/api/health`

## Opcion desarrollo local

### Base de datos

```bash
docker compose up -d postgres
```

### Backend

```bash
cd backend
mvn spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend de desarrollo disponible en `http://localhost:5173`.

## Variables de entorno

Puedes configurarlas en `.env`:

- `POSTGRES_DB`
- `POSTGRES_USER`
- `POSTGRES_PASSWORD`
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `SERVER_PORT`
- `VITE_API_URL`

## API principal

- `GET /api/health`
- `GET /api/overview`
- `GET /api/profile`
- `PUT /api/profile`
- `GET /api/time-blocks`
- `POST /api/time-blocks`
- `PUT /api/time-blocks/{id}`
- `DELETE /api/time-blocks/{id}`
- `GET /api/meals`
- `POST /api/meals`
- `PUT /api/meals/{id}`
- `DELETE /api/meals/{id}`
- `GET /api/progress`
- `POST /api/progress`
- `PUT /api/progress/{id}`
- `DELETE /api/progress/{id}`

## Datos iniciales

La app crea datos semilla automaticamente en el primer arranque:

- Perfil base
- Horarios de clases, estudio y gym
- Comidas de ejemplo
- Registros de progreso

## Estado del proyecto

Esta version queda lista para clonar, levantar y usar como MVP real de organizacion personal. La siguiente evolucion natural seria autenticacion multiusuario, catalogo de alimentos y recomendaciones mas inteligentes.
