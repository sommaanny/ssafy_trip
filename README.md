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

## Docker 컨테이너 관리

백엔드/프론트엔드 컨테이너는 스크립트로 관리할 수 있습니다.

```bash
./scripts/docker.sh start      # backend frontend 빌드/실행
./scripts/docker.sh ps         # 컨테이너 상태 확인
./scripts/docker.sh health     # backend/frontend 엔드포인트 확인
./scripts/docker.sh logs       # backend/frontend 로그 확인
./scripts/docker.sh stop       # backend/frontend 중지
./scripts/docker.sh restart    # backend/frontend 재시작
./scripts/docker.sh down       # compose 컨테이너 제거
./scripts/docker.sh reset      # 컨테이너와 볼륨 제거
```

특정 서비스만 지정할 수도 있습니다.

```bash
./scripts/docker.sh logs backend
./scripts/docker.sh restart frontend
./scripts/docker.sh start-all  # mysql backend frontend 빌드/실행
```

백엔드는 기본값으로 아래 DB에 연결합니다.

```text
DB_URL=jdbc:mysql://localhost:3306/hyetakroute?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Seoul&characterEncoding=UTF-8
DB_USERNAME=root
DB_PASSWORD=ssafy!1313
```

Docker Compose로 실행할 때 MySQL은 호스트에 포트포워딩하지 않고, 백엔드 컨테이너에서 `mysql:3306`으로만 접근합니다.

백엔드 CORS 허용 origin은 쉼표로 구분해 설정할 수 있습니다.

```text
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://127.0.0.1:5173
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

프론트엔드는 백엔드 API 주소를 환경변수로 받습니다. 기본값은 Docker/Nginx 프록시를 사용하는 `/api`입니다.

```text
VITE_API_BASE_URL=/api
```

Docker 이미지 빌드 시 다른 API 주소를 넣으려면 아래처럼 실행합니다.

```bash
VITE_API_BASE_URL=https://api.example.com/api ./scripts/docker.sh rebuild frontend
```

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

실제 출처:

- 강릉관광개발공사 행사안내: `https://www.gtdc.or.kr/pub/bbsevent.do`
- 디지털 관광주민증, 대한민국 숙박세일 페스타, TourAPI는 `crawl_sources` 후보로 등록

데이터 규모:

- 강릉/삼척/평창 물리 장소 24건
- 장소별 연결 혜택 26건
- 객실 30% 감면처럼 계산 가능한 항목은 `AUTO`
- 행사/체험 안내성 항목은 `REFERENCE`
- 디지털 관광주민증 기반 실제 금액 할인 혜택 15건은 `AUTO`

## 원문 크롤링

GTDC 행사안내는 목록 페이지에서 후보 URL을 모은 뒤, 각 상세 페이지에 진입해 본문을 저장합니다. 가격, 할인율, 신청 기간, 장소 조건은 목록 제목만으로 확정하지 않고 `raw_benefit_documents`의 상세 원문을 LLM 정제 입력으로 사용합니다.

LLM 호출 방법은 [LLM 사용 방법](docs/llm-gms-gemini.md)을 참고합니다.

수동 실행 예시:

```bash
curl -X POST "http://localhost:8081/api/crawls/gtdc-events?pages=1&limit=20" \
  -H "Authorization: Bearer <access-token>"

curl -X POST "http://localhost:8081/api/crawls/normalize-benefits?limit=10" \
  -H "Authorization: Bearer <access-token>"

curl -X POST "http://localhost:8081/api/crawls/benefit-pipeline?pages=1&crawlLimit=20&normalizeLimit=10" \
  -H "Authorization: Bearer <access-token>"
```

저장 필드:

- `raw_text`: 상세 본문 텍스트
- `raw_html`: 상세 본문 HTML
- `image_urls_json`: 본문 이미지 URL/alt
- `image_ocr_required`: 이미지형 공고 OCR 필요 여부

정제 흐름:

- `gtdcRawCrawlJob`: 목록 후보 URL 수집 후 상세 본문을 `raw_benefit_documents`에 저장
- `benefitNormalizeJob`: `PENDING` raw 문서를 Gemini로 정제하고 검증 통과 시 `benefits`, `place_benefits`에 반영
- `benefitPipelineJob`: raw 수집과 LLM 정제를 순차 실행
- LLM 실행 이력은 `llm_normalization_runs`에 요청 프롬프트, 응답 원문, 정제 JSON, 토큰 수, 상태로 저장

## 현재 완료 범위

- Spring Boot 프로젝트 생성
- Vue 프로젝트 생성
- MySQL 연결 설정
- Flyway schema/seed 작성
- 회원가입, 로그인, 로그아웃, 내 정보 조회 API
- 장소 목록, 장소 상세, 장소별 혜택 API
- 혜택 목록, 혜택 상세 API
- Spring Batch 기반 원문 수집/LLM 정제 파이프라인
- 로그인, 여행 조건 입력, 지도 플래너, 저장 목록 기본 라우팅
- 백엔드 통합 테스트와 프론트 빌드 검증
