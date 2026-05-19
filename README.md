# MyTime

Aplicacion full stack para organizar horarios, entrenamiento, descanso, nutricion y progreso personal.

## Stack

- `backend/`: Java 21 + Spring Boot + PostgreSQL
- `frontend/`: React + Vite
- `docker-compose.yml`: PostgreSQL local

## Modulos incluidos

- Horario semanal con bloques para clases, gym, estudio y descanso
- Objetivos personales como hora de despertar, calorias y proteina
- Registro de comidas con macros
- Seguimiento de progreso con peso, horas de sueno, agua y entrenamiento
- Dashboard con metricas y sugerencias

## Levantar PostgreSQL

```bash
docker compose up -d
```

## Backend

```bash
cd backend
mvn spring-boot:run
```

Backend disponible en `http://localhost:8081`.

Variables soportadas:

- `DB_URL` default `jdbc:postgresql://localhost:5432/mytime`
- `DB_USERNAME` default `mytime_user`
- `DB_PASSWORD` default `mytime_pass`
- `SERVER_PORT` default `8081`

## Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend disponible en `http://localhost:5173`.

## Endpoints base

- `GET /api/overview`
- `GET /api/profile`
- `PUT /api/profile`
- `GET /api/time-blocks`
- `POST /api/time-blocks`
- `GET /api/meals`
- `POST /api/meals`
- `GET /api/progress`
- `POST /api/progress`

## Escalabilidad sugerida

- Agregar autenticacion JWT y usuarios multiples
- Separar dashboard en servicios de dominio
- Incorporar metas por semana, recordatorios y notificaciones
- Agregar catalogo de alimentos y calculo automatico de macros
