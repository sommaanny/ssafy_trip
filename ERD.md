# ERD

요구사항정의서 기준 MVP 데이터 모델이다. 지도에서 선택한 장소, 직접 입력 비용, 자동/참고/외부 신청 혜택 구분, 여행 계획 저장과 영수증 요약 저장을 지원한다. 또한 Spring Batch 기반 혜택 크롤링, Spring AI LLM 정형화, 실패 데이터의 로그/DB 상태값 추적을 반영한다.

```mermaid
%% Requirements-based MVP ERD for the domestic travel planner.
erDiagram
    USERS ||--o{ TRIP_PLANS : owns
    TRIP_PLANS ||--|{ TRIP_DAYS : contains
    TRIP_DAYS ||--o{ PLAN_ITEMS : contains
    CRAWL_SOURCES ||--o{ BENEFIT_CRAWL_RUNS : runs
    BENEFIT_CRAWL_RUNS ||--o{ RAW_BENEFIT_DOCUMENTS : collects
    RAW_BENEFIT_DOCUMENTS ||--o{ LLM_NORMALIZATION_RUNS : normalized_by
    RAW_BENEFIT_DOCUMENTS ||--o| BENEFITS : normalized_into
    LLM_NORMALIZATION_RUNS ||--o| BENEFITS : produces
    PLACES ||--o{ PLAN_ITEMS : selected_for
    PLACES ||--o{ PLACE_BENEFITS : maps
    BENEFITS ||--o{ PLACE_BENEFITS : mapped_to
    PLAN_ITEMS ||--o{ PLAN_ITEM_BENEFITS : records
    BENEFITS ||--o{ PLAN_ITEM_BENEFITS : applied_as
    TRIP_PLANS ||--o| TRIP_COST_SUMMARIES : snapshots

    USERS {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar nickname
        datetime created_at
        datetime updated_at
    }

    TRIP_PLANS {
        bigint id PK
        bigint user_id FK
        varchar title
        varchar region
        date start_date
        date end_date
        int headcount
        int budget_per_person
        int budget_min
        int budget_max
        varchar selected_benefit_type
        varchar selected_theme
        datetime created_at
        datetime updated_at
    }

    TRIP_DAYS {
        bigint id PK
        bigint trip_plan_id FK
        int day_number
        date trip_date
    }

    PLAN_ITEMS {
        bigint id PK
        bigint trip_day_id FK
        bigint place_id FK
        varchar item_type
        varchar title
        varchar address
        time visit_time
        int base_cost
        int discount_amount
        int final_cost
        text memo
        int sort_order
        datetime created_at
        datetime updated_at
    }

    PLACES {
        bigint id PK
        varchar name
        varchar category
        varchar region
        varchar address
        decimal latitude
        decimal longitude
        text description
        varchar theme
        int base_cost
        varchar source_url
        datetime created_at
        datetime updated_at
    }

    CRAWL_SOURCES {
        bigint id PK
        varchar source_name
        varchar source_type
        varchar base_url
        varchar crawl_method
        boolean enabled
        datetime created_at
        datetime updated_at
    }

    BENEFIT_CRAWL_RUNS {
        bigint id PK
        bigint crawl_source_id FK
        varchar job_name
        varchar trigger_type
        varchar status
        int collected_count
        int failed_count
        text error_message
        datetime started_at
        datetime finished_at
        datetime created_at
    }

    RAW_BENEFIT_DOCUMENTS {
        bigint id PK
        bigint crawl_run_id FK
        bigint crawl_source_id FK
        varchar source_url
        varchar title
        text raw_text
        varchar content_hash UK
        varchar normalized_status
        varchar validation_status
        text error_message
        datetime collected_at
        datetime created_at
        datetime updated_at
    }

    LLM_NORMALIZATION_RUNS {
        bigint id PK
        bigint raw_document_id FK
        varchar provider
        varchar model_name
        varchar prompt_version
        varchar status
        decimal confidence_score
        int request_tokens
        int response_tokens
        text error_message
        datetime started_at
        datetime finished_at
        datetime created_at
    }

    BENEFITS {
        bigint id PK
        bigint raw_document_id FK
        bigint normalization_run_id FK
        varchar title
        varchar benefit_type
        varchar region
        varchar target_category
        varchar discount_type
        int discount_value
        date start_date
        date end_date
        text condition_text
        varchar apply_method
        varchar official_url
        varchar calculation_type
        varchar normalized_status
        varchar validation_status
        varchar source_name
        varchar source_url
        datetime created_at
        datetime updated_at
    }

    PLACE_BENEFITS {
        bigint id PK
        bigint place_id FK
        bigint benefit_id FK
        datetime created_at
    }

    PLAN_ITEM_BENEFITS {
        bigint id PK
        bigint plan_item_id FK
        bigint benefit_id FK
        varchar calculation_type
        int applied_discount_amount
        text note
        datetime created_at
    }

    TRIP_COST_SUMMARIES {
        bigint id PK
        bigint trip_plan_id FK
        int total_cost
        int auto_discount_total
        int final_estimated_cost
        int estimated_cost_per_person
        int budget_gap_per_person
        datetime calculated_at
        datetime created_at
        datetime updated_at
    }
```

