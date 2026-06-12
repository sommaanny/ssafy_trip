# ERD 테이블 및 필드 정의

본 문서는 `ERD.md`, `ERD.mmd` 기준으로 각 테이블의 역할, 필드 의미, 가능한 데이터 값을 정리한다.

## 전체 데이터 흐름

```text
고정 수집 대상 사이트
  -> Spring Batch 수동 실행 또는 일 1회 자동 실행
  -> 크롤링 원문 저장
  -> Spring AI LLM API 정형화 실행
  -> 검증 통과 데이터만 BENEFITS 저장
  -> PLACE_BENEFITS로 장소와 혜택 사전 연결
  -> 지도/플래너/영수증 API에서 조회
```

실패하거나 신뢰도가 낮은 LLM 정형화 결과는 서비스 화면에 자동 노출하지 않고, `RAW_BENEFIT_DOCUMENTS`, `LLM_NORMALIZATION_RUNS`의 상태값과 애플리케이션 로그로 추적한다.

## 공통 규칙

| 구분 | 설명 |
| --- | --- |
| `id` | 각 테이블의 기본키 |
| `created_at` | 데이터 생성 일시 |
| `updated_at` | 데이터 수정 일시 |
| `datetime` | 날짜와 시간을 함께 저장 |
| `date` | 날짜만 저장 |
| `time` | 시간만 저장 |
| `text` | 길이가 긴 설명, 원문, 오류 메시지 저장 |

## USERS

회원 계정 정보를 저장한다. 여행 계획은 로그인 사용자 기준으로 분리된다.

| 필드 | 역할 | 가능한 데이터 |
| --- | --- | --- |
| `id` | 사용자 ID | `1`, `2` |
| `email` | 로그인 이메일, 유니크 | `user@example.com` |
| `password_hash` | 암호화된 비밀번호 | BCrypt 해시 문자열 |
| `nickname` | 사용자 닉네임 | `강릉러버` |
| `created_at` | 가입 일시 | `2026-06-04 15:00:00` |
| `updated_at` | 정보 수정 일시 | `2026-06-04 15:00:00` |

## TRIP_PLANS

사용자가 저장한 여행 계획의 기본 정보를 저장한다.

| 필드 | 역할 | 가능한 데이터 |
| --- | --- | --- |
| `id` | 여행 계획 ID | `1` |
| `user_id` | 계획 소유 사용자 ID | `USERS.id` |
| `title` | 여행 계획 제목 | `강릉 1박 2일 여행` |
| `region` | 여행 지역 | `강원`, `강릉`, `부산` |
| `start_date` | 여행 시작일 | `2026-06-10` |
| `end_date` | 여행 종료일 | `2026-06-11` |
| `headcount` | 여행 인원수 | `4` |
| `budget_per_person` | 1인당 예산 | `100000` |
| `budget_min` | 전체 또는 필터용 최소 예산 | `200000` |
| `budget_max` | 전체 또는 필터용 최대 예산 | `500000` |
| `selected_benefit_type` | 사용자가 선택한 혜택 필터 | `AUTO`, `REFERENCE`, `EXTERNAL_REQUIRED`, `반값 여행`, `숙박 세일` |
| `selected_theme` | 사용자가 선택한 관심 테마 | `축제`, `관광`, `숙박`, `체험` |
| `created_at` | 계획 생성 일시 | datetime |
| `updated_at` | 계획 수정 일시 | datetime |

## TRIP_DAYS

여행 계획의 Day별 구성을 저장한다.

| 필드 | 역할 | 가능한 데이터 |
| --- | --- | --- |
| `id` | 여행 일자 ID | `1` |
| `trip_plan_id` | 소속 여행 계획 ID | `TRIP_PLANS.id` |
| `day_number` | Day 번호 | `1`, `2` |
| `trip_date` | 해당 날짜 | `2026-06-10` |

## PLAN_ITEMS

Day별 일정 항목을 저장한다. 지도에서 선택한 장소뿐 아니라 사용자가 직접 입력한 숙박, 교통, 식비, 기타 비용도 저장한다.

