# 크롤링 데이터소스 분석

작성일: 2026-06-22

이 문서는 Spring Batch 크롤링 파이프라인에서 사용할 후보 데이터소스를 정리한다. 분석 기준은 공식성, 접근 안정성, 제공 데이터의 혜택 적합성, 구현 난이도, 제공 규모이다.

## 1. 요약

| 우선순위 | 데이터소스 | 접근 방식 | 제공 성격 | 확인 규모 | 구현 난이도 | 추천 용도 |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | TourAPI 국문 관광정보 서비스 | 공식 OpenAPI | 관광지, 축제, 숙박, 음식점 등 기본 관광 데이터 | 15종 약 26만 건 | 낮음 | 장소/축제/숙박 마스터 데이터 |
| 2 | 디지털 관광주민증 | 공개 웹 내부 JSON | 지역별 실제 할인/혜택 데이터 | 52개 지역, 약 1,457건 | 중간 | 혜택 데이터 핵심 소스 |
| 3 | 대한민국 숙박세일 페스타 | 정적 HTML + JS 배열 | 숙박 할인권, 참여사, 추가 혜택 | 할인권 31개, 연박 29개, 추가혜택 31개 | 중간 | 숙박 할인 정책/참여사 혜택 |
| 4 | 여행가는 달 | 정적 HTML | 캠페인 혜택 요약/링크 | 페이지 단위 | 낮음 | 캠페인 메타/링크 보조 |
| 5 | 강원관광 축제·행사 | 정적 HTML 게시판 | 강원 축제/행사 | 11페이지, 약 160건 내외 | 낮음~중간 | 강원권 행사 보강 |
| 6 | 강릉관광개발공사 행사안내 | 정적 HTML 게시판 | 강릉 행사, 감면, 캐시백, 체험 | 14페이지, 약 263건 | 중간~높음 | 강릉 특화 혜택/이벤트 |

추천 구현 순서:

1. TourAPI
2. 디지털 관광주민증
3. 대한민국 숙박세일 페스타
4. 강릉관광개발공사 행사안내
5. 강원관광 축제·행사
6. 여행가는 달

## 2. TourAPI 국문 관광정보 서비스

### 기본 정보

- 공식명: 한국관광공사 국문 관광정보 서비스
- 데이터포털: https://www.data.go.kr/data/15101578/openapi.do
- Base URL: `https://apis.data.go.kr/B551011/KorService2`
- 인증: 공공데이터포털 `serviceKey` 필요
- 응답 형식: XML 기본, `_type=json` 지정 시 JSON
- 기본 필수 파라미터:
  - `serviceKey`
  - `MobileOS`
  - `MobileApp`

예상 공통 파라미터:

```text
serviceKey={API_KEY}
MobileOS=ETC
MobileApp=HyetakRoute
_type=json
numOfRows=100
pageNo=1
```

### 주요 API

| API | 용도 |
| --- | --- |
| `areaCode2` | 지역코드 조회 |
| `ldongCode2` | 법정동코드 조회 |
| `lclsSystmCode2` | 분류체계 코드 조회 |
| `areaBasedList2` | 지역 기반 관광정보 목록 |
| `locationBasedList2` | 위치 기반 관광정보 목록 |
| `searchKeyword2` | 키워드 검색 |
| `searchFestival2` | 행사/축제 검색 |
| `searchStay2` | 숙박정보 검색 |
| `detailCommon2` | 공통 상세정보 |
| `detailIntro2` | 타입별 소개정보 |
| `detailInfo2` | 반복 상세정보 |
| `detailImage2` | 이미지 정보 |
| `areaBasedSyncList2` | 관광정보 동기화 목록 |
| `detailPetTour2` | 반려동물 동반 여행 정보 |

### 제공 데이터

공식 설명 기준으로 다음 15종을 제공한다.

- 지역코드정보
- 서비스분류코드정보
- 법정동코드정보
- 분류체계코드정보
- 지역기반관광정보
- 위치기반관광정보
- 키워드검색
- 행사정보
- 숙박정보
- 공통정보
- 소개정보
- 반복정보
- 이미지정보
- 관광정보 동기화 목록정보
- 반려동물 동반여행정보