## 모델링 메모

- `PLAN_ITEMS.place_id`는 직접 입력 숙박, 교통, 식비, 기타 비용을 위해 nullable로 둔다.
- `CRAWL_SOURCES`는 MVP에서 고정한 수집 대상인 대한민국 구석구석, 여행가는 달/여행가는 날, 지자체 문화관광 사이트, 공공데이터포털을 관리한다.
- `BENEFIT_CRAWL_RUNS.trigger_type`은 `MANUAL`, `AUTO_DAILY`를 사용해 수동 실행과 일 1회 자동 실행을 구분한다.
- `RAW_BENEFIT_DOCUMENTS`는 크롤링 원문과 정형화/검증 상태를 보관한다. LLM 실패 데이터는 관리자 페이지 없이 이 테이블의 상태값과 애플리케이션 로그로 추적한다.
- `LLM_NORMALIZATION_RUNS`는 Spring AI LLM API 호출 결과를 기록한다. 모델명, 프롬프트 버전, 토큰 사용량, 신뢰도, 실패 메시지를 남겨 재처리 판단에 사용한다.
- `BENEFITS`는 검증을 통과해 서비스 API에서 조회 가능한 정형 혜택 데이터만 저장한다.
- `PLACE_BENEFITS`는 요구사항의 "혜택은 자동 추론하지 않고 DB에서 미리 연결" 정책을 구현한다.
- `PLAN_ITEM_BENEFITS`는 저장된 일정 항목에서 어떤 혜택이 자동 차감, 참고, 외부 신청으로 표시됐는지 재현하기 위한 스냅샷 성격의 연결 테이블이다.
- `TRIP_COST_SUMMARIES`는 여행 계획 저장 시 영수증 계산값을 함께 저장할 수 있다는 요구사항을 반영한다.
- `calculation_type` 값은 `AUTO`, `REFERENCE`, `EXTERNAL_REQUIRED`를 사용한다.
- `normalized_status` 값은 `PENDING`, `NORMALIZED`, `FAILED`, `NEEDS_REVIEW`를 사용한다.
- `validation_status` 값은 `VALID`, `INVALID`, `NEEDS_REVIEW`를 사용한다.
- `BENEFIT_CRAWL_RUNS.status`, `LLM_NORMALIZATION_RUNS.status` 값은 `RUNNING`, `SUCCESS`, `FAILED`를 사용한다.
- `item_type` 값은 `TOURIST_SPOT`, `FESTIVAL`, `EXPERIENCE`, `BENEFIT_ACCOMMODATION`, `MANUAL_ACCOMMODATION`, `TRANSPORT`, `FOOD`, `ETC`를 사용한다.