| 필드 | 역할 | 가능한 데이터 |
| --- | --- | --- |
| `id` | 일정 항목 ID | `1` |
| `trip_day_id` | 소속 Day ID | `TRIP_DAYS.id` |
| `place_id` | 연결 장소 ID, 직접 입력 항목은 nullable | `PLACES.id`, `NULL` |
| `item_type` | 일정 항목 유형 | 아래 `item_type` 값 참고 |
| `title` | 일정 항목명 | `오죽헌`, `숙박비`, `택시비` |
| `address` | 주소 | `강원 강릉시 율곡로3139번길 24` |
| `visit_time` | 방문 예정 시간 | `10:30:00` |
| `base_cost` | 할인 전 비용 | `10000` |
| `discount_amount` | 자동 차감 할인액 | `2000` |
| `final_cost` | 최종 비용 | `8000` |
| `memo` | 사용자 메모 | `입장권 현장 결제` |
| `sort_order` | Day 안에서의 정렬 순서 | `1`, `2`, `3` |
| `created_at` | 생성 일시 | datetime |
| `updated_at` | 수정 일시 | datetime |

`item_type` 가능한 값:

```text
TOURIST_SPOT
FESTIVAL
EXPERIENCE
BENEFIT_ACCOMMODATION
MANUAL_ACCOMMODATION
TRANSPORT
FOOD
ETC
```

## PLACES

지도에 표시하거나 플래너에 담을 수 있는 장소 정보를 저장한다.

| 필드 | 역할 | 가능한 데이터 |
| --- | --- | --- |
| `id` | 장소 ID | `1` |
| `name` | 장소명 | `오죽헌`, `강릉 커피축제` |
| `category` | 장소 카테고리 | 아래 `category` 값 참고 |
| `region` | 지역 | `강원`, `강릉` |
| `address` | 주소 | `강원 강릉시 ...` |
| `latitude` | 위도 | `37.7791` |
| `longitude` | 경도 | `128.8785` |
| `description` | 장소 설명 | `율곡 이이 관련 유적지` |
| `theme` | 관심 테마 | `관광`, `축제`, `숙박`, `체험` |
| `base_cost` | 기본 비용 | `10000`, `0` |
| `source_url` | 장소 정보 출처 URL | `https://...` |
| `created_at` | 생성 일시 | datetime |
| `updated_at` | 수정 일시 | datetime |

`category` 가능한 값:

```text
TOURIST_SPOT
FESTIVAL
EXPERIENCE
ACCOMMODATION
```

## CRAWL_SOURCES

Spring Batch가 수집할 고정 데이터 소스를 관리한다.

| 필드 | 역할 | 가능한 데이터 |
| --- | --- | --- |
| `id` | 수집 소스 ID | `1` |
| `source_name` | 수집 소스명 | `대한민국 구석구석`, `여행가는 달`, `공공데이터포털` |
| `source_type` | 소스 유형 | `KTO`, `TRAVEL_MONTH`, `LOCAL_GOV`, `PUBLIC_DATA` |
| `base_url` | 기본 URL | `https://korean.visitkorea.or.kr` |
| `crawl_method` | 수집 방식 | `CRAWL`, `API` |
| `enabled` | 수집 활성 여부 | `true`, `false` |
| `created_at` | 생성 일시 | datetime |
| `updated_at` | 수정 일시 | datetime |

MVP 기준 수집 대상:

```text
대한민국 구석구석
여행가는 달/여행가는 날
지자체 문화관광 사이트
공공데이터포털
```

## BENEFIT_CRAWL_RUNS

Spring Batch 실행 이력을 저장한다. 수동 실행과 일 1회 자동 실행을 구분하고, 수집 건수와 실패 메시지를 남긴다.

| 필드 | 역할 | 가능한 데이터 |
| --- | --- | --- |
| `id` | 배치 실행 ID | `1` |
| `crawl_source_id` | 실행 대상 수집 소스 ID | `CRAWL_SOURCES.id` |
| `job_name` | Spring Batch Job 이름 | `benefitCrawlJob` |
| `trigger_type` | 실행 방식 | `MANUAL`, `AUTO_DAILY` |
| `status` | 실행 상태 | `RUNNING`, `SUCCESS`, `FAILED` |
| `collected_count` | 수집 성공 건수 | `25` |
| `failed_count` | 수집 실패 건수 | `2` |
| `error_message` | 실패 메시지 | `timeout`, `selector not found` |
| `started_at` | 실행 시작 일시 | datetime |
| `finished_at` | 실행 종료 일시 | datetime, 실행 중이면 `NULL` |
| `created_at` | 이력 생성 일시 | datetime |

## RAW_BENEFIT_DOCUMENTS

크롤링/API로 확보한 혜택 원문을 저장한다. LLM 정형화 전 단계의 원본 데이터이며, 중복 방지를 위해 원문 해시를 가진다.