제공 규모는 공식 설명 기준 약 26만 건이다.

### 주요 필드

목록 계열 API에서 기대할 수 있는 필드:

- `contentid`
- `contenttypeid`
- `title`
- `addr1`
- `addr2`
- `zipcode`
- `tel`
- `mapx`
- `mapy`
- `mlevel`
- `firstimage`
- `firstimage2`
- `createdtime`
- `modifiedtime`
- `areacode`
- `sigungucode`
- `cat1`, `cat2`, `cat3`
- `lDongRegnCd`
- `lDongSignguCd`
- `lclsSystm1`, `lclsSystm2`, `lclsSystm3`

축제 API에서 추가 기대 필드:

- `eventstartdate`
- `eventenddate`
- `festivaltype`
- `progresstype`

상세 API에서 기대할 수 있는 필드:

- `overview`
- `homepage`
- `telname`
- `booktour`
- 타입별 운영시간, 휴무일, 이용요금, 주차, 예약 정보 등

### 콘텐츠 타입

| ID | 의미 |
| --- | --- |
| `12` | 관광지 |
| `14` | 문화시설 |
| `15` | 축제공연행사 |
| `25` | 여행코스 |
| `28` | 레포츠 |
| `32` | 숙박 |
| `38` | 쇼핑 |
| `39` | 음식점 |

### 구현 전략

1. `ldongCode2` 또는 `areaCode2`로 지역 코드 확보
2. 강릉/강원 범위에서 `areaBasedList2`, `searchFestival2`, `searchStay2` 호출
3. 각 item의 `contentid`, `contenttypeid` 기준으로 `detailCommon2`, `detailIntro2`, `detailImage2` 보강
4. `modifiedtime` 또는 `areaBasedSyncList2`로 변경분 수집
5. 장소성 데이터는 `places`, 축제/숙박은 `places` 또는 별도 정규화 대상으로 매핑

### 장점

- 공식 OpenAPI라 구조 안정성이 높다.
- 대규모 관광 마스터 데이터로 적합하다.
- 위치, 이미지, 주소, 타입 코드가 있어 지도 기반 서비스와 잘 맞는다.

### 주의사항

- 혜택 데이터 자체는 거의 제공하지 않는다.
- 실제 할인/쿠폰/감면 혜택은 다른 소스와 연결해야 한다.
- API키 없이는 샘플 호출 검증이 불가하다.
- 개발계정 기본 트래픽은 공식 페이지 기준 1,000건이다.

## 3. 디지털 관광주민증

### 기본 정보

- 공식 페이지: https://korean.visitkorea.or.kr/dgtourcard/
- 상세 예시: `https://korean.visitkorea.or.kr/dgtourcard/biz/mbrb/mbrbPtcl.do?mbrbId={mbrbId}`
- 접근 방식: 공개 웹 내부 JSON + 상세 HTML
- 인증: 목록/상세 조회는 비로그인 접근 가능
- 주의: 공식 OpenAPI가 아니라 내부 JSON이므로 변경 가능성이 있다.

### Playwright로 확인한 JSON Endpoint

| Endpoint | Method | 용도 |
| --- | --- | --- |
| `/dgtourcard/biz/main/getRegnList.json` | POST | 광역/기초 참여 지역 조회 |
| `/dgtourcard/biz/main/getBnefList.json` | POST | 메인 카테고리별 TOP10 혜택 조회 |
| `/dgtourcard/biz/main/getNearBnefList.json` | POST | 위치 기반 주변 혜택 조회 |
| `/dgtourcard/biz/regn/getRegnMbrbList.json` | POST | 지역별 전체 가맹점/혜택 목록 |
| `/dgtourcard/biz/regn/getRegnVstTipList.json` | POST | 지역별 방문 팁 |

### 지역 목록 조회

요청:

```http
POST /dgtourcard/biz/main/getRegnList.json
Content-Type: application/x-www-form-urlencoded
AJAX: true

mtpcDoCd=51
```

