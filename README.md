# CMS MVP

Spring Boot + React + PostgreSQL 기반 CMS MVP입니다.

## 실행

```bash
docker compose up --build
```

접속:
- Frontend: http://localhost:5173
- Backend Health: http://localhost:8080/actuator/health

## 주요 API

- 관리자 폴더
  - `GET /api/admin/folders/tree`
  - `POST /api/admin/folders`
  - `PUT /api/admin/folders/{id}`
  - `DELETE /api/admin/folders/{id}`
- 관리자 게시글
  - `GET /api/admin/articles`
  - `GET /api/admin/articles/{id}`
  - `POST /api/admin/articles`
  - `PUT /api/admin/articles/{id}`
  - `PATCH /api/admin/articles/{id}/status`
  - `DELETE /api/admin/articles/{id}`
- 포털
  - `GET /api/portal/articles`
  - `GET /api/portal/articles/{slug}`

## 구조

- `backend`: Spring Boot API
- `frontend`: React + Vite SPA
- `docker-compose.yml`: 전체 서비스 기동