| 필드 | 역할 | 가능한 데이터 |
| --- | --- | --- |
| `id` | 원문 문서 ID | `1` |
| `crawl_run_id` | 수집한 배치 실행 ID | `BENEFIT_CRAWL_RUNS.id` |
| `crawl_source_id` | 수집 소스 ID | `CRAWL_SOURCES.id` |
| `source_url` | 원문 상세 URL | `https://...` |
| `title` | 원문 제목 | `강원 숙박 할인권 안내` |
| `raw_text` | 크롤링한 비정형 본문 | 혜택 안내문 전체 |
| `content_hash` | 중복 식별용 원문 해시 | SHA-256 등 |
| `normalized_status` | LLM 정형화 상태 | `PENDING`, `NORMALIZED`, `FAILED`, `NEEDS_REVIEW` |
| `validation_status` | 정형화 결과 검증 상태 | `VALID`, `INVALID`, `NEEDS_REVIEW` |
| `error_message` | 수집/정형화/검증 오류 메시지 | `missing start_date` |
| `collected_at` | 원문 수집 일시 | datetime |
| `created_at` | 생성 일시 | datetime |
| `updated_at` | 수정 일시 | datetime |

## LLM_NORMALIZATION_RUNS

Spring AI LLM API 호출 이력을 저장한다. 하나의 원문 문서에 대해 재시도 또는 프롬프트 변경으로 여러 정형화 실행이 생길 수 있다.

| 필드 | 역할 | 가능한 데이터 |
| --- | --- | --- |
| `id` | LLM 정형화 실행 ID | `1` |
| `raw_document_id` | 정형화 대상 원문 문서 ID | `RAW_BENEFIT_DOCUMENTS.id` |
| `provider` | LLM 제공자 | `OpenAI` |
| `model_name` | 사용 모델명 | `gpt-4.1-mini`, `gpt-4o-mini` |
| `prompt_version` | 프롬프트 버전 | `benefit-normalize-v1` |
| `status` | 실행 상태 | `RUNNING`, `SUCCESS`, `FAILED` |
| `confidence_score` | 정형화 신뢰도 | `0.85`, `0.40` |
| `request_tokens` | 요청 토큰 수 | `1200` |
| `response_tokens` | 응답 토큰 수 | `450` |
| `error_message` | LLM 오류 메시지 | `timeout`, `invalid json` |
| `started_at` | 호출 시작 일시 | datetime |
| `finished_at` | 호출 종료 일시 | datetime, 실행 중이면 `NULL` |
| `created_at` | 이력 생성 일시 | datetime |

## BENEFITS

서비스 API에서 조회할 수 있는 정형 혜택 데이터를 저장한다. 검증을 통과한 데이터만 저장하고, 실패 데이터는 원문/LLM 실행 이력에 남긴다.

| 필드 | 역할 | 가능한 데이터 |
| --- | --- | --- |
| `id` | 혜택 ID | `1` |
| `raw_document_id` | 생성 원본 문서 ID | `RAW_BENEFIT_DOCUMENTS.id` |
| `normalization_run_id` | 생성한 LLM 정형화 실행 ID | `LLM_NORMALIZATION_RUNS.id` |
| `title` | 혜택명 | `강원 숙박 할인권` |
| `benefit_type` | 혜택 종류 | `LOCAL_COUPON`, `STAY_DISCOUNT`, `ADMISSION_DISCOUNT`, `TRANSPORT_PASS`, `LOCAL_CURRENCY` |
| `region` | 적용 지역 | `강원`, `강릉` |
| `target_category` | 혜택 대상 카테고리 | `TOURIST_SPOT`, `FESTIVAL`, `EXPERIENCE`, `ACCOMMODATION` |
| `discount_type` | 할인 방식 | `AMOUNT`, `RATE`, `CASHBACK`, `FREE`, `INFO_ONLY` |
| `discount_value` | 할인 값 | 정액 `2000`, 비율 `20`, 정보성 혜택은 `0` |
| `start_date` | 혜택 시작일 | `2026-06-01` |
| `end_date` | 혜택 종료일 | `2026-06-30` |
| `condition_text` | 적용 조건 | `디지털 관광주민증 제시 시` |
| `apply_method` | 적용 방법 | `현장 제시`, `사전 신청`, `앱 쿠폰 발급` |
| `official_url` | 공식 신청/안내 URL | `https://...` |
| `calculation_type` | 영수증 계산 반영 유형 | `AUTO`, `REFERENCE`, `EXTERNAL_REQUIRED` |
| `normalized_status` | LLM 정형화 상태 | `NORMALIZED` |
| `validation_status` | 검증 상태 | `VALID` |
| `source_name` | 출처명 | `대한민국 구석구석` |
| `source_url` | 출처 URL | `https://...` |
| `created_at` | 생성 일시 | datetime |
| `updated_at` | 수정 일시 | datetime |

