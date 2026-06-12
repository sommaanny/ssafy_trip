# 혜택루트

지도 기반 국내 여행 플래너 MVP입니다. 1주차 범위는 Spring Boot 백엔드, Vue 프론트엔드, MySQL schema/seed, 인증 API, 장소/혜택 API, 기본 화면 라우팅까지 포함합니다.

## 기술 스택

- Backend: Spring Boot 3.5, Spring Security, JWT, Spring Batch, MySQL, Flyway
- Frontend: Vue 3, Vue Router, Pinia, Axios, Vite
- Database: MySQL 8.4

## 실행 준비

MySQL을 Docker로 실행합니다.

```bash
docker compose up -d mysql
```

백엔드는 기본값으로 아래 DB에 연결합니다.

```text
DB_URL=jdbc:mysql://localhost:3306/hyetakroute?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Seoul&characterEncoding=UTF-8
DB_USERNAME=root
DB_PASSWORD=root
```

## Backend 실행

```bash
cd backend
./gradlew bootRun
```

Windows PowerShell:

```powershell
cd backend
.\gradlew.bat bootRun
```

주요 API:

| Method | Endpoint | 설명 |
| --- | --- | --- |
| POST | `/api/auth/signup` | 회원가입 |
| POST | `/api/auth/login` | 로그인 |
| POST | `/api/auth/logout` | 로그아웃 |
| GET | `/api/auth/me` | 내 정보 조회 |
| GET | `/api/places` | 장소 목록 조회 |
| GET | `/api/places/{placeId}` | 장소 상세 및 연결 혜택 조회 |
| GET | `/api/places/{placeId}/benefits` | 장소 연결 혜택 조회 |
| GET | `/api/benefits` | 혜택 목록 조회 |
| GET | `/api/benefits/{benefitId}` | 혜택 상세 조회 |

## Frontend 실행

```bash
cd frontend
npm install
npm run dev
```

프론트 개발 서버는 `http://localhost:5173`에서 실행됩니다.

## 1주차 검증 명령

Backend:

```bash
cd backend
./gradlew test
```

Frontend:

```bash
cd frontend
npm run build
```

## 데모 seed 데이터

Flyway 마이그레이션으로 아래 데이터가 자동 입력됩니다.

장소:

- 오죽헌
- 강릉 커피축제
- 강릉 게스트하우스

혜택:

- 오죽헌 입장료 할인: `AUTO`
- 강릉 커피축제 체험 쿠폰: `AUTO`
- 강릉페이 캐시백 안내: `REFERENCE`
- 강원 숙박 할인권: `EXTERNAL_REQUIRED`

## 현재 완료 범위

- Spring Boot 프로젝트 생성
- Vue 프로젝트 생성
- MySQL 연결 설정
- Flyway schema/seed 작성
- 회원가입, 로그인, 로그아웃, 내 정보 조회 API
- 장소 목록, 장소 상세, 장소별 혜택 API
- 혜택 목록, 혜택 상세 API
- 로그인, 여행 조건 입력, 지도 플래너, 저장 목록 기본 라우팅
- 백엔드 통합 테스트와 프론트 빌드 검증
