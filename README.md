# Fullstack Docker Demo

A tiny todo app: static frontend (nginx) + Express backend, each in its own Docker image.

```
browser -> frontend (nginx :80) -> /api/* -> backend (Express :3000)
```

## Run with Docker Compose
```bash
docker compose up --build
```
Open http://localhost:8080

## Run backend tests
```bash
cd backend
npm install
npm test
```

## GitHub Actions
Push to `main`. The workflow tests the backend, then builds and pushes:
- `<dockerhub-user>/fullstack-backend:latest`
- `<dockerhub-user>/fullstack-frontend:latest`

Add in Settings -> Secrets and variables -> Actions:
- Variable `DOCKER_USER_NAME`
- Secret `DOCKER_PASSWORD` (Docker Hub access token)

## Run the pushed images
```bash
docker network create demo
docker run -d --name backend --network demo <user>/fullstack-backend:latest
docker run -d --network demo -p 8080:80 <user>/fullstack-frontend:latest
```
The container must be named `backend`, because nginx.conf proxies to http://backend:3000.