주요 응답 필드:

- `regnList`
  - `mtpcDoCd`
  - `mtpcDoCdNm`
  - `mtpcDoCdFullNm`
  - `signguCd`
  - `signguCdNm`
  - `lgovNm`
  - `lgovLogoFileRout`
  - `lgovIntroWordsCn`
  - `lgovCugvHrWordCn`
  - `lgovVstTipCn`

확인된 광역 코드:

| 광역 | `mtpcDoCd` | 참여 기초지역 수 |
| --- | --- | --- |
| 강원 | `51` | 8 |
| 경기 | `41` | 2 |
| 경남 | `48` | 6 |
| 경북 | `47` | 7 |
| 부산 | `26` | 3 |
| 인천 | `28` | 1 |
| 전남 | `46` | 10 |
| 전북 | `52` | 6 |
| 충남 | `44` | 3 |
| 충북 | `43` | 6 |

총 참여 기초지역 수: 52개

### 지역별 혜택 목록 조회

요청:

```http
POST /dgtourcard/biz/regn/getRegnMbrbList.json
Content-Type: application/x-www-form-urlencoded
AJAX: true

mtpcDoCd=51
signguCd=51230
mbrbBnefClCd=all
pageNo=1
```

응답 구조:

- `pageNo`
- `resultList`
  - `totCnt`
  - `mbrbId`
  - `mbrbBnefClCd`
  - `mbrbBnefClCdNm`
  - `mbrbNm`
  - `bnefCn`
  - `mbrbIntroWordsCn`
  - `svcCn`
  - `bkmkCnt`
  - `utztCnt`
  - `mbrbExpsrId`

페이징:

- 페이지당 8건
- 전체 건수는 `resultList[0].totCnt`에서 확인
- 다음 페이지는 `pageNo`를 증가시켜 조회

확인된 혜택 카테고리:

| 코드 | 이름 |
| --- | --- |
| `EXPRN` | 체험 |
| `FDRK` | 식음료 |
| `SHPN` | 쇼핑 |
| `STAYNG` | 숙박 |
| `VWNG` | 관람 |
| `FEST` | 축제 |
| `TRNS` | 교통 |
| `ETC` | 기타 |

### 상세 페이지

URL:

```text
https://korean.visitkorea.or.kr/dgtourcard/biz/mbrb/mbrbPtcl.do?mbrbId={mbrbId}
```

상세 페이지에서 확인 가능한 정보:

- 지역
- 카테고리
- 가맹점명
- 소개 문구
- 혜택 내용
- 사용 방법
- 예약 방법
- 문의처
- 홈페이지
- 영업시간
- 휴무일
- 관리주체
- 주소
- 좌표/지도
- 주변 가맹점

예시 상세에서 확인한 필드 성격:

- `혜택내용`: 디지털 관광주민증 전용 상품 판매
- `사용방법`: 전용 상품 페이지 접속, QR 코드 스캔, 할인증 제시 등
- `예약방법`: 온라인/전화 예약 안내
- `문의처`: 전화번호
- `홈페이지`: 공식 홈페이지
- `주소`: 지번/도로명 주소

### 규모 산정

Playwright로 지역별 `getRegnMbrbList.json` 첫 페이지를 조회하고 `totCnt`를 합산했다.

| 광역 | 혜택 수 |
| --- | ---: |
| 강원 | 130 |
| 경기 | 44 |
| 경남 | 209 |
| 경북 | 212 |
| 부산 | 80 |
| 인천 | 23 |
| 전남 | 277 |
| 전북 | 177 |
| 충남 | 74 |
| 충북 | 231 |
| 합계 | 1,457 |

상위 지역:

| 지역 | 혜택 수 | 페이지 수 |
| --- | ---: | ---: |
| 경남 밀양시 | 64 | 8 |
| 충북 단양군 | 64 | 8 |
| 충북 제천시 | 53 | 7 |
| 전북 순창군 | 51 | 7 |
| 전남 담양군 | 49 | 7 |
| 경북 울진군 | 46 | 6 |
| 전남 완도군 | 46 | 6 |
| 경남 함양군 | 44 | 6 |
| 경북 영덕군 | 44 | 6 |
| 전북 김제시 | 40 | 5 |

