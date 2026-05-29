코드 생성 작업 지시서
    
    1. 이슈 개요
    - 이슈 키: CMS-MVP-001
    - 제목: CMS MVP 초기 구축
    - 변경 유형: new_project_creation
    - 분석 신뢰도: 0.95
    - 요청 내용: Spring Boot + React + PostgreSQL 기반의 CMS MVP를 처음부터 구축한다. 포털/관리자 영역 분리, 폴더 트리 CRUD, 게시글 CRUD(DRAFT/PUBLISHED/OFFLINE 상태), Markdown 에디터/렌더러, 공용 헤더+사이드바를 포함한다. Docker Compose로 실행 즉시 동작해야 한다.
    
    2. 변경 범위 분석
    
    - Spring Boot + React + PostgreSQL 신규 프로젝트 생성
    
    - Docker Compose로 즉시 실행 가능한 구조
    
    - 폴더 트리와 게시글 CRUD가 핵심 기능
    
    - 인증은 MVP 범위 제외
    
    
    3. 수정/생성 대상 파일 (우선순위 순)
    
    1. docker-compose.yml
    - 유형: 신규 생성
    - 중요도 점수: 0.99
    - 변경 이유: PostgreSQL + Spring Boot 앱을 한 번에 실행하는 Docker Compose 파일
    
    2. backend/src/main/resources/schema.sql
    - 유형: 신규 생성
    - 중요도 점수: 0.99
    - 변경 이유: cms_folder, cms_article 테이블 DDL 및 샘플 데이터
    
    3. backend/src/main/java/com/cms
    - 유형: 신규 생성
    - 중요도 점수: 0.98
    - 변경 이유: Spring Boot 백엔드 전체 (Controller, Service, Mapper, DTO, Entity)
    
    4. frontend/src
    - 유형: 신규 생성
    - 중요도 점수: 0.97
    - 변경 이유: React + Vite 프론트엔드 전체 (라우터, 페이지, 컴포넌트, API 클라이언트)
    
    5. backend/Dockerfile
    - 유형: 신규 생성
    - 중요도 점수: 0.95
    - 변경 이유: Spring Boot 앱 Docker 이미지 빌드 파일
    
    
    4. 누락 정보 및 가정
    
    누락 정보 없음. 스펙 기반으로 완전한 구현 가능.
    
    
    5. 기능 명세 (spec.md)
    
    (없음)
    
    
    6. 구현 계획 (plan.md)
    
    (없음)
    
    
    7. 작업 목록 (tasks.md)
    
    (없음)
    
    
    8. [LLM 작성] 코드 생성 분석 결과
    이 섹션은 LLM이 위 내용을 종합 분석하여 작성한다.
    
    8-1. 구현 전략 요약
    - 전체 구조는 backend(Spring Boot REST API), frontend(React + Vite SPA), postgres(DB) 3계층으로 분리하고, 루트 docker-compose.yml로 one-command 기동을 보장한다.
    - MVP 목표는 “관리자에서 폴더/게시글을 작성·상태변경하면 포털에서 공개 가능한 게시글만 조회” 흐름 완성이다.
    - 백엔드는 계층형 구조로 구현한다.
      - Controller: 입력/응답 스펙 고정
      - Service: 비즈니스 규칙(상태 전이, 폴더 존재성, 공개 조건)
      - Repository/Mapper: DB 접근
      - DTO: API 계약 분리
    - 프론트는 라우팅 기준으로 포털/관리자 UI를 분리한다.
      - /portal/*: 게시글 조회 중심 (읽기 전용)
      - /admin/*: 폴더/게시글 CRUD 중심
      - 공통 레이아웃(헤더+사이드바)은 두 영역에서 재사용
    - Markdown은 관리자 편집기(textarea 기반 MVP) + 포털 렌더러(react-markdown)로 구성한다.
    - DB 초기화는 schema.sql에 테이블/인덱스/샘플데이터를 포함해 첫 기동 즉시 데모 가능한 상태를 만든다.
    - 인증/권한은 명시적으로 제외하되, URL/컴포넌트 경계는 추후 인증 미들웨어를 붙이기 쉽게 설계한다.
    
    8-2. 파일별 구체적 변경 지침
    1) docker-compose.yml (신규)
    - 서비스 3개 정의:
      - db: postgres:16-alpine
      - backend: ./backend 빌드
      - frontend: ./frontend 빌드 또는 dev server 실행
    - 필수 설정:
      - db 환경변수: POSTGRES_DB=cms, POSTGRES_USER=cms, POSTGRES_PASSWORD=cms
      - db 포트: 5432:5432
      - db 볼륨: postgres_data:/var/lib/postgresql/data
      - backend 환경변수:
        - SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/cms
        - SPRING_DATASOURCE_USERNAME=cms
        - SPRING_DATASOURCE_PASSWORD=cms
      - backend 포트: 8080:8080
      - backend depends_on: [db]
      - frontend 포트: 5173:5173(Vite) 또는 80:80(정적 배포 시)
      - frontend 환경변수: VITE_API_BASE_URL=http://localhost:8080
      - frontend depends_on: [backend]
    - 네트워크는 기본 bridge 사용, 볼륨 postgres_data 선언.
    - healthcheck 추가:
      - db: pg_isready -U cms -d cms
      - backend: curl -f http://localhost:8080/actuator/health || exit 1 (actuator 포함 시)
    
    2) backend/src/main/resources/schema.sql (신규)
    - DDL 정확히 생성:
      - cms_folder
        - id BIGSERIAL PRIMARY KEY
        - name VARCHAR(100) NOT NULL
        - parent_id BIGINT NULL REFERENCES cms_folder(id) ON DELETE CASCADE
        - sort_order INT NOT NULL DEFAULT 0
        - created_at TIMESTAMP NOT NULL DEFAULT NOW()
        - updated_at TIMESTAMP NOT NULL DEFAULT NOW()
      - cms_article
        - id BIGSERIAL PRIMARY KEY
        - folder_id BIGINT NOT NULL REFERENCES cms_folder(id) ON DELETE RESTRICT
        - title VARCHAR(200) NOT NULL
        - slug VARCHAR(200) NOT NULL UNIQUE
        - content_markdown TEXT NOT NULL
        - status VARCHAR(20) NOT NULL CHECK (status IN ('DRAFT','PUBLISHED','OFFLINE'))
        - published_at TIMESTAMP NULL
        - created_at TIMESTAMP NOT NULL DEFAULT NOW()
        - updated_at TIMESTAMP NOT NULL DEFAULT NOW()
    - 인덱스 생성:
      - idx_cms_folder_parent_id
      - idx_cms_article_folder_id
      - idx_cms_article_status
      - idx_cms_article_published_at
    - 샘플 데이터 삽입:
      - 루트 폴더 1개 + 하위 폴더 2~3개
      - 게시글 최소 3개(DRAFT/PUBLISHED/OFFLINE 각각 1개 이상)
    - 멱등성 보장:
      - CREATE TABLE IF NOT EXISTS, CREATE INDEX IF NOT EXISTS 사용
      - 샘플 삽입은 ON CONFLICT DO NOTHING 또는 존재 체크 후 insert
    
    3) backend/src/main/java/com/cms (신규 디렉토리 트리 전체)
    - 패키지 구성:
      - com.cms.CmsApplication
      - com.cms.config (CORS 설정)
      - com.cms.folder (controller/service/repository/dto/entity)
      - com.cms.article (controller/service/repository/dto/entity)
      - com.cms.common (exception, enum, response)
    - 엔티티/모델:
      - Folder(id, name, parentId, sortOrder, createdAt, updatedAt)
      - Article(id, folderId, title, slug, contentMarkdown, status, publishedAt, createdAt, updatedAt)
      - ArticleStatus enum: DRAFT, PUBLISHED, OFFLINE
    - API 엔드포인트 명세(정확히 구현):
      - 폴더(관리자)
        - GET /api/admin/folders/tree : 트리 조회
        - POST /api/admin/folders : 폴더 생성
        - PUT /api/admin/folders/{id} : 폴더 수정(name, parentId, sortOrder)
        - DELETE /api/admin/folders/{id} : 폴더 삭제
      - 게시글(관리자)
        - GET /api/admin/articles : 목록(폴더/상태 필터, 페이지네이션 optional)
        - GET /api/admin/articles/{id} : 상세
        - POST /api/admin/articles : 생성
        - PUT /api/admin/articles/{id} : 수정
        - PATCH /api/admin/articles/{id}/status : 상태 변경
        - DELETE /api/admin/articles/{id} : 삭제
      - 포털(공개)
        - GET /api/portal/folders/tree : 포털 트리 조회
        - GET /api/portal/articles : PUBLISHED만 목록
        - GET /api/portal/articles/{slug} : PUBLISHED + published_at <= now()만 상세
    - 비즈니스 규칙(Service에 강제):
      - PUBLISHED 전환 시 publishedAt이 null이면 now() 설정
      - DRAFT/OFFLINE 전환 시 publishedAt 유지 가능(히스토리 용도) 또는 null 처리 중 하나를 일관 적용
      - 폴더 이동 시 자기 자신/자식으로의 이동 금지(순환 방지)
      - 폴더 삭제 시 자식 폴더 cascade, 게시글 FK는 restrict 이므로 사전 체크 후 409 반환
    - 예외 처리:
      - @ControllerAdvice로 400/404/409 공통 처리
      - 유효성 실패 시 필드별 메시지 반환
    - 의존성/설정:
      - spring-boot-starter-web, spring-boot-starter-validation, spring-boot-starter-jdbc 또는 data-jpa, postgresql
      - application.yml에 datasource, SQL init(spring.sql.init.mode=always) 설정
      - CORS 허용 origin: http://localhost:5173
    
    4) frontend/src (신규 디렉토리 트리 전체)
    - 구조 생성:
      - src/main.jsx, src/App.jsx
      - src/router/index.jsx
      - src/layouts/MainLayout.jsx (Header + Sidebar + Content)
      - src/pages/portal/, src/pages/admin/
      - src/components/folder/FolderTree.jsx
      - src/components/article/ArticleForm.jsx, MarkdownPreview.jsx
      - src/api/client.js, src/api/folderApi.js, src/api/articleApi.js
      - src/styles/*
    - 라우팅:
      - /portal : 포털 홈
      - /portal/article/:slug : 게시글 상세
      - /admin/folders : 폴더 관리
      - /admin/articles : 게시글 목록
      - /admin/articles/new : 생성
      - /admin/articles/:id : 수정
    - UI 동작 상세:
      - 공용 헤더: 영역 전환 링크(Portal/Admin)
      - 공용 사이드바: 폴더 트리 표시, 클릭 시 필터 적용
      - 관리자 게시글 폼:
        - title, slug, folderId, status, markdown 입력
        - 저장/상태변경 버튼 분리
        - markdown 실시간 미리보기(react-markdown)
      - 포털 상세:
        - markdown 렌더링
        - 제목/발행일 표시
    - API 연동:
      - axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL + '/api' })
      - 관리자 API와 포털 API를 모듈 분리
      - 에러 발생 시 토스트/알럿으로 메시지 출력
    - 상태관리:
      - MVP 범위에서 Context 또는 로컬 state 사용
      - 서버 상태 새로고침 시 목록 재조회
    
    5) backend/Dockerfile (신규)
    - 멀티스테이지 빌드:
      - build stage: eclipse-temurin:17-jdk + Gradle/Maven 빌드
      - run stage: eclipse-temurin:17-jre-alpine
    - 핵심 명령:
      - 소스 복사 → 의존성 캐시 활용 → ./gradlew bootJar 또는 mvn -DskipTests package
      - 실행: java -jar app.jar
    - 컨테이너 포트 8080 expose
    - JVM 옵션 최소 설정:
      - -XX:+UseContainerSupport
      - -Djava.security.egd=file:/dev/./urandom
    
    8-3. 코드 생성 시 절대 준수 사항
    - MVP 범위 외 기능(인증/인가, 복잡한 에디터 플러그인, 검색엔진 연동) 추가 금지.
    - 포털 API는 절대 DRAFT/OFFLINE 문서를 노출하면 안 된다.
    - 게시글 상태는 DRAFT|PUBLISHED|OFFLINE 3개만 허용하고, 하드코딩 문자열 남발 대신 enum/상수로 통일.
    - 폴더 트리는 순환 참조가 생기지 않도록 서버에서 반드시 검증.
    - DB 스키마와 백엔드 모델 필드명을 일치시켜 매핑 오류를 방지.
    - Docker Compose 단독 실행으로 재현 가능해야 하며, 수동 선행작업(별도 SQL 실행 등) 요구 금지.
    - 공용 레이아웃(헤더+사이드바)은 포털/관리자에서 중복 구현하지 말고 재사용 컴포넌트로 구현.
    
    8-4. 예상 엣지케이스 및 처리 방법
    - 폴더 삭제 시 게시글이 남아있는 경우:
      - FK RESTRICT로 DB 에러 발생 가능 → 서비스에서 선조회 후 409 + 사용자 메시지 반환.
    - slug 중복 생성:
      - DB UNIQUE 위반 → 409 응답, 프론트에서 “이미 사용 중인 slug” 표시.
    - 게시글 상태를 PUBLISHED로 변경했지만 publishedAt 미설정:
      - 서비스에서 자동으로 now() 주입.
    - 포털 상세 조회 시 존재하지 않거나 비공개 글 요청:
      - 404로 통일하여 정보 노출 최소화.
    - 트리 깊이가 깊어질 때 재귀 렌더 성능 저하:
      - 초기 MVP에서는 depth 제한(예: 5~7) 또는 iterative 변환 함수 사용.
    - Markdown에 스크립트 삽입 시도(XSS):
      - 렌더러에서 HTML raw 렌더 비활성화(기본 escape 유지), 필요 시 sanitize 라이브러리 적용.
    - DB 초기화 중복 실행:
      - schema.sql 멱등 처리 및 샘플 insert 중복 방지.
    
    8-5. 검증 기준
    - 기동 검증:
      - docker compose up --build 후 db/backend/frontend 모두 정상 상태.
      - 브라우저에서 프론트 접속 가능, 백엔드 헬스체크 200.
    - 기능 검증(관리자):
      - 폴더 생성/수정/삭제/트리조회 정상 동작.
      - 게시글 생성/수정/삭제/상태변경 동작.
      - DRAFT/PUBLISHED/OFFLINE 전환 시 목록/상세 반영.
    - 기능 검증(포털):
      - PUBLISHED 게시글만 목록 노출.
      - OFFLINE/DRAFT slug 직접 접근 시 404.
      - Markdown 렌더링(제목, 리스트, 코드블록 등 기본 문법) 정상.
    - 데이터 검증:
      - DB에 테이블 2개 생성, 인덱스 생성, 샘플데이터 적재 확인.
    - 구조 검증:
      - 헤더+사이드바 공용 레이아웃 재사용.
      - API 모듈 분리 및 라우트 분리(portal/admin) 확인.
    - 완료 판정:
      - 위 항목 전부 충족 + 수동 재시작(컨테이너 재기동) 후 동일 동작 재현.
    
    8-6. 추가 고려사항
    - 루트에 README.md를 추가해 실행/접속/주요 API/디렉토리 구조를 1페이지로 문서화하면 인수인계 효율이 높다.
    - 프론트/백엔드 모두 .env.example를 제공해 환경변수 계약(VITE_API_BASE_URL, DB 접속정보)을 명시하면 배포 전환 시 충돌을 줄일 수 있다.
    - 시간대 이슈 방지를 위해 백엔드/DB 타임존을 UTC로 통일하고, 프론트 표시만 로컬 타임존으로 변환하는 규칙을 권장한다.