`calculation_type` 가능한 값:

```text
AUTO              # 비용에서 바로 차감 가능
REFERENCE         # 관련은 있으나 금액 계산이 애매해 참고 표시
EXTERNAL_REQUIRED # 외부 신청 필요, 신청 전 자동 차감하지 않음
```

## PLACE_BENEFITS

장소와 혜택을 미리 연결한다. MVP에서는 자동 추론이 아니라 이 연결 데이터를 기준으로 장소 상세와 플래너에 혜택을 표시한다.

| 필드 | 역할 | 가능한 데이터 |
| --- | --- | --- |
| `id` | 장소-혜택 연결 ID | `1` |
| `place_id` | 연결 장소 ID | `PLACES.id` |
| `benefit_id` | 연결 혜택 ID | `BENEFITS.id` |
| `created_at` | 연결 생성 일시 | datetime |

## PLAN_ITEM_BENEFITS

저장된 일정 항목에 표시되거나 적용된 혜택의 스냅샷을 저장한다. 혜택 정보가 나중에 바뀌어도 저장된 여행 계획의 계산 결과를 재현하기 위한 테이블이다.

| 필드 | 역할 | 가능한 데이터 |
| --- | --- | --- |
| `id` | 일정 항목 혜택 ID | `1` |
| `plan_item_id` | 일정 항목 ID | `PLAN_ITEMS.id` |
| `benefit_id` | 적용 또는 표시된 혜택 ID | `BENEFITS.id` |
| `calculation_type` | 저장 당시 계산 반영 유형 | `AUTO`, `REFERENCE`, `EXTERNAL_REQUIRED` |
| `applied_discount_amount` | 실제 차감 반영 금액 | `2000`, 미차감이면 `0` |
| `note` | 적용 메모 | `현장 제시 할인`, `공식 페이지 신청 필요` |
| `created_at` | 생성 일시 | datetime |

## TRIP_COST_SUMMARIES

여행 계획 저장 시점의 영수증 요약 계산값을 저장한다.

| 필드 | 역할 | 가능한 데이터 |
| --- | --- | --- |
| `id` | 영수증 요약 ID | `1` |
| `trip_plan_id` | 연결 여행 계획 ID | `TRIP_PLANS.id` |
| `total_cost` | 할인 전 총 비용 | `392000` |
| `auto_discount_total` | 자동 적용 혜택 총액 | `26000` |
| `final_estimated_cost` | 최종 예상 비용 | `366000` |
| `estimated_cost_per_person` | 1인당 예상 비용 | `91500` |
| `budget_gap_per_person` | 1인당 예산 대비 차이 | `8500`, `-5000` |
| `calculated_at` | 계산 수행 일시 | datetime |
| `created_at` | 생성 일시 | datetime |
| `updated_at` | 수정 일시 | datetime |

## 주요 상태값 요약

| 상태 그룹 | 가능한 값 | 설명 |
| --- | --- | --- |
| `trigger_type` | `MANUAL`, `AUTO_DAILY` | 배치 수동 실행, 일 1회 자동 실행 |
| `status` | `RUNNING`, `SUCCESS`, `FAILED` | 배치 또는 LLM 실행 상태 |
| `normalized_status` | `PENDING`, `NORMALIZED`, `FAILED`, `NEEDS_REVIEW` | LLM 정형화 진행/결과 상태 |
| `validation_status` | `VALID`, `INVALID`, `NEEDS_REVIEW` | DB 저장 전 검증 상태 |
| `calculation_type` | `AUTO`, `REFERENCE`, `EXTERNAL_REQUIRED` | 영수증 계산 반영 정책 |
| `crawl_method` | `CRAWL`, `API` | HTML 크롤링 또는 API 수집 |
| `discount_type` | `AMOUNT`, `RATE`, `CASHBACK`, `FREE`, `INFO_ONLY` | 정액, 비율, 캐시백, 무료, 정보성 혜택 |