### 구현 전략

1. Playwright 없이 HTTP client로 POST 재현 가능한지 먼저 확인
2. `getRegnList.json`으로 참여 지역 수집
3. 각 지역에 대해 `getRegnMbrbList.json`를 `mbrbBnefClCd=all`, `pageNo=1..N`으로 순회
4. `mbrbId`를 기준으로 상세 HTML 조회
5. 목록 응답은 구조화 데이터로 저장하고, 상세 HTML 원문은 `raw_benefit_documents`에 저장
6. `mbrbId` 또는 상세 URL을 source key로 사용

### 장점

- 실제 할인/혜택 데이터가 많다.
- 혜택 카테고리와 서비스 문구가 이미 구조화되어 있다.
- 숙박, 식음료, 관람, 체험 등 서비스 방향과 잘 맞는다.

### 주의사항

- 내부 JSON endpoint라 변경 리스크가 있다.
- 일부 요청은 일반 `curl`로는 HTML로 튕길 수 있어 브라우저 세션/헤더 재현이 필요할 수 있다.
- 서비스 이용약관/robots 정책을 확인하고 요청 속도를 낮춰야 한다.
- 상세 페이지 접근 시 NetFunnel 스크립트가 있으므로 과도한 병렬 수집을 피한다.

## 4. 대한민국 숙박세일 페스타

### 기본 정보

- 공식 페이지: https://ktostay.visitkorea.or.kr/
- 접근 방식: 정적 HTML + JS 배열
- API 여부: 별도 공개 API 없음
- 관련 JS: `/resources/visitkorea/js/common.js?v=1`

### 제공 데이터

페이지 HTML에서 확인 가능한 정보:

- 발급기간
- 입실기간
- 사용지역
- 할인권 발급/사용 방법
- 할인 조건
- 할인 금액
- 유의사항
- 문의처/채팅상담 링크

JS 배열에서 확인 가능한 정보:

- 숙박 할인권 참여사명
- 숙박 할인권 참여사 URL
- 연박 할인권 참여사명
- 연박 할인권 참여사 URL
- 참여사별 추가 혜택 문구
- 추가 혜택 URL

### 확인된 할인 정책

2026년 페이지 기준:

| 조건 | 할인 |
| --- | --- |
| 2만원 이상 7만원 미만 국내 숙박상품 | 2만원 할인 |
| 7만원 이상 국내 숙박상품 | 3만원 할인 |
| 연박 5만원 이상 14만원 미만 | 5만원 할인 |
| 연박 14만원 이상 | 7만원 할인 |

발급/입실 기간:

```text
2026.6.11 ~ 2026.7.31
```

사용지역:

```text
비수도권 인구감소지역 85개 지자체
```

### 규모 산정

`common.js` 배열 기준:

| 항목 | 수 |
| --- | ---: |
| 숙박 할인권 발급/사용처 | 31 |
| 연박 할인권 발급/사용처 | 29 |
| 참여사별 추가 혜택 | 31 |

### 구조

`common.js` 안에서 다음 함수들이 배열을 생성한다.

- `couponGenerate("type01")`: 숙박 할인권 참여사
- `couponGenerate("type02")`: 연박 할인권 참여사
- `benefitGenerate("benefit")`: 참여사별 추가 혜택

배열 원소는 HTML 문자열 형태다.

```javascript
arr[0] = "<li><a href='...'>...<p class='txt'>참여사명</p>...</a></li>";
```

### 구현 전략

1. 페이지 HTML에서 캠페인 공통 정보 파싱
2. `common.js` 다운로드
3. `couponGenerate`/`benefitGenerate` 블록을 파싱
4. HTML 문자열을 DOM parser로 변환
5. 참여사명, URL, 혜택 문구를 추출
6. 숙박 할인 정책은 별도 정형 benefit으로 저장

