# LLM 사용 방법

백엔드에서 LLM API를 호출할 때는 SSAFY GMS에서 제공하는 Gemini 2.5 Flash 엔드포인트를 사용한다.

## 사용 모델

- 모델: `gemini-2.5-flash`
- 용도: 텍스트 생성, 정제, 요약, 분류 등 범용 생성 작업
- 특징: 빠르고 비용 효율적인 Gemini 2.5 Flash 모델이며 Thinking 기능과 멀티모달 입력을 지원한다.
- 입력 토큰 한도: `1,048,576`
- 출력 토큰 한도: `65,536`

## 환경 변수

백엔드 `.env`에 아래 값을 설정한다.

```dotenv
GMS_KEY=<SSAFY_GMS_API_KEY>
```

실제 키 값은 문서나 코드에 직접 커밋하지 않고, 로컬 또는 배포 환경의 환경변수로 관리한다.

## 엔드포인트

```text
POST https://gms.ssafy.io/gmsapi/generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent
```

Gemini 공식 문서의 예제를 사용할 때는 기본 Google API 호스트를 아래 GMS 프록시 경로로 바꾼다.

```text
https://generativelanguage.googleapis.com
-> https://gms.ssafy.io/gmsapi/generativelanguage.googleapis.com
```

API 키는 `x-goog-api-key` 헤더로 전달한다. 공식 문서 예제를 그대로 옮겨올 때 쿼리 스트링 방식이 필요하면 `key=$GMS_KEY`를 추가한다.

## 요청 예시

```bash
curl "https://gms.ssafy.io/gmsapi/generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent" \
  -H "Content-Type: application/json" \
  -H "x-goog-api-key: $GMS_KEY" \
  -X POST \
  -d '{
    "contents": [
      {
        "parts": [
          {
            "text": "How does AI work?"
          }
        ]
      }
    ]
  }'
```

## 요청 바디 구조

가장 기본적인 텍스트 요청은 `contents[].parts[].text`에 프롬프트를 넣는다.

```json
{
  "contents": [
    {
      "parts": [
        {
          "text": "정제할 원문 또는 사용자 요청"
        }
      ]
    }
  ]
}
```

응답은 일반적으로 `candidates[0].content.parts[0].text`에서 생성 텍스트를 읽는다.

## 백엔드 적용 시 권장 방식

- `GMS_KEY`는 환경변수에서 읽는다.
- 엔드포인트 URL과 모델명은 설정값으로 분리한다.
- LLM 호출 실패에 대비해 타임아웃, 재시도, 에러 로그를 둔다.
- 크롤링 원문 정제처럼 결과 형식이 중요한 작업은 JSON 응답 형식을 프롬프트에 명시하고, 응답 파싱 실패 시 원문과 에러를 저장한다.
- 토큰 사용량에 따라 크레딧이 차감되므로 긴 원문은 필요한 필드만 추려서 전달한다.

## 비용

| 구분 | 크레딧 비용 |
| --- | ---: |
| Input | `0.003` |
| Output | `0.025` |

사용 토큰 수에 비용을 곱한 만큼 크레딧이 차감된다.

## 참고

- Gemini API 공식 문서를 참고하되, 요청 호스트는 SSAFY GMS 프록시로 변경해서 사용한다.
- 백엔드 로컬 실행 전 `backend/.env`에 `GMS_KEY`가 설정되어 있어야 한다.