### 장점

- 숙박 할인 혜택이 명확하다.
- 할인 금액과 조건이 서비스 계산 로직과 잘 맞는다.
- 참여사 링크가 구조화되어 있다.

### 주의사항

- JS 배열 구조가 변경되면 파서 수정이 필요하다.
- 참여사 순서가 랜덤 출력된다.
- 일부 참여사는 PC/Mobile URL을 함께 제공한다.
- 정책성 할인은 특정 장소와 직접 연결하기 어렵고 지역/숙박 카테고리 혜택으로 매핑해야 한다.

## 5. 여행가는 달

### 기본 정보

- 메인: https://korean.visitkorea.or.kr/travelmonth/main.do
- 숙박 할인: https://korean.visitkorea.or.kr/travelmonth/benefits/stay.do
- 접근 방식: 정적 HTML
- API 여부: Playwright 기준 혜택 데이터용 별도 API 호출 없음

### 제공 데이터

숙박 할인 페이지에서 확인 가능한 정보:

- 캠페인명
- 숙박세일 페스타 요약
- 할인 조건 요약
- 쿠폰 발급 및 입실기간
- 문의처
- 상세 페이지 링크

메인 페이지에서 확인 가능한 정보:

- 여행혜택 배너
- 숙박세일 페스타 링크
- 지역사랑 휴가지원 링크
- 근로자 휴가지원 링크
- 이벤트 링크

### 구조

혜택 콘텐츠가 HTML에 직접 포함되어 있다. 예시:

- 제목: `2026 대한민국 숙박세일 페스타`
- 설명: `국내 숙박상품 예약 시 최대 2/3/5/7만원 할인`
- 기간: `6월 11일 ~ 7월 31일`
- 문의처: `1670-3980`
- 상세 링크: `https://ktostay.visitkorea.or.kr`

### 구현 전략

1. 캠페인 요약/링크 메타 정보만 수집
2. 실제 숙박 혜택 상세는 숙박세일 페스타 소스에서 수집
3. 지역사랑/근로자 휴가지원은 별도 페이지 분석 후 필요 시 추가

### 장점

- 공식 캠페인 페이지라 신뢰도가 높다.
- 관련 혜택 페이지로 가는 허브 역할을 한다.

### 주의사항

- 자체 데이터 규모는 작다.
- 상세 혜택 데이터 소스로 보기 어렵다.
- 캠페인 시즌에 따라 페이지 구조가 바뀔 수 있다.

## 6. 강원관광 축제·행사

### 기본 정보

- URL: https://www.gangwon.to/gwtour/now/festival
- 접근 방식: 정적 HTML 게시판
- API 여부: 별도 데이터 API 없음
- 목록 이동: form submit 기반 `pageIndex`
- 상세 이동: `articleSeq`

### 목록 구조

목록 페이지 HTML에서 다음 패턴이 확인된다.

```html
<a href="#nolink" onclick="goPage(60914); return false;">
  <strong>춘천 미니 술페스타</strong>
  <span><em>기간</em><time>2026-06-19 ~ 2026-06-20</time></span>
  <span><em>장소</em>강원특별자치도 춘천시 ...</span>
</a>
```

페이징:

```text
pageIndex=1..11
```

확인 규모:

- 11페이지
- 페이지당 약 16개
- 약 160건 내외

### 상세 구조

상세 URL은 query parameter로 접근 가능하다.

```text
https://www.gangwon.to/gwtour/now/festival?articleSeq=60914
```

상세 페이지에서 확인 가능한 필드:

- 제목
- 기간
- 장소
- 주최
- 주관
- 문의
- 홈페이지
- 행사 소개
- 행사 내용
- 이미지

예시 상세 필드:

```text
제목: 춘천 미니 술페스타
기간: 2026-06-19 ~ 2026-06-20
장소: 강원특별자치도 춘천시 영서로 2571
주최: 춘천시
주관: 춘천시
문의: 070-8672-0156
```

### 구현 전략

1. `pageIndex`를 순회하며 목록 수집
2. 목록에서 `articleSeq`, 제목, 기간, 장소 추출
3. 상세 페이지 조회로 주최/주관/문의/내용 보강
4. 축제/행사 데이터는 `places` 또는 별도 festival source로 정규화

### 장점

- 강원권 축제 데이터 보강에 좋다.
- HTML이 서버 렌더링되어 파싱이 쉽다.
- 강릉 발표 시나리오와 연결 가능하다.

### 주의사항

- 혜택/할인 데이터보다는 축제/행사 정보다.
- 일부 상세는 영상/이미지 중심일 수 있다.
- 게시판 구조 변경 가능성은 있다.

## 7. 강릉관광개발공사 행사안내

### 기본 정보

- URL: https://www.gtdc.or.kr/pub/bbsevent.do
- 접근 방식: 정적 HTML 게시판
- API 여부: 별도 데이터 API 없음
- 목록 URL: `/pub/bbsevent.do?page={page}`
- 상세 URL: `/pub/bbsevent/{id}.do`

### 목록 구조

목록 페이지 HTML에서 다음 패턴이 확인된다.

```html
<a href="/pub/bbsevent/9443.do" class="subject">
  “지금이 강릉 캐시백 타이밍!” MONEY IS BACK! SEASONⅡ인센티브 프로그램 안내
</a>
```

확인된 최신 목록 예시:

- 녹색도시체험센터 비수기 객실 30% 특별 감면 안내
- 체즈베 별빛 영감소 체험프로그램 운영
- 윤슬 감성투어 스테이 강릉 운영
- MONEY IS BACK 캐시백 인센티브 프로그램
- 설 연휴 무료개방 안내
- 렌터카 비용 20,000원 환급 안내

### 규모 산정

확인 결과:

- 14페이지
- 최신 번호 기준 약 263개 게시글
- 마지막 페이지에는 2016년 게시글도 포함

### 상세 구조

상세 URL 예시:

```text
https://www.gtdc.or.kr/pub/bbsevent/9443.do
```

상세 페이지에서 확인 가능한 필드:

- 제목
- 작성일
- 상세 본문 HTML
- 첨부 이미지
- 이전/다음 게시글 링크

주의할 점:

- 일부 게시글은 본문이 이미지로만 구성되어 있다.
- 예를 들어 캐시백 게시글은 본문 텍스트 없이 이미지 6장으로 안내되어 있었다.
- OCR 또는 이미지 기반 분석 없이는 혜택 금액/기간/조건 추출이 어려울 수 있다.

### 구현 전략

1. 목록 페이지를 1페이지부터 마지막 페이지까지 순회
2. 목록에서는 상세 URL, 제목, 작성일만 후보 메타데이터로 저장
3. 모든 후보의 상세 페이지에 진입해 본문을 수집
   - 가격, 할인율, 신청 기간, 장소, 대상 조건은 상세 본문 기준으로만 정제
   - 목록 제목만으로 `benefits`를 확정하지 않음
4. 제목 키워드로 LLM 정제 우선순위 필터링
   - `할인`
   - `감면`
   - `무료`
   - `캐시백`
   - `환급`
   - `인센티브`
   - `체험`
   - `숙박`
5. 상세 HTML 저장
6. 텍스트 본문이 있으면 바로 raw text로 저장
7. 이미지 본문은 image URL과 alt를 저장하고 OCR 필요 여부 표시
8. 강릉 특화 혜택은 `REFERENCE` 또는 `EXTERNAL_REQUIRED`로 우선 매핑

### 장점

- 강릉 특화 혜택/행사 데이터가 많다.
- 발표 시나리오와 직접 연결하기 좋다.
- 캐시백, 감면, 무료개방 같은 실제 혜택성 게시글이 있다.

### 주의사항

- 이미지형 게시글이 많아 정형화 난이도가 높다.
- 게시글 제목만으로 혜택 여부를 완전히 판단하기 어렵다.
- 오래된 게시글까지 포함되므로 최근 기간 필터가 필요하다.
- 서비스 화면에 바로 노출하기 전 만료 여부 검증이 필요하다.

## 8. 데이터 매핑 제안

### `crawl_sources`

권장 source 단위:

| source_name | source_type | base_url | crawl_method |
| --- | --- | --- | --- |
| TourAPI 국문 관광정보 | `TOUR_API` | `https://apis.data.go.kr/B551011/KorService2` | `API` |
| 디지털 관광주민증 | `DIGITAL_TOUR_CARD` | `https://korean.visitkorea.or.kr/dgtourcard` | `INTERNAL_JSON` |
| 대한민국 숙박세일 페스타 | `KTO_STAY_FESTA` | `https://ktostay.visitkorea.or.kr` | `HTML_JS` |
| 여행가는 달 | `TRAVEL_MONTH` | `https://korean.visitkorea.or.kr/travelmonth` | `HTML` |
| 강원관광 축제행사 | `GANGWON_FESTIVAL` | `https://www.gangwon.to/gwtour/now/festival` | `HTML` |
| 강릉관광개발공사 행사안내 | `GTDC_EVENT` | `https://www.gtdc.or.kr/pub/bbsevent.do` | `HTML` |

### `raw_benefit_documents`

권장 `source_url`:

- TourAPI: 호출 URL 또는 `contentid` 기반 가상 URL
- 디지털 관광주민증: 상세 페이지 URL
- 숙박세일 페스타: 공식 페이지 URL 또는 참여사 URL
- 여행가는 달: 해당 혜택 페이지 URL
- 강원관광: 상세 `articleSeq` URL
- GTDC: 상세 게시글 URL

권장 `content_hash` 기준:

```text
source_type + source_url + title + raw_text + raw_html + image_urls_json
```

추가 저장 필드:

| 필드 | 목적 |
| --- | --- |
| `raw_html` | LLM 또는 후처리 파서가 표/강조/문단 구조를 참고할 수 있도록 상세 본문 HTML 저장 |
| `image_urls_json` | 이미지형 공고의 원본 이미지 URL과 alt 저장 |
| `image_ocr_required` | 텍스트 본문이 부족하고 이미지가 있는 문서의 OCR 필요 여부 표시 |
| `published_at` | 만료/최신성 검증을 위한 게시일 저장 |

### 혜택 정형화 우선순위

| 데이터소스 | `calculation_type` 후보 |
| --- | --- |
| 디지털 관광주민증 | `AUTO`, `REFERENCE`, `EXTERNAL_REQUIRED` 혼재 |
| 숙박세일 페스타 | `EXTERNAL_REQUIRED` 우선, 조건 명확한 경우 `AUTO` 검토 |
| GTDC 행사안내 | `REFERENCE`, `EXTERNAL_REQUIRED` 우선 |
| TourAPI | 혜택보다는 장소/축제 데이터 |
| 강원관광 축제행사 | 혜택보다는 축제/행사 데이터 |
| 여행가는 달 | 캠페인 메타/링크 |

## 9. 구현 우선순위

### 1차 구현

- TourAPI 강원/강릉 장소, 축제, 숙박 수집
- 디지털 관광주민증 전체 지역/혜택 목록 수집
- raw 문서 저장 및 중복 hash 처리

### 2차 구현

- 디지털 관광주민증 상세 페이지 보강
- 숙박세일 페스타 정책/참여사 수집
- Spring AI 정형화 연동

### 3차 구현

- GTDC 행사안내 수집
- 이미지형 게시글 OCR 또는 수동 검수 플래그
- 강원관광 축제·행사 보강

## 10. 검증 필요 항목

- TourAPI API키로 실제 강릉/강원 샘플 응답 확인
- 디지털 관광주민증 내부 JSON을 Spring WebClient로 재현 가능한지 확인
- 디지털 관광주민증 요청 시 필요한 헤더/쿠키 확인
- 숙박세일 페스타 JS 파서의 안정성 테스트
- GTDC 이미지형 게시글 처리 정책 결정
- 각 사이트의 robots.txt와 이용약관 확인
- 요청 간격, timeout, retry 정책 확정